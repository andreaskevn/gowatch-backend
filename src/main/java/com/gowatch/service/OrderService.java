package com.gowatch.service;

import com.gowatch.dto.OrderDetailRequest;
import com.gowatch.dto.OrderDetailResponse;
import com.gowatch.dto.OrderRequest;
import com.gowatch.dto.OrderResponse;
import com.gowatch.entity.*;
import com.gowatch.repository.MovieRepository;
import com.gowatch.repository.OrderRepository;
import com.gowatch.repository.UserRepository;
import com.gowatch.config.MidtransConfig;

import com.midtrans.httpclient.SnapApi;
import com.midtrans.httpclient.error.MidtransError;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final MovieRepository movieRepository;
    private final UserRepository userRepository;
    private final SnapApi snapApi;

    @Value("${midtrans.server.key}")
    private String midtransServerKey;

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        System.out.println(email);

        User user = userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));

        List<Long> movieIds = request.getOrderDetails().stream().map(OrderDetailRequest::getMovie_id).collect(Collectors.toList());

        Map<Long, Movie> movieMap = movieRepository.findAllById(movieIds).stream().collect(Collectors.toMap(Movie::getMovie_id, Function.identity()));

        if (movieMap.size() != movieIds.size()) throw new RuntimeException("One or more movies not found.");

        int totalAmount = movieMap.values().stream().mapToInt(Movie::getPrice).sum();

        Order order = new Order();
        String orderId = "gowatch-" + UUID.randomUUID().toString();
        order.setOrder_id(orderId);
        order.setUser(user);
        order.setTotal_amount(totalAmount);
        order.setStatus("PENDING");
        order.setCreated_at(LocalDateTime.now());

        List<OrderDetail> orderDetails = movieIds.stream().map(movie_id -> {
            Movie movie = movieMap.get(movie_id);
            OrderDetail detail = new OrderDetail();
            detail.setOrder(order);
            detail.setMovie(movie);
            detail.setPrice(movie.getPrice());
            return detail;
        }).collect(Collectors.toList());
        order.setOrderDetails(orderDetails);
        orderRepository.save(order);

        String snapToken = createMidtransSnapToken(order);

        order.setSnap_token(snapToken);
        Order savedOrder = orderRepository.save(order);

        return mapOrderToResponse(savedOrder);
    }

private String createMidtransSnapToken(Order order) {
    try {
        Map<String, Object> transactionDetails = new HashMap<>();
        transactionDetails.put("order_id", order.getOrder_id());
        transactionDetails.put("gross_amount", order.getTotal_amount());

        List<Map<String, Object>> itemDetails = new ArrayList<>();
        for (OrderDetail detail : order.getOrderDetails()) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", detail.getMovie().getMovie_id().toString());
            item.put("price", detail.getPrice());
            item.put("quantity", 1);
            item.put("name", detail.getMovie().getTitle());
            itemDetails.add(item);
        }

        Map<String, String> customerDetails = new HashMap<>();
        customerDetails.put("first_name", order.getUser().getName());
        customerDetails.put("email", order.getUser().getEmail());

        Map<String, Object> params = new HashMap<>();
        params.put("transaction_details", transactionDetails);
//        params.put("trans")
        params.put("item_details", itemDetails);
        params.put("customer_details", customerDetails);

        return SnapApi.createTransactionToken(params);

    } catch (MidtransError e) {
        System.err.println("Midtrans Error: " + e.getMessage());
        throw new RuntimeException("Failed to create Midtrans Snap Token: " + e.getMessage());
    }
}

    private OrderResponse mapOrderToResponse(Order order) {
        List<OrderDetailResponse> details = order.getOrderDetails().stream()
                .map(detail -> new OrderDetailResponse(
                        detail.getOrder_detail_id(),
                        detail.getMovie().getMovie_id(),
                        detail.getMovie().getTitle(),
                        detail.getPrice()
                ))
                .collect(Collectors.toList());

        return new OrderResponse(
                order.getOrder_id(),
                order.getUser().getUser_id(),
                order.getTotal_amount(),
                order.getStatus(),
                order.getCreated_at(),
                order.getSnap_token(),
                details
        );
    }
}


