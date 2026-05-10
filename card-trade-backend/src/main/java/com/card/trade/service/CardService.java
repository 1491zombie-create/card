package com.card.trade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.card.trade.entity.Card;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.util.List;

public interface CardService extends IService<Card> {
    IPage<Card> getCardsByPage(int page, int size);
    IPage<Card> getCardsByCategory(String category, int page, int size);
    IPage<Card> getCardsByUserId(Long userId, int page, int size);
    IPage<Card> searchCards(String keyword, String category, int page, int size);
    boolean publishCard(Card card);
    boolean updateCard(Card card);
    boolean offShelf(Long cardId);
    boolean onShelf(Long cardId);
    boolean updateStatus(Long cardId, Integer status);
    List<Card> getCardsByName(String name);
    IPage<Card> getCardsBySellerId(Long sellerId, String category, int page, int size);
}
