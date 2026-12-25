package com.quickbite.repository;

import com.quickbite.model.OrderItemEntity;
import org.springframework.data.repository.ListCrudRepository;

import java.util.Collection;
import java.util.List;

public interface OrderItemRepository extends ListCrudRepository<OrderItemEntity, Long> {

    List<OrderItemEntity> findByOrderIdInOrderById(Collection<Long> orderIds);
}
