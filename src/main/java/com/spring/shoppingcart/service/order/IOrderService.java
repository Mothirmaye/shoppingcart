package com.spring.shoppingcart.service.order;

import java.util.List;

import com.spring.shoppingcart.dto.OrderDto;
import com.spring.shoppingcart.model.Order;

public interface IOrderService {
	
	Order placeOrder(Long userId);
	OrderDto getOrder(Long userId);
	List<OrderDto> getUserOrders(Long userId);
	OrderDto convertToDto(Order order);

}
