package com.realestate.platform.service;

import com.realestate.platform.audit.AuditService;
import com.realestate.platform.dto.PaymentDto;
import com.realestate.platform.entity.Contract;
import com.realestate.platform.entity.ContractStatus;
import com.realestate.platform.entity.Installment;
import com.realestate.platform.entity.InstallmentStatus;
import com.realestate.platform.entity.Payment;
import com.realestate.platform.exception.OverpaymentException;
import com.realestate.platform.exception.ResourceNotFoundException;
import com.realestate.platform.mapper.SalesMapper;
import com.realestate.platform.notification.NotificationEvent;
import com.realestate.platform.notification.NotificationService;
import com.realestate.platform.repository.ContractRepository;
import com.realestate.platform.repository.InstallmentRepository;
import com.realestate.platform.repository.PaymentRepository;
import com.realestate.platform.repository.UnitRepository;
import com.realestate.platform.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Centerpiece #2 (part 2): recording payments against installments.
 *
 * recordPayment() applies the same "guarded UPDATE ... WHERE" pattern as
 * ReservationService: InstallmentRepository#tryApplyPayment only succeeds
 * if paid_amount + amount stays <= the installment's amount, evaluated
 * atomically by Postgres at write time. Two concurrent payment requests
 * against the same installment that would together overpay it can never
 * both succeed - the loser gets a typed OverpaymentException (HTTP 409).
 * status (UNPAID -> PARTIALLY_PAID -> PAID) is derived in the same
 * statement so it can never drift out of sync with paid_amount.
 */
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final InstallmentRepository installmentRepository;
    private final ContractRepository contractRepository;
    private final UnitRepository unitRepository;
    private final SalesMapper mapper;
    private final AuditService auditService;
    private final NotificationService notificationService;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public PaymentDto.Response recordPayment(PaymentDto.Request req) {
        Installment installmentRef = installmentRepository.findById(req.installmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Installment " + req.installmentId() + " not found"));

        Long actorId = SecurityUtils.currentUserId();

        int rowsAffected = installmentRepository.tryApplyPayment(req.installmentId(), req.amount(), actorId);
        if (rowsAffected == 0) {
            BigDecimal remaining = installmentRef.getAmount().subtract(installmentRef.getPaidAmount());
            throw new OverpaymentException(
                    "Payment of " + req.amount() + " would overpay installment " + req.installmentId()
                            + " (remaining balance at read time: " + remaining + ")");
        }

        Payment payment = new Payment();
        payment.setStatus("ACTIVE");
        payment.setInstallment(installmentRepository.getReferenceById(req.installmentId()));
        payment.setPaymentDate(OffsetDateTime.now());
        payment.setAmount(req.amount());
        payment.setPaymentMethod(req.paymentMethod());
        payment.setReferenceNumber(req.referenceNumber());
        payment.setCreatedBy(actorId);
        payment.setUpdatedBy(actorId);
        payment = paymentRepository.save(payment);

        auditService.log(actorId, "installments", req.installmentId(), "PAYMENT_APPLIED", null, req);
        auditService.log(actorId, "payments", payment.getId(), "CREATE", null, req);
        notificationService.notify(NotificationEvent.paymentRecorded(req.installmentId(), req.amount().toPlainString()));

        maybeCompleteContract(installmentRepository.findById(req.installmentId()).orElseThrow(), actorId);

        return mapper.toResponse(payment);
    }

    private void maybeCompleteContract(Installment justPaid, Long actorId) {
        Contract contract = justPaid.getContract();
        List<Installment> all = installmentRepository.findByContractIdOrderByInstallmentNumberAsc(contract.getId());
        boolean allPaid = all.stream().allMatch(i -> InstallmentStatus.PAID.equals(i.getStatus()));
        if (allPaid && !ContractStatus.COMPLETED.equals(contract.getStatus())) {
            contract.setStatus(ContractStatus.COMPLETED);
            contract.setUpdatedBy(actorId);
            contractRepository.save(contract);
            Long unitId = contract.getReservation().getUnit().getId();
            unitRepository.trySell(unitId, actorId);
            auditService.log(actorId, "contracts", contract.getId(), "COMPLETE", ContractStatus.ACTIVE, ContractStatus.COMPLETED);
            auditService.log(actorId, "units", unitId, "SELL", "RESERVED", "SOLD");
        }
    }

    @Transactional(readOnly = true)
    public List<PaymentDto.Response> listByInstallment(Long installmentId) {
        return paymentRepository.findByInstallmentId(installmentId).stream().map(mapper::toResponse).toList();
    }
}
