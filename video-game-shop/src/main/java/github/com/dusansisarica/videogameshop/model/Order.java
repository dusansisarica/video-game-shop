package github.com.dusansisarica.videogameshop.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import github.com.dusansisarica.videogameshop.enums.OrderStatus;

import javax.persistence.*;
import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToMany(mappedBy = "order")
    @NotNull
    private List<PurchasedItem> purchasedItems;

    @Column
    @JsonFormat(pattern = "dd/MM/yyyy")
    @NotNull
    private Date orderDate;

    @Column
    @Enumerated(EnumType.STRING)
    @NotNull
    private OrderStatus orderStatus;

    @ManyToOne
    @JoinColumn(name = "user_id")
    @NotNull
    private User user;

    @Column
    @NotNull
    private Double totalPrice = 0.0;

    private String deliveryNote;

//    private float calculateOrderPrice() {
//        float totalPrice = 0;
//        for (PurchasedItem item : purchasedItems) {
//            totalPrice += item.getCartItem().getQuantity() * item.getCartItem().getGame().get;
//        }
//    }
}
