package com.card.trade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.card.trade.entity.Logistics;

public interface LogisticsService extends IService<Logistics> {
    Logistics createLogistics(Logistics logistics);
    Logistics getLogisticsByOrderId(Long orderId);
    boolean updateLogisticsStatus(Long logisticsId, String status);
    boolean updateLogisticsInfo(Long logisticsId, String logisticsCompany, String trackingNumber);
}
