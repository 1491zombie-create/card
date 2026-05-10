package com.card.trade.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.card.trade.entity.CardType;
import com.card.trade.mapper.CardTypeMapper;
import com.card.trade.service.CardTypeService;
import org.springframework.stereotype.Service;

@Service
public class CardTypeServiceImpl extends ServiceImpl<CardTypeMapper, CardType> implements CardTypeService {
}
