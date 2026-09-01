package com.realestate.platform.mapper;

import com.realestate.platform.dto.BrokerDto;
import com.realestate.platform.dto.CustomerDto;
import com.realestate.platform.entity.Broker;
import com.realestate.platform.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerDto.Response toResponse(Customer c) {
        return new CustomerDto.Response(c.getId(), c.getCustomerNumber(), c.getName(), c.getEmail(), c.getPhone(), c.getStatus());
    }

    public BrokerDto.Response toResponse(Broker b) {
        return new BrokerDto.Response(b.getId(), b.getName(), b.getEmail(), b.getPhone(), b.getLicenseNumber(), b.getStatus());
    }
}
