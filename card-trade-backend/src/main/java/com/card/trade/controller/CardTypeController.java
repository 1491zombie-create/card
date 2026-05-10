package com.card.trade.controller;

import com.card.trade.entity.CardType;
import com.card.trade.service.CardTypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/card-types")
public class CardTypeController {

    @Autowired
    private CardTypeService cardTypeService;

    @PostMapping
    public Map<String, Object> createCardType(@RequestBody CardType cardType) {
        boolean success = cardTypeService.save(cardType);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "创建成功" : "创建失败");
        return result;
    }

    @GetMapping
    public Map<String, Object> getCardTypes() {
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", cardTypeService.list());
        return result;
    }

    @GetMapping("/{id}")
    public CardType getCardTypeById(@PathVariable Long id) {
        return cardTypeService.getById(id);
    }

    @PutMapping("/{id}")
    public Map<String, Object> updateCardType(@PathVariable Long id, @RequestBody CardType cardType) {
        cardType.setId(id);
        boolean success = cardTypeService.updateById(cardType);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "更新成功" : "更新失败");
        return result;
    }

    @DeleteMapping("/{id}")
    public Map<String, Object> deleteCardType(@PathVariable Long id) {
        boolean success = cardTypeService.removeById(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "删除成功" : "删除失败");
        return result;
    }
}
