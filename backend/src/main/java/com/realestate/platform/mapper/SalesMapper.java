package com.realestate.platform.mapper;

import com.realestate.platform.dto.ContractDto;
import com.realestate.platform.dto.InstallmentDto;
import com.realestate.platform.dto.PaymentDto;
import com.realestate.platform.dto.ReservationDto;
import com.realestate.platform.entity.Contract;
import com.realestate.platform.entity.Installment;
import com.realestate.platform.entity.Payment;
import com.realestate.platform.entity.Reservation;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SalesMapper {

    public ReservationDto.Response toResponse(Reservation r) {
        return new ReservationDto.Response(
                r.getId(),
                r.getCustomer().getId(),
                r.getUnit().getId(),
                r.getBroker() != null ? r.getBroker().getId() : null,
                r.getReservationDate(),
                r.getReservationAmount(),
                r.getStatus());
    }

    public InstallmentDto.Response toResponse(Installment i) {
        return new InstallmentDto.Response(
                i.getId(), i.getContract().getId(), i.getInstallmentNumber(),
                i.getDueDate(), i.getAmount(), i.getPaidAmount(), i.getStatus());
    }

    public ContractDto.Response toResponse(Contract c, List<Installment> installments) {
        return new ContractDto.Response(
                c.getId(), c.getContractNumber(), c.getReservation().getId(), c.getContractDate(),
                c.getTotalAmount(), c.getDownPayment(), c.getStatus(),
                installments.stream().map(this::toResponse).toList());
    }

    public PaymentDto.Response toResponse(Payment p) {
        return new PaymentDto.Response(
                p.getId(), p.getInstallment().getId(), p.getPaymentDate(), p.getAmount(),
                p.getPaymentMethod(), p.getReferenceNumber());
    }
}
