package com.card.trade.controller;

import com.card.trade.entity.Cart;
import com.card.trade.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @PostMapping
    public Map<String, Object> addToCart(@RequestBody Map<String, Object> request) {
        System.out.println("===== 添加购物车请求到达 =====");
        System.out.println("请求参数: " + request);
        
        try {
            Long userId = Long.parseLong(request.get("userId").toString());
            Long cardId = Long.parseLong(request.get("cardId").toString());
            Integer quantity = request.get("quantity") != null ? (Integer) request.get("quantity") : 1;

            System.out.println("userId: " + userId + ", cardId: " + cardId + ", quantity: " + quantity);

            Cart cart = cartService.addToCart(userId, cardId, quantity);
            Map<String, Object> result = new HashMap<>();
            if (cart != null) {
                result.put("success", true);
                result.put("data", cart);
                result.put("message", "添加购物车成功");
            } else {
                result.put("success", false);
                result.put("message", "添加购物车失败");
            }
            return result;
        } catch (Exception e) {
            System.err.println("添加购物车异常: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "添加购物车失败: " + e.getMessage());
            return result;
        }
    }

    @GetMapping("/user/{userId}")
    public Map<String, Object> getCartByUserId(@PathVariable Long userId) {
        List<Cart> carts = cartService.getCartByUserId(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", carts);
        return result;
    }

    @PutMapping("/{id}")
    public Map<String, Object> updateCartItem(@PathVariable Long id, @RequestBody Map<String, Integer> request) {
        Integer quantity = request.get("quantity");
        boolean success = cartService.updateCartItem(id, quantity);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "更新成功" : "更新失败");
        return result;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> deleteCartItem(@PathVariable Long id) {
        boolean success = cartService.deleteCartItem(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "删除成功" : "删除失败");
        return result;
    }

    @DeleteMapping("/user/{userId}")
    public Map<String, Object> clearCart(@PathVariable Long userId) {
        boolean success = cartService.clearCart(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "清空成功" : "清空失败");
        return result;
    }
}