package com.programacion.distribuida.customers.dtos;

import lombok.*;

import java.util.List;

@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NewOrderDto {
    private List<NewOrderItemDto> items;
}
