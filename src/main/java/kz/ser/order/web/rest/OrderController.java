package kz.ser.order.web.rest;


import kz.ser.order.application.abstractions.IOrderService;
import kz.ser.order.web.dto.request.CreateOrderItem;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final IOrderService orderService;

    @PostMapping
    public ResponseEntity<Long> createOrder(@RequestBody List<CreateOrderItem> items) {
        Long id = orderService.create(items);
        return new ResponseEntity<>(id, HttpStatus.CREATED);
    }

    @PostMapping("{id}/confirm")
    public ResponseEntity<Void> confirmOrder(@PathVariable Long id) {
        orderService.confirm(id);
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }

    @PostMapping("{id}/cancel")
    public ResponseEntity<Void> cancelOrder(@PathVariable Long id) {
        orderService.cancel(id);
        return new ResponseEntity<>(HttpStatus.ACCEPTED);
    }
}
