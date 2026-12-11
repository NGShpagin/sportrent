package ru.saschoolsport.cart.service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.saschoolsport.cart.client.CatalogServiceClient;
import ru.saschoolsport.cart.dto.*;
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

    @Transactional
    public UpdateUserCartResponse updateCart(UUID userId, UpdateUserCartRequest req) {
        if (req.getRentDurationHours() == null && req.getRentStartDate() == null) {
            throw new IllegalArgumentException("rentStartDate or rentDurationHours is required");
        }
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Cart not found"));
        if (req.getRentStartDate() != null) {
            cart.setRentalStart(req.getRentStartDate());
        }
        if (req.getRentDurationHours() != null) {
            cart.setRentDurationHours(req.getRentDurationHours());
        }
        cartRepository.save(cart);
        List<CartItem> cartItems = cartItemRepository.findAllByCartId(cart.getId());
        Map<UUID, GetModelsInfoInternalResponse.ModelDto> models = loadModels(cartItems);

        List<UpdateUserCartResponse.CartItemDto> items = cartItems.stream()
                .map(item -> toUpdatedCartItem(item, models.get(item.getEquipmentId())))
                .toList();
        return UpdateUserCartResponse.fromEntity(cart, items);
    }

    @Transactional
    public void createCart(UUID userId) {
        cartRepository.insertIfAbsent(userId);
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
        cartRepository.insertIfAbsent(userId);
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Cart not found"));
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

    private static UpdateUserCartResponse.CartItemDto toUpdatedCartItem(
            CartItem item,
            GetModelsInfoInternalResponse.ModelDto model) {
        GetUserCartResponse.CartItemDto mapped = toCartItem(item, model);
        return UpdateUserCartResponse.CartItemDto.builder()
                .id(mapped.getId())
                .name(mapped.getName())
                .quantity(mapped.getQuantity())
                .price(mapped.getPrice())
                .build();
    }
}
