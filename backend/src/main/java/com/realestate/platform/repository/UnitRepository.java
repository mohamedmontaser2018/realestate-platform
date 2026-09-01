package com.realestate.platform.repository;

import com.realestate.platform.entity.Unit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UnitRepository extends JpaRepository<Unit, Long>, JpaSpecificationExecutor<Unit> {

    List<Unit> findByBuildingId(Long buildingId);

    /**
     * Concurrency-safe reservation guard. This is the ONLY safe way to
     * transition a unit from AVAILABLE to RESERVED: a plain UPDATE ... WHERE
     * that only succeeds if the unit is still AVAILABLE at the moment the
     * database applies it. Postgres takes a row lock while evaluating this
     * statement, so if two transactions race for the same unit, the second
     * one blocks until the first commits, then re-evaluates the WHERE
     * clause against the now-committed row - so at most one of the two can
     * ever match. Callers check the returned row count: 1 means this call
     * won the race, 0 means someone else got there first (or the unit
     * doesn't exist / isn't AVAILABLE).
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "UPDATE units SET status = 'RESERVED', updated_at = now(), updated_by = :actorId, "
            + "version = version + 1 WHERE id = :unitId AND status = 'AVAILABLE'", nativeQuery = true)
    int tryReserve(@Param("unitId") Long unitId, @Param("actorId") Long actorId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "UPDATE units SET status = 'SOLD', updated_at = now(), updated_by = :actorId, "
            + "version = version + 1 WHERE id = :unitId AND status = 'RESERVED'", nativeQuery = true)
    int trySell(@Param("unitId") Long unitId, @Param("actorId") Long actorId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = "UPDATE units SET status = 'AVAILABLE', updated_at = now(), updated_by = :actorId, "
            + "version = version + 1 WHERE id = :unitId AND status = 'RESERVED'", nativeQuery = true)
    int tryRelease(@Param("unitId") Long unitId, @Param("actorId") Long actorId);
}
