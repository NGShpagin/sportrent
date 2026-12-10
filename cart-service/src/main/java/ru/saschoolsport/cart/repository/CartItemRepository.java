package ru.saschoolsport.cart.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.saschoolsport.cart.entity.CartItem;

import java.util.List;
import java.util.UUID;

public interface CartItemRepository extends JpaRepository<CartItem, UUID> {

    List<CartItem> findAllByCartId(UUID cartId);

    void deleteAllByCart_Id(UUID cartId);
}
