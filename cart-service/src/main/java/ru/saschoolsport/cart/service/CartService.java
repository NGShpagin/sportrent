package ru.saschoolsport.cart.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.saschoolsport.cart.client.CatalogServiceClient;
import ru.saschoolsport.cart.dto.GetModelsInfoInternalRequest;
import ru.saschoolsport.cart.dto.GetModelsInfoInternalResponse;
import ru.saschoolsport.cart.dto.GetUserCartResponse;
import ru.saschoolsport.cart.dto.InternalGetUserCartResponse;
import ru.saschoolsport.cart.entity.Cart;
import ru.saschoolsport.cart.entity.CartItem;
import ru.saschoolsport.cart.repository.CartItemRepository;
import ru.saschoolsport.cart.repository.CartRepository;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CatalogServiceClient catalogServiceClient;

    public GetUserCartResponse getUserCart(UUID userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Cart not found"));
        List<CartItem> cartItems = cartItemRepository.findAllByCartId(cart.getId());
        Map<UUID, GetModelsInfoInternalResponse.ModelDto> models = loadModels(cartItems);

        List<GetUserCartResponse.CartItemDto> items = cartItems.stream()
                .map(item -> toCartItem(item, models.get(item.getEquipmentId())))
                .toList();
        return GetUserCartResponse.fromEntity(cart, items);
    }

    public InternalGetUserCartResponse internalGetUserCart(UUID userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Cart not found"));
        List<CartItem> cartItems = cartItemRepository.findAllByCartId(cart.getId());

        List<InternalGetUserCartResponse.Item> items = cartItems.stream()
                .map(item -> new InternalGetUserCartResponse.Item(item.getEquipmentId(), item.getQuantity()))
                .toList();
        return InternalGetUserCartResponse.fromEntity(cart, items);
    }

    @Transactional
    public void clearUserCart(UUID userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Cart not found"));
        cartItemRepository.deleteAllByCart_Id(cart.getId());
        cart.setRentalStart(null);
        cart.setRentDurationHours(null);
        cart.setPickupPointId(null);
    }

    public void addModelToCart(UUID userId, UUID modelId) {
        Cart cart = cartRepository.findByUserId(userId).orElse(cartRepository.save(new Cart(userId)));
        GetModelsInfoInternalResponse info = catalogServiceClient.getModelsInfo(
                new GetModelsInfoInternalRequest(Collections.singletonList(modelId)));
        if (info.getModels() == null || info.getModels().isEmpty()) {
            throw new EntityNotFoundException("Model not found");
        }
        CartItem cartItem = new CartItem();
        cartItem.setCart(cart);
        cartItem.setEquipmentId(modelId);
        cartItem.setQuantity(1);
        cartItemRepository.save(cartItem);
    }

    @Transactional
    public void deleteCartItem(UUID userId, UUID cartItemId) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new EntityNotFoundException("Cart item not found"));
        if (item.getCart() == null || !userId.equals(item.getCart().getUserId())) {
            throw new EntityNotFoundException("Cart item not found");
        }
        cartItemRepository.delete(item);
    }

    private Map<UUID, GetModelsInfoInternalResponse.ModelDto> loadModels(List<CartItem> cartItems) {
        List<UUID> modelIds = cartItems.stream()
                .map(CartItem::getEquipmentId)
                .distinct()
                .toList();
        if (modelIds.isEmpty()) {
            return Map.of();
        }
        GetModelsInfoInternalResponse info = catalogServiceClient.getModelsInfo(
                new GetModelsInfoInternalRequest(modelIds));
        if (info.getModels() == null) {
            return Map.of();
        }
        return info.getModels().stream()
                .filter(model -> model.getId() != null)
                .collect(Collectors.toMap(
                        GetModelsInfoInternalResponse.ModelDto::getId,
                        Function.identity(),
                        (left, right) -> left));
    }

    private static GetUserCartResponse.CartItemDto toCartItem(
            CartItem item,
            GetModelsInfoInternalResponse.ModelDto model) {
        Float price = model == null || model.getPricePerHour() == null
                ? null
                : model.getPricePerHour().floatValue();
        return GetUserCartResponse.CartItemDto.builder()
                .id(item.getId())
                .name(model == null ? null : model.getItemName())
                .quantity(item.getQuantity())
                .price(price)
                .build();
    }
}
