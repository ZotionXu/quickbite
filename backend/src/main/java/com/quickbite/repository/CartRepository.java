package com.quickbite.repository;

import com.quickbite.model.CartEntity;
import org.springframework.data.relational.core.sql.LockMode;
import org.springframework.data.relational.repository.Lock;
import org.springframework.data.repository.ListCrudRepository;

import java.util.Optional;

public interface CartRepository extends ListCrudRepository<CartEntity, Long> {

    Optional<CartEntity> findByCustomerId(Long customerId);

    /** SELECT ... FOR UPDATE: other transactions on this cart wait until we commit. Used by checkout. */
    @Lock(LockMode.PESSIMISTIC_WRITE)
    Optional<CartEntity> findForUpdateByCustomerId(Long customerId);
}
