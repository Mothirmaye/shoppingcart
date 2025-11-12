package com.spring.shoppingcart.service.cart;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.spring.shoppingcart.exception.ProductNotFoundException;
import com.spring.shoppingcart.model.Cart;
import com.spring.shoppingcart.model.CartItem;
import com.spring.shoppingcart.model.Product;
import com.spring.shoppingcart.repository.CartItemRepository;
import com.spring.shoppingcart.repository.CartRepository;
import com.spring.shoppingcart.service.product.IProductService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartItemService implements ICartItemService{
	
	private final CartItemRepository cartItemRepository;
	private final CartRepository cartRepository;
	private final IProductService productService;
	private final ICartService cartService;

	@Override
	public void addItemtoCart(Long cartId, Long productId, int quantity) {

		//get cart
		Cart cart = cartService.getCart(cartId);
		//get the product
		Product product = productService.getProductById(productId);
		//check if product exists in cart
		CartItem cartItem = cart.getItems().stream().filter(item->item.getProduct().getId().equals(productId)).findFirst().orElse(new CartItem());
		//if yes,increase quantity with requested quantity
		//if no, intiate new cart item entry
		
		if(cartItem.getId()==null) {
			cartItem.setProduct(product);
			cartItem.setCart(cart);
			cartItem.setQuantity(quantity);
			cartItem.setUnitPrice(product.getPrice());
		}
		
		else {
			cartItem.setQuantity(cartItem.getQuantity()+quantity);
		}
		
		cartItem.setTotalPrice();
		cart.addItem(cartItem);
		cartItemRepository.save(cartItem);
		cartRepository.save(cart);
		
	}

	@Override
	public void removeItemFromCart(Long cartID, Long productId) {
		// TODO Auto-generated method stub
		
		Cart cart = cartService.getCart(cartID);
		CartItem itemToRemove = 
				
				getCartItem(cartID,productId);
		cart.removeItem(itemToRemove);
		cartRepository.save(cart);
		
	}

	@Override
	public void updateItemQuantity(Long cartId, Long productId, int quantity) {
		Cart cart = cartService.getCart(cartId);
		cart.getItems().stream()
		.filter(item->item.getProduct().getId().equals(productId))
		.findFirst().ifPresent(item->{
			item.setQuantity(quantity);
			item.setUnitPrice(item.getProduct().getPrice());
			item.setTotalPrice();
		});
		
		BigDecimal totalAmount = cart.getItems().stream().map(CartItem :: getTotalPrice)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		cart.setTotalAmount(totalAmount);
		cartRepository.save(cart);
	}
	
	@Override
	public CartItem getCartItem(Long cartId,Long productId) {
		Cart cart = cartService.getCart(cartId);
		return cart.getItems().stream()
		.filter(item-> item.getProduct().getId().equals(productId))
		.findFirst()
		.orElseThrow(()-> new ProductNotFoundException("product not found"));
	}

}
