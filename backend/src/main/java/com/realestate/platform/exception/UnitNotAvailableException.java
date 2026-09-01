package com.realestate.platform.exception;

/**
 * Thrown when a reservation attempt loses the concurrency-safe guarded
 * update race (UnitRepository#tryReserve returned 0 rows affected): the
 * unit either does not exist, or is no longer AVAILABLE.
 */
public class UnitNotAvailableException extends RuntimeException {
    public UnitNotAvailableException(Long unitId) {
        super("Unit " + unitId + " is no longer available for reservation");
    }
}
