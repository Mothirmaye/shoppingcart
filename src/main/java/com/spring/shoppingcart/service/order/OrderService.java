package com.spring.shoppingcart.service.order;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.spring.shoppingcart.dto.OrderDto;
import com.spring.shoppingcart.enums.OrderStatus;
import com.spring.shoppingcart.exception.ResourceNotFoundException;
import com.spring.shoppingcart.model.Cart;
import com.spring.shoppingcart.model.Order;
import com.spring.shoppingcart.model.OrderItem;
import com.spring.shoppingcart.model.Product;
import com.spring.shoppingcart.repository.CartRepository;
import com.spring.shoppingcart.repository.OrderRepository;
import com.spring.shoppingcart.repository.ProductRepository;
import com.spring.shoppingcart.service.cart.ICartService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService implements IOrderService {

	private final OrderRepository orderRepository;
	private final ProductRepository productRepository;
	private final ICartService cartService;
	private final ModelMapper modelMapper;

	@Transactional
	@Override
	public Order placeOrder(Long userId) {
		Cart cart = cartService.getCartByUserId(userId);
		Order order = createOrder(cart);
		List<OrderItem> orderItemList  = createOrderItems(order, cart);
		order.setOrderItems(new HashSet<>(orderItemList));
		order.setTotalAmount(calculateTotalAmount(orderItemList));
		Order savedOrder = orderRepository.save(order);
		cartService.clearCart(cart.getId());
		return savedOrder;
	}

	private Order createOrder(Cart cart){
		Order order = new Order();
		order.setUser(cart.getUser());
		order.setOrderStatus(OrderStatus.PENDING);
		order.setOrderDate(LocalDate.now());
		return order;
		
		
	}
	private List<OrderItem> createOrderItems(Order order, Cart cart) {
		return cart.getItems().stream().map(cartItem -> {
			Product product =cartItem.getProduct();
			product.setInventory(product.getInventory() - cartItem.getQuantity());
			productRepository.save(product);
			return new OrderItem(order, product, cartItem.getQuantity(), cartItem.getUnitPrice());
		}).toList();
	}

	private BigDecimal calculateTotalAmount(List<OrderItem> orderItems) {

		return orderItems.stream().map(items -> items.getPrice().multiply(new BigDecimal(items.getQuantity())))
				.reduce(BigDecimal.ZERO, BigDecimal::add);

	}

	@Override
	public OrderDto getOrder(Long orderId) {
		// TODO Auto-generated method stub
		return orderRepository.findById(orderId)
				.map(this::convertToDto)
				.orElseThrow(()-> new ResourceNotFoundException("order not found"));
	}
	@Override
	public List<OrderDto> getUserOrders(Long userId){
		List<Order> orders =  orderRepository.findByUserId(userId);
		return orders.stream().map(this::convertToDto).toList();
	}

	@Override
	public OrderDto convertToDto(Order order) {
		return modelMapper.map(order,OrderDto.class);
		
	}
}
