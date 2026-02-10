package kz.ser.order.application.abstractions;


import kz.ser.order.web.dto.request.CreateOrderItem;

import java.util.List;

public interface IOrderService {
    Long create(List<CreateOrderItem> items);

    void confirm(Long id);

    void cancel(Long id);
}
