package org.reflux.bookstore.document;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.Iterator;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@Document("orders")
public class Order implements Serializable {
    @Id
    private String id;
    @Transient
    private Account account;
    private Address shippingAddress;
    @Getter(AccessLevel.NONE)
    private Address billingAddress;
    @Builder.Default
    private boolean billingSameAsShipping = true;
    private Date orderDate;
    private Date deliveryDate;
    @Builder.Default
    private BigDecimal totalOrderPrice = BigDecimal.ZERO;
    @Builder.Default
    private List<OrderDetail> orderDetails = new ArrayList<>();

    public Address getBillingAddress() {
        if (billingSameAsShipping) {
            return shippingAddress;
        }
        return billingAddress;
    }

    public int getTotalNumberOfBooks() {
        return orderDetails.stream().map(OrderDetail::getQuantity).reduce(0, Integer::sum);
    }

    public void updateOrderDetails() {
        BigDecimal total = BigDecimal.ZERO;
        Iterator<OrderDetail> details = this.orderDetails.iterator();
        while (details.hasNext()) {
            OrderDetail detail = details.next();
            if (detail.getQuantity() <= 0) {
                details.remove();
            } else {
                total = total.add(detail.getPrice());

            }
        }
        this.totalOrderPrice = total.setScale(2, RoundingMode.HALF_UP);
    }

    public void addOrderDetail(OrderDetail detail) {
        this.orderDetails.add(detail);
        this.totalOrderPrice = this.totalOrderPrice.add(detail.getPrice());
    }
}
