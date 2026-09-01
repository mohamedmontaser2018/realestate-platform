package com.realestate.platform.specification;

import com.realestate.platform.entity.Unit;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;

/**
 * Dynamic-query building blocks for the unit search/filter endpoint
 * (GET /api/units/search) - composed with Specification.where(...).and(...)
 * so the query only filters on criteria the caller actually supplied.
 */
public final class UnitSpecifications {

    private UnitSpecifications() {
    }

    public static Specification<Unit> hasStatus(String status) {
        return (root, query, cb) -> status == null ? null : cb.equal(root.get("status"), status);
    }

    public static Specification<Unit> inBuilding(Long buildingId) {
        return (root, query, cb) -> buildingId == null ? null : cb.equal(root.get("building").get("id"), buildingId);
    }

    public static Specification<Unit> priceAtLeast(BigDecimal min) {
        return (root, query, cb) -> min == null ? null : cb.greaterThanOrEqualTo(root.get("price"), min);
    }

    public static Specification<Unit> priceAtMost(BigDecimal max) {
        return (root, query, cb) -> max == null ? null : cb.lessThanOrEqualTo(root.get("price"), max);
    }
}
