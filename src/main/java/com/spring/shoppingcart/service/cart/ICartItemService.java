package com.spring.shoppingcart.service.cart;

import com.spring.shoppingcart.model.CartItem;

public interface ICartItemService {
	
	void addItemtoCart(Long cartId,Long productId,int quantity);
	void removeItemFromCart(Long cartID,Long productId);
	void updateItemQuantity(Long cartId,Long productId,int quantity);
	CartItem getCartItem(Long cartId, Long productId);

}
