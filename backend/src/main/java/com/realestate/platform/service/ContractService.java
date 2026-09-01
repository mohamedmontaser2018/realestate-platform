package com.realestate.platform.service;

import com.realestate.platform.audit.AuditService;
import com.realestate.platform.dto.ContractDto;
import com.realestate.platform.entity.Contract;
import com.realestate.platform.entity.ContractStatus;
import com.realestate.platform.entity.Installment;
import com.realestate.platform.entity.InstallmentStatus;
import com.realestate.platform.entity.Reservation;
import com.realestate.platform.entity.ReservationStatus;
import com.realestate.platform.exception.InvalidStateException;
import com.realestate.platform.exception.ResourceNotFoundException;
import com.realestate.platform.mapper.SalesMapper;
import com.realestate.platform.notification.NotificationEvent;
import com.realestate.platform.notification.NotificationService;
import com.realestate.platform.repository.ContractRepository;
import com.realestate.platform.repository.InstallmentRepository;
import com.realestate.platform.repository.ReservationRepository;
import com.realestate.platform.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Centerpiece #2 (part 1): exact-cents installment schedule generation.
 *
 * All money for the split is converted to integer cents via MoneyUtils
 * before any arithmetic happens, so there is no floating-point rounding
 * anywhere in the computation. The remainder policy (documented in
 * MoneyUtils) guarantees SUM(installments.amount) == total_amount -
 * down_payment EXACTLY, including when the division does not split evenly.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ContractService {

    private final ContractRepository contractRepository;
    private final ReservationRepository reservationRepository;
    private final InstallmentRepository installmentRepository;
    private final SalesMapper mapper;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public ContractDto.Response signContract(ContractDto.Request req) {
        Reservation reservation = reservationRepository.findById(req.reservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Reservation " + req.reservationId() + " not found"));

        if (contractRepository.existsByReservationId(req.reservationId())) {
            throw new InvalidStateException("Reservation " + req.reservationId() + " already has a contract");
        }
        if (contractRepository.existsByContractNumber(req.contractNumber())) {
            throw new InvalidStateException("Contract number already in use: " + req.contractNumber());
        }
        if (req.downPayment().compareTo(req.totalAmount()) > 0) {
            throw new InvalidStateException("Down payment cannot exceed total amount");
        }

        long totalCents = MoneyUtils.toCents(req.totalAmount());
        long downPaymentCents = MoneyUtils.toCents(req.downPayment());
        long remainingCents = totalCents - downPaymentCents;
        List<Long> installmentCents = MoneyUtils.splitEvenly(remainingCents, req.numberOfInstallments());

        // Exact-cents invariant, enforced defensively even though splitEvenly guarantees it.
        long sumCheck = installmentCents.stream().mapToLong(Long::longValue).sum();
        if (sumCheck != remainingCents) {
            throw new IllegalStateException("Installment split does not sum to remaining balance");
        }

        Long actorId = SecurityUtils.currentUserId();

        Contract contract = new Contract();
        contract.setStatus(ContractStatus.ACTIVE);
        contract.setContractNumber(req.contractNumber());
        contract.setReservation(reservation);
        contract.setContractDate(req.contractDate());
        contract.setTotalAmount(req.totalAmount());
        contract.setDownPayment(req.downPayment());
        contract.setCreatedBy(actorId);
        contract.setUpdatedBy(actorId);
        contract = contractRepository.save(contract);

        List<Installment> installments = new ArrayList<>();
        for (int i = 0; i < installmentCents.size(); i++) {
            Installment installment = new Installment();
            installment.setStatus(InstallmentStatus.UNPAID);
            installment.setContract(contract);
            installment.setInstallmentNumber(i + 1);
            installment.setDueDate(req.firstInstallmentDueDate().plusMonths(i));
            installment.setAmount(MoneyUtils.fromCents(installmentCents.get(i)));
            installment.setPaidAmount(BigDecimal.ZERO.setScale(2));
            installment.setCreatedBy(actorId);
            installment.setUpdatedBy(actorId);
            installments.add(installment);
        }
        installments = installmentRepository.saveAll(installments);

        reservation.setStatus(ReservationStatus.CONVERTED);
        reservation.setUpdatedBy(actorId);
        reservationRepository.save(reservation);

        auditService.log(actorId, "contracts", contract.getId(), "CREATE", null, req);
        auditService.log(actorId, "reservations", reservation.getId(), "CONVERT", ReservationStatus.PENDING, ReservationStatus.CONVERTED);
        notificationService.notify(NotificationEvent.contractSigned(reservation.getCustomer().getId(), contract.getContractNumber()));

        return mapper.toResponse(contract, installments);
    }

    @Transactional(readOnly = true)
    public ContractDto.Response getContract(Long id) {
        Contract contract = contractRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contract " + id + " not found"));
        List<Installment> installments = installmentRepository.findByContractIdOrderByInstallmentNumberAsc(id);
        return mapper.toResponse(contract, installments);
    }
}
