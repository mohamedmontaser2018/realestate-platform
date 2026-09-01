package com.realestate.platform.service;

import com.realestate.platform.audit.AuditService;
import com.realestate.platform.dto.BrokerDto;
import com.realestate.platform.dto.CustomerDto;
import com.realestate.platform.entity.Broker;
import com.realestate.platform.entity.Customer;
import com.realestate.platform.exception.InvalidStateException;
import com.realestate.platform.exception.ResourceNotFoundException;
import com.realestate.platform.mapper.CustomerMapper;
import com.realestate.platform.repository.BrokerRepository;
import com.realestate.platform.repository.CustomerRepository;
import com.realestate.platform.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final BrokerRepository brokerRepository;
    private final CustomerMapper mapper;
    private final AuditService auditService;

    public CustomerDto.Response createCustomer(CustomerDto.Request req) {
        if (customerRepository.existsByCustomerNumber(req.customerNumber())) {
            throw new InvalidStateException("Customer number already in use: " + req.customerNumber());
        }
        Customer c = new Customer();
        c.setStatus("ACTIVE");
        c.setCustomerNumber(req.customerNumber());
        c.setName(req.name());
        c.setEmail(req.email());
        c.setPhone(req.phone());
        c.setCreatedBy(SecurityUtils.currentUserId());
        c.setUpdatedBy(SecurityUtils.currentUserId());
        c = customerRepository.save(c);
        auditService.log(SecurityUtils.currentUserId(), "customers", c.getId(), "CREATE", null, req);
        return mapper.toResponse(c);
    }

    @Transactional(readOnly = true)
    public List<CustomerDto.Response> listCustomers() {
        return customerRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CustomerDto.Response getCustomer(Long id) {
        return mapper.toResponse(findCustomer(id));
    }

    Customer findCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer " + id + " not found"));
    }

    public BrokerDto.Response createBroker(BrokerDto.Request req) {
        Broker b = new Broker();
        b.setStatus("ACTIVE");
        b.setName(req.name());
        b.setEmail(req.email());
        b.setPhone(req.phone());
        b.setLicenseNumber(req.licenseNumber());
        b.setCreatedBy(SecurityUtils.currentUserId());
        b.setUpdatedBy(SecurityUtils.currentUserId());
        b = brokerRepository.save(b);
        auditService.log(SecurityUtils.currentUserId(), "brokers", b.getId(), "CREATE", null, req);
        return mapper.toResponse(b);
    }

    @Transactional(readOnly = true)
    public List<BrokerDto.Response> listBrokers() {
        return brokerRepository.findAll().stream().map(mapper::toResponse).toList();
    }

    Broker findBroker(Long id) {
        return brokerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Broker " + id + " not found"));
    }
}
