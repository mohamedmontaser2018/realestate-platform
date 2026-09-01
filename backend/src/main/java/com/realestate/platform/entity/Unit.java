package com.realestate.platform.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * status (inherited from BaseEntity) is the domain workflow status for a
 * unit: AVAILABLE | RESERVED | SOLD | BLOCKED. See UnitStatus.
 */
@Getter
@Setter
@Entity
@Table(name = "units")
public class Unit extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "building_id", nullable = false)
    private Building building;

    @Column(name = "unit_number", nullable = false, length = 30)
    private String unitNumber;

    @Column(name = "unit_type", length = 50)
    private String unitType;

    @Column(precision = 10, scale = 2)
    private BigDecimal area;

    private Integer floor;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal price;
}
