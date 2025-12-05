package com.blibli.cart.repo;

import com.blibli.cart.entity.CartEntity;
import com.blibli.cart.entity.CartItemEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

import java.util.Optional;

@Repository
public interface CartRepo extends MongoRepository<CartEntity, String> {
    Optional<CartEntity> findByUserId(String userId);
}
