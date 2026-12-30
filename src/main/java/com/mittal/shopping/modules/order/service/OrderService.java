package com.mittal.shopping.modules.order.service;

import com.mittal.shopping.common.email.EmailService;
import com.mittal.shopping.common.exception.BusinessException;
import com.mittal.shopping.common.exception.ResourceNotFoundException;
import com.mittal.shopping.modules.cart.entity.Cart;
import com.mittal.shopping.modules.cart.entity.CartItem;
import com.mittal.shopping.modules.cart.repository.CartRepository;
import com.mittal.shopping.modules.order.dto.OrderItemResponse;
import com.mittal.shopping.modules.order.dto.OrderResponse;
import com.mittal.shopping.modules.order.entity.Order;
import com.mittal.shopping.modules.order.entity.OrderItem;
import com.mittal.shopping.modules.order.enums.OrderStatus;
import com.mittal.shopping.modules.order.repository.OrderRepository;
import com.mittal.shopping.modules.user.entity.User;
import com.mittal.shopping.modules.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class OrderService {

    private final UserRepository userRepository;
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;

    private final EmailService emailService;

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    @Transactional
    public OrderResponse createOrder(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(
                        () -> new ResourceNotFoundException("User Not Found, Email: " + email)
                );

        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Cart Not Found, User: " + user)
                );

        List<CartItem> cartItems = cart.getCartItems();

        if (cartItems.isEmpty()) {
            throw new BusinessException("Cart is empty");
        }

        Order order = new Order();
        order.setUser(user);

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(cartItem.getProduct())
                    .quantity(cartItem.getQuantity())
                    .price(cartItem.getProduct().getPrice())
                    .build();

            totalAmount = totalAmount.add(orderItem.getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity())));

            orderItems.add(orderItem);
        }

        order.setOrderItems(orderItems);
        order.setTotalAmount(totalAmount);
        order.setStatus(OrderStatus.PLACED);

        Order savedOrder = orderRepository.save(order);

        cart.getCartItems().clear();
        cartRepository.save(cart);

        sendOrderConfirmationEmail(savedOrder);

        return mapToResponse(savedOrder);

    }

    public List<OrderResponse> getMyOrder(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(
                        () -> new ResourceNotFoundException("User Not Found, Email: " + email)
                );

        List<Order> orders = orderRepository.findByUser(user);

        return orders.stream().map(this::mapToResponse).toList();

    }

    private OrderResponse mapToResponse(Order order) {

        List<OrderItemResponse> orderItemResponses = new ArrayList<>();
        for (OrderItem orderItem : order.getOrderItems()) {
            orderItemResponses.add(mapToResponse(orderItem));
        }

        return OrderResponse.builder()
                .orderId(order.getId())
                .items(orderItemResponses)
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .build();

    }

    private OrderItemResponse mapToResponse(OrderItem orderItem) {

        return OrderItemResponse.builder()
                .productId(orderItem.getProduct().getId())
                .productName(orderItem.getProduct().getTitle())
                .quantity(orderItem.getQuantity())
                .price(orderItem.getPrice())
                .subTotal(orderItem.getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity())))
                .build();

    }


    private void sendOrderConfirmationEmail(Order order) {

        StringBuilder emailBody = new StringBuilder();

        emailBody.append("Hello ")
                .append(order.getUser().getName())
                .append(",\n\n");

        emailBody.append("Thank you for shopping with us!\n");
        emailBody.append("Your order has been successfully placed.\n\n");

        emailBody.append("Order ID: ")
                .append(order.getId())
                .append("\n");

        emailBody.append("Order Status: ")
                .append(order.getStatus())
                .append("\n\n");

        emailBody.append("Order Details:\n");

        for (OrderItem item : order.getOrderItems()) {

            BigDecimal subtotal = item.getPrice()
                    .multiply(BigDecimal.valueOf(item.getQuantity()));

            emailBody.append("\nProduct: ")
                    .append(item.getProduct().getTitle());

            emailBody.append("\nQuantity: ")
                    .append(item.getQuantity());

            emailBody.append("\nPrice: Rs. ")
                    .append(item.getPrice());

            emailBody.append("\nSubtotal: Rs. ")
                    .append(subtotal)
                    .append("\n");
        }

        emailBody.append("\nTotal Amount: Rs. ")
                .append(order.getTotalAmount());

        emailBody.append("\n\nThank you for choosing Shopping App!");
        emailBody.append("\nShopping App Team");

        try {

            emailService.sendEmail(
                    order.getUser().getEmail(),
                    "Order Confirmation - Order #" + order.getId(),
                    emailBody.toString()
            );

            log.info("Order confirmation email sent. orderId={}",
                    order.getId());

        } catch (MailException ex) {

            log.error("Failed to send order confirmation email. orderId={}",
                    order.getId(), ex);
        }
    }


}
