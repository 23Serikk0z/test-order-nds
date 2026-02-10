package kz.ser.order.dao.models;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@IdClass(OrderItemId.class)
@Table(name = "order_item")
public class OrderItem {

    @Id
    private Long orderId;

    @Id
    private Long productId;

    private Integer qty;
}
