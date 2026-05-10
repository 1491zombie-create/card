package com.card.trade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.card.trade.entity.Cart;

import java.util.List;

public interface CartService extends IService<Cart> {
    Cart addToCart(Long userId, Long cardId, Integer quantity);
    List<Cart> getCartByUserId(Long userId);
    boolean updateCartItem(Long id, Integer quantity);
    boolean deleteCartItem(Long id);
    boolean clearCart(Long userId);
}