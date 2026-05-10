package com.card.trade.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PublishCardRequest {
    private Long userId;
    private String name;
    private String description;
    private String category;
    private BigDecimal price;
    private Integer stock;
    private List<String> images;
}
