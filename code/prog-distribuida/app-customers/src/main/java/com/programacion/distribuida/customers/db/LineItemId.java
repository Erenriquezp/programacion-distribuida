package com.programacion.distribuida.customers.db;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Embeddable
@Getter
@Setter
@ToString
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
public class LineItemId implements Serializable {

    @Column(name = "order_id")
    private Long orderId;

    private Integer idx;
}
