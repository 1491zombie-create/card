package com.card.trade.controller;

import com.card.trade.dto.PublishCardRequest;
import com.card.trade.entity.Card;
import com.card.trade.service.CardService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    @Autowired
    private CardService cardService;

    @Autowired
    private ObjectMapper objectMapper;

    @PostMapping
    public Map<String, Object> publishCard(@RequestBody PublishCardRequest request) {
        System.out.println("=== CardController.publishCard ===");
        System.out.println("Received request: " + request);
        System.out.println("Card name: " + request.getName());
        System.out.println("Card category: " + request.getCategory());
        System.out.println("Card price: " + request.getPrice());
        System.out.println("Card stock: " + request.getStock());
        System.out.println("Card userId: " + request.getUserId());
        System.out.println("Card images: " + request.getImages());
        
        try {
            Card card = new Card();
            card.setName(request.getName());
            card.setCategory(request.getCategory());
            card.setPrice(request.getPrice());
            card.setStock(request.getStock());
            card.setUserId(request.getUserId());
            card.setDescription(request.getDescription());
            card.setStatus(1);
            
            // 将 images 数组转换为 JSON 字符串
            if (request.getImages() != null && !request.getImages().isEmpty()) {
                card.setImages(objectMapper.writeValueAsString(request.getImages()));
            }
            
            boolean success = cardService.publishCard(card);
            Map<String, Object> result = new HashMap<>();
            result.put("success", success);
            result.put("message", success ? "发布成功" : "发布失败");
            return result;
        } catch (JsonProcessingException e) {
            System.err.println("JSON序列化失败: " + e.getMessage());
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "发布失败: 图片数据处理失败");
            return result;
        } catch (Exception e) {
            System.err.println("发布商品失败: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "发布失败: " + e.getMessage());
            return result;
        }
    }

    @GetMapping
    public Map<String, Object> getCards(@RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        com.baomidou.mybatisplus.core.metadata.IPage<Card> cards = cardService.getCardsByPage(page, size);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", cards);
        return result;
    }

    @GetMapping("/category/{category}")
    public Map<String, Object> getCardsByCategory(@PathVariable String category, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        com.baomidou.mybatisplus.core.metadata.IPage<Card> cards = cardService.getCardsByCategory(category, page, size);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", cards);
        return result;
    }

    @GetMapping("/search")
    public Map<String, Object> searchCards(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        com.baomidou.mybatisplus.core.metadata.IPage<Card> cards = cardService.searchCards(keyword, category, page, size);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", cards);
        return result;
    }

    @GetMapping("/{id}")
    public Map<String, Object> getCardById(@PathVariable Long id) {
        Card card = cardService.getById(id);
        Map<String, Object> result = new HashMap<>();
        if (card != null) {
            result.put("success", true);
            result.put("data", card);
        } else {
            result.put("success", false);
            result.put("message", "卡牌不存在");
        }
        return result;
    }

    @PutMapping("/{id}")
    public Map<String, Object> updateCard(@PathVariable Long id, @RequestBody Card card) {
        card.setId(id);
        boolean success = cardService.updateCard(card);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "更新成功" : "更新失败");
        return result;
    }

    @PutMapping("/{id}/off-shelf")
    public Map<String, Object> offShelf(@PathVariable Long id) {
        boolean success = cardService.offShelf(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "下架成功" : "下架失败");
        return result;
    }

    @PutMapping("/{id}/on-shelf")
    public Map<String, Object> onShelf(@PathVariable Long id) {
        boolean success = cardService.onShelf(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "上架成功" : "上架失败");
        return result;
    }

    /**
     * 根据用户ID获取商品列表（卖家视角）
     */
    @GetMapping("/user/{userId}")
    public Map<String, Object> getCardsByUserId(@PathVariable Long userId, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        System.out.println("=== CardController.getCardsByUserId ===");
        System.out.println("userId: " + userId + ", page: " + page + ", size: " + size);
        
        com.baomidou.mybatisplus.core.metadata.IPage<Card> cards = cardService.getCardsByUserId(userId, page, size);
        
        System.out.println("Total cards found: " + cards.getTotal());
        System.out.println("Records size: " + (cards.getRecords() != null ? cards.getRecords().size() : 0));
        if (cards.getRecords() != null) {
            for (Card card : cards.getRecords()) {
                System.out.println("Card: id=" + card.getId() + ", name=" + card.getName() + ", userId=" + card.getUserId());
            }
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", cards);
        return result;
    }

    /**
     * 更新商品状态（上架/下架）
     */
    @PutMapping("/{id}/status")
    public Map<String, Object> updateStatus(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        Integer status = (Integer) request.get("status");
        System.out.println("=== 更新商品状态 ===");
        System.out.println("id: " + id);
        System.out.println("status: " + status);
        boolean success = cardService.updateStatus(id, status);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "状态更新成功" : "状态更新失败");
        return result;
    }

    /**
     * 删除商品
     */
    @DeleteMapping("/{id}")
    public Map<String, Object> deleteCard(@PathVariable Long id) {
        boolean success = cardService.removeById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "删除成功" : "删除失败");
        return result;
    }

    /**
     * 获取卡牌的卖家信息
     */
    @GetMapping("/{id}/seller")
    public Map<String, Object> getCardSeller(@PathVariable Long id) {
        Card card = cardService.getById(id);
        Map<String, Object> result = new HashMap<>();
        if (card != null) {
            result.put("success", true);
            result.put("data", card);
        } else {
            result.put("success", false);
            result.put("message", "卡牌不存在");
        }
        return result;
    }

    /**
     * 根据卖家ID获取已上架商品（支持分类筛选）
     */
    @GetMapping("/seller/{sellerId}")
    public Map<String, Object> getCardsBySellerId(
            @PathVariable Long sellerId,
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        System.out.println("=== CardController.getCardsBySellerId ===");
        System.out.println("sellerId: " + sellerId + ", category: " + category + ", page: " + page + ", size: " + size);
        
        com.baomidou.mybatisplus.core.metadata.IPage<Card> cards = cardService.getCardsBySellerId(sellerId, category, page, size);
        
        System.out.println("Total cards found: " + cards.getTotal());
        System.out.println("Records size: " + (cards.getRecords() != null ? cards.getRecords().size() : 0));
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", cards);
        return result;
    }

    /**
     * 根据商品名称获取所有卖家（C2C模式：同一商品可由多个卖家出售）
     */
    @GetMapping("/name/{name}")
    public Map<String, Object> getCardsByName(@PathVariable String name) {
        System.out.println("=== CardController.getCardsByName ===");
        System.out.println("name: " + name);
        
        java.util.List<Card> cards = cardService.getCardsByName(name);
        
        System.out.println("Found " + cards.size() + " cards with name: " + name);
        for (Card card : cards) {
            System.out.println("Card: id=" + card.getId() + ", price=" + card.getPrice() + ", userId=" + card.getUserId());
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", cards);
        return result;
    }
}
