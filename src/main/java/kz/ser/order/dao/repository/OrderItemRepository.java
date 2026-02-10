package kz.ser.order.dao.repository;

import kz.ser.order.dao.models.OrderItem;
import kz.ser.order.dao.models.OrderItemId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, OrderItemId> {

    List<OrderItem> findByOrderId(Long orderId);
}
