package com.realestate.platform.repository;

import com.realestate.platform.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByCustomerNumber(String customerNumber);
}
