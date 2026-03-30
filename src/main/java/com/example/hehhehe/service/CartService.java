package com.example.hehhehe.service;

import com.example.hehhehe.entity.Order;
import com.example.hehhehe.entity.OrderDetail;
import com.example.hehhehe.model.CartItem;
import com.example.hehhehe.model.Product;
import com.example.hehhehe.repository.OrderRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CartService {
    private static final String CART_SESSION_KEY = "cart";

    private final OrderRepository orderRepository;
    private final ProductCatalogService productCatalogService;

    public CartService(OrderRepository orderRepository, ProductCatalogService productCatalogService) {
        this.orderRepository = orderRepository;
        this.productCatalogService = productCatalogService;
    }

    public List<CartItem> getCart(HttpSession session) {
        Object cart = session.getAttribute(CART_SESSION_KEY);
        if (cart instanceof List<?> cartItems) {
            return (List<CartItem>) cartItems;
        }
        List<CartItem> newCart = new ArrayList<>();
        session.setAttribute(CART_SESSION_KEY, newCart);
        return newCart;
    }

    public void addToCart(Long productId, HttpSession session) {
        addToCart(productId, 1, session);
    }

    public void addToCart(Long productId, int quantity, HttpSession session) {
        Product product = productCatalogService.findById(productId);
        List<CartItem> cart = getCart(session);
        int safeQuantity = Math.max(quantity, 1);
        cart.stream()
                .filter(item -> item.getProduct().id().equals(productId))
                .findFirst()
                .ifPresentOrElse(
                        item -> item.increaseQuantity(safeQuantity),
                        () -> cart.add(new CartItem(product, safeQuantity))
                );
    }

    public BigDecimal calculateTotal(List<CartItem> cartItems) {
        return cartItems.stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public Order checkout(HttpSession session, String account) {
        List<CartItem> cart = getCart(session);
        if (cart.isEmpty()) {
            throw new IllegalStateException("Cart is empty");
        }

        Order order = new Order();
        order.setOrderDate(LocalDateTime.now());
        order.setPaid(false);
        order.setAccount(account == null || account.isBlank() ? "guest" : account);
        order.setTotalAmount(calculateTotal(cart));

        for (CartItem cartItem : cart) {
            OrderDetail detail = new OrderDetail();
            detail.setProductId(cartItem.getProduct().id());
            detail.setProductName(cartItem.getProduct().name());
            detail.setPrice(cartItem.getProduct().price());
            detail.setQuantity(cartItem.getQuantity());
            order.addDetail(detail);
        }

        Order savedOrder = orderRepository.save(order);
        session.removeAttribute(CART_SESSION_KEY);
        return savedOrder;
    }
}
