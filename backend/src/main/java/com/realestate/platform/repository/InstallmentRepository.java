package com.realestate.platform.repository;

import com.realestate.platform.entity.Installment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface InstallmentRepository extends JpaRepository<Installment, Long> {

    List<Installment> findByContractIdOrderByInstallmentNumberAsc(Long contractId);

    /**
     * Concurrency-safe payment application, same "guarded UPDATE ... WHERE"
     * family as UnitRepository#tryReserve. The WHERE clause re-checks, at
     * the instant Postgres applies the write, that applying this payment
     * would NOT push paid_amount past amount. Two concurrent payment
     * requests against the same installment therefore cannot both succeed
     * if together they would overpay it: Postgres serializes the two
     * UPDATEs on the row lock, and the second one re-evaluates the
     * predicate against the first payment's already-committed paid_amount.
     * All arithmetic here is exact NUMERIC (never floating point).
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "UPDATE installments SET paid_amount = paid_amount + :amount, "
            + "status = CASE WHEN paid_amount + :amount >= amount THEN 'PAID' "
            + "             WHEN paid_amount + :amount > 0 THEN 'PARTIALLY_PAID' "
            + "             ELSE 'UNPAID' END, "
            + "updated_at = now(), updated_by = :actorId, version = version + 1 "
            + "WHERE id = :installmentId AND paid_amount + :amount <= amount", nativeQuery = true)
    int tryApplyPayment(@Param("installmentId") Long installmentId,
                         @Param("amount") BigDecimal amount,
                         @Param("actorId") Long actorId);
}
