package kz.ser.order.dao.repository;

import kz.ser.order.dao.models.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
}
