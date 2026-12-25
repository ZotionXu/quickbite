package com.quickbite.repository;

import com.quickbite.model.OrderEntity;
import org.springframework.data.repository.ListCrudRepository;

import java.util.List;

public interface OrderRepository extends ListCrudRepository<OrderEntity, Long> {

    List<OrderEntity> findByCustomerIdOrderByIdDesc(Long customerId);
}
