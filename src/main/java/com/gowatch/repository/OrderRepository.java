package com.gowatch.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.gowatch.entity.Order;
import com.gowatch.entity.User;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository <Order, String> {
    List<Order> findByUser(User user);
}
