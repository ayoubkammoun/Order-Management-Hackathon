package com.order.management.infrastructure.adapter.in.rest;

import com.order.management.domain.model.Order;
import com.order.management.domain.model.OrderItem;
import com.order.management.infrastructure.adapter.in.rest.dto.*;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * MapStruct mapper to convert between DTOs and domain models
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderDtoMapper {
    Order toDomain(CreateOrderRequest request);
    OrderResponse toResponse(Order order);
    OrderItem toItemDomain(OrderItemRequest request);
    OrderItemResponse toItemResponse(OrderItem item);
}
