package kz.ser.order.application.implementations;

import jakarta.persistence.EntityNotFoundException;
import kz.ser.order.application.abstractions.IOrderService;
import kz.ser.order.dao.models.Order;
import kz.ser.order.dao.models.OrderItem;
import kz.ser.order.dao.models.Status;
import kz.ser.order.dao.repository.OrderItemRepository;
import kz.ser.order.dao.repository.OrderRepository;
import kz.ser.order.dao.repository.StockRepository;
import kz.ser.order.infastructure.exceptions.ConflictException;
import kz.ser.order.infastructure.metrics.Metrics;
import kz.ser.order.web.dto.request.CreateOrderItem;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService implements IOrderService {
    private final StockRepository stockRepository;
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final Metrics metrics;

    @Override
    @Transactional
    public Long create(List<CreateOrderItem> items) {

        long start = System.currentTimeMillis();

        try {

            Order order = new Order();
            order.setStatus(Status.NEW);

            orderRepository.save(order);

            var orderItems = new ArrayList<OrderItem>();

            for (var item : items) {
                boolean reserved = stockRepository.reserveStock(item.getProductId(), item.getQty());
                if (!reserved) {
                    throw new ConflictException("Stock reserved for product " + item.getProductId() + " " + item.getQty());
                }

                orderItems.add(new OrderItem(order.getId(), item.getProductId(), item.getQty()));
            }

            orderItemRepository.saveAll(orderItems);


            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCommit() {
                            try {
                                log.info("Order has been created");
                                ///  Тут тоже что типа такое
                            } catch (Exception e) {
                                log.error("Тут сделаем DTL topic/worker");
                                log.error(e.getMessage());
                            }
                        }
                    }
            );
            metrics.recordSuccess(System.currentTimeMillis() - start);

            return order.getId();

        } catch (ConflictException e) {
            metrics.recordConflict(System.currentTimeMillis() - start);
            throw e;
        }
    }

    private Order findById(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Order not found"));
    }

    @Override
    @Transactional
    public void confirm(Long id) {
        var order = findById(id);

        if (order.getStatus() != Status.NEW) {
            throw new ConflictException("Order cannot be confirmed from status " + order.getStatus());
        }
        order.setStatus(Status.CONFIRMED);
    }

    @Override
    @Transactional
    public void cancel(Long id) {
        var order = findById(id);

        if (order.getStatus() != Status.NEW) {
            throw new ConflictException("Order cannot be canceled from status " + order.getStatus());
        }

        var items = orderItemRepository.findByOrderId(id);

        for (var item : items) {
            stockRepository.releaseStock(item.getProductId(), item.getQty());
        }

        order.setStatus(Status.CANCELLED);
    }

}
