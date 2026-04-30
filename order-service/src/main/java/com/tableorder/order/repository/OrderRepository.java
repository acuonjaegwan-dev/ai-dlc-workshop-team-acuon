package com.tableorder.order.repository;

import com.tableorder.order.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByStoreIdAndTableIdAndSessionIdOrderByCreatedAtDesc(Long storeId, Long tableId, Long sessionId);

    List<Order> findByStoreIdAndTableIdOrderByCreatedAtDesc(Long storeId, Long tableId);

    List<Order> findByStoreIdOrderByCreatedAtDesc(Long storeId);

    List<Order> findBySessionId(Long sessionId);
}
