package com.quickbite.repository;

import com.quickbite.model.CartEntity;
import org.springframework.data.repository.ListCrudRepository;

import java.util.Optional;

public interface CartRepository extends ListCrudRepository<CartEntity, Long> {

    Optional<CartEntity> findByCustomerId(Long customerId);
}
