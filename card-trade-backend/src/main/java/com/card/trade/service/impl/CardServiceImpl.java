package com.card.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.card.trade.entity.Card;
import com.card.trade.mapper.CardMapper;
import com.card.trade.service.CardService;
import org.springframework.stereotype.Service;

@Service
public class CardServiceImpl extends ServiceImpl<CardMapper, Card> implements CardService {

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<Card> getCardsByPage(int page, int size) {
        Page<Card> cardPage = new Page<>(page, size);
        // 只返回有卖家的商品（userId不为null且价格大于0）
        return baseMapper.selectPage(cardPage, new QueryWrapper<Card>()
                .eq("status", 1)
                .isNotNull("user_id")
                .gt("price", 0));
    }

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<Card> getCardsByCategory(String category, int page, int size) {
        Page<Card> cardPage = new Page<>(page, size);
        return baseMapper.selectPage(cardPage, new QueryWrapper<Card>().eq("category", category).eq("status", 1));
    }

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<Card> searchCards(String keyword, String category, int page, int size) {
        Page<Card> cardPage = new Page<>(page, size);
        QueryWrapper<Card> wrapper = new QueryWrapper<>();

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("name", keyword).or().like("description", keyword));
        }

        if (category != null && !category.isEmpty()) {
            wrapper.eq("category", category);
        }

        wrapper.eq("status", 1);
        return baseMapper.selectPage(cardPage, wrapper);
    }

    @Override
    public boolean publishCard(Card card) {
        card.setStatus(1);
        return save(card);
    }

    @Override
    public boolean updateCard(Card card) {
        return updateById(card);
    }

    @Override
    public boolean offShelf(Long cardId) {
        Card card = getById(cardId);
        if (card == null) {
            return false;
        }
        card.setStatus(0);
        return updateById(card);
    }

    @Override
    public boolean onShelf(Long cardId) {
        Card card = getById(cardId);
        if (card == null) {
            return false;
        }
        card.setStatus(1);
        return updateById(card);
    }

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<Card> getCardsByUserId(Long userId, int page, int size) {
        Page<Card> cardPage = new Page<>(page, size);
        return baseMapper.selectPage(cardPage, new QueryWrapper<Card>().eq("user_id", userId));
    }

    @Override
    public boolean updateStatus(Long cardId, Integer status) {
        System.out.println("=== CardServiceImpl.updateStatus ===");
        System.out.println("cardId: " + cardId);
        System.out.println("status to set: " + status);
        
        Card card = getById(cardId);
        if (card == null) {
            System.out.println("Card not found!");
            return false;
        }
        
        System.out.println("Current card status: " + card.getStatus());
        card.setStatus(status);
        
        boolean result = updateById(card);
        System.out.println("Update result: " + result);
        
        // 验证更新是否成功
        Card updatedCard = getById(cardId);
        if (updatedCard != null) {
            System.out.println("Updated card status: " + updatedCard.getStatus());
        }
        
        return result;
    }

    @Override
    public java.util.List<Card> getCardsByName(String name) {
        return baseMapper.selectList(new QueryWrapper<Card>().eq("name", name));
    }

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<Card> getCardsBySellerId(Long sellerId, String category, int page, int size) {
        Page<Card> cardPage = new Page<>(page, size);
        QueryWrapper<Card> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", sellerId).eq("status", 1);
        
        if (category != null && !category.isEmpty()) {
            wrapper.eq("category", category);
        }
        
        return baseMapper.selectPage(cardPage, wrapper);
    }
}
