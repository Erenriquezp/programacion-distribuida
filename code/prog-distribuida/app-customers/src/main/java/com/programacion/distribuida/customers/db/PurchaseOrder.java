package com.programacion.distribuida.customers.db;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchaseorder")
@Getter
@Setter
@ToString
public class PurchaseOrder {

    public static final int STATUS_PLACED = 0;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "placedon")
    private LocalDateTime placedOn;

    @Column(name = "deliveredon")
    private LocalDateTime deliveredOn;

    private Integer status;
    private Integer total;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    @ToString.Exclude
    private Customer customer;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    @OrderBy("id.idx")
    @ToString.Exclude
    private List<LineItem> items = new ArrayList<>();

    public void addItem(String bookIsbn, Integer quantity) {
        var item = new LineItem();
        item.setId(new LineItemId(null, items.size()));
        item.setOrder(this);
        item.setBookIsbn(bookIsbn);
        item.setQuantity(quantity);
        items.add(item);
    }
}
