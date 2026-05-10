package com.card.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.card.trade.entity.Card;
import com.card.trade.entity.Cart;
import com.card.trade.mapper.CartMapper;
import com.card.trade.service.CardService;
import com.card.trade.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements CartService {

    @Autowired
    private CardService cardService;

    @Override
    @Transactional
    public Cart addToCart(Long userId, Long cardId, Integer quantity) {
        System.out.println("===== CartServiceImpl.addToCart =====");
        System.out.println("userId: " + userId + ", cardId: " + cardId + ", quantity: " + quantity);
        
        // 检查是否已存在
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("card_id", cardId);
        Cart existingCart = getOne(queryWrapper);
        System.out.println("Existing cart found: " + (existingCart != null));

        if (existingCart != null) {
            // 已存在，更新数量
            System.out.println("Updating existing cart, current quantity: " + existingCart.getQuantity());
            existingCart.setQuantity(existingCart.getQuantity() + quantity);
            existingCart.setUpdateTime(new Date());
            boolean updateResult = updateById(existingCart);
            System.out.println("Update result: " + updateResult);
            return existingCart;
        } else {
            // 不存在，创建新记录
            System.out.println("Creating new cart item");
            Card card = cardService.getById(cardId);
            System.out.println("Card found: " + (card != null));
            
            if (card == null) {
                System.out.println("Card not found, returning null");
                return null;
            }

            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setCardId(cardId);
            cart.setQuantity(quantity);
            cart.setPrice(card.getPrice());
            cart.setCreateTime(new Date());
            cart.setUpdateTime(new Date());
            
            boolean saveResult = save(cart);
            System.out.println("Save result: " + saveResult);
            System.out.println("Saved cart id: " + (cart.getId() != null ? cart.getId() : "null"));
            
            return cart;
        }
    }

    @Override
    public List<Cart> getCartByUserId(Long userId) {
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).orderByDesc("create_time");
        return list(queryWrapper);
    }

    @Override
    @Transactional
    public boolean updateCartItem(Long id, Integer quantity) {
        Cart cart = getById(id);
        if (cart == null) {
            return false;
        }
        if (quantity <= 0) {
            return removeById(id);
        }
        cart.setQuantity(quantity);
        cart.setUpdateTime(new Date());
        return updateById(cart);
    }

    @Override
    @Transactional
    public boolean deleteCartItem(Long id) {
        System.out.println("Deleting cart item with id: " + id);
        boolean result = removeById(id);
        System.out.println("Delete result: " + result);
        return result;
    }

    @Override
    @Transactional
    public boolean clearCart(Long userId) {
        QueryWrapper<Cart> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        return remove(queryWrapper);
    }
}