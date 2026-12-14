package com.programacion.distribuida.customers.dtos;

import lombok.*;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewOrderItemDto {
    private String isbn;
    private Integer quantity;
}
