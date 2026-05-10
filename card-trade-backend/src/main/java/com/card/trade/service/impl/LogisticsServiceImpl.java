package com.card.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.card.trade.entity.Logistics;
import com.card.trade.mapper.LogisticsMapper;
import com.card.trade.service.LogisticsService;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class LogisticsServiceImpl extends ServiceImpl<LogisticsMapper, Logistics> implements LogisticsService {

    @Override
    public Logistics createLogistics(Logistics logistics) {
        logistics.setStatus("pending");
        logistics.setCreateTime(new Date());
        logistics.setUpdateTime(new Date());
        save(logistics);
        return logistics;
    }

    @Override
    public Logistics getLogisticsByOrderId(Long orderId) {
        return baseMapper.selectOne(new QueryWrapper<Logistics>().eq("order_id", orderId));
    }

    @Override
    public boolean updateLogisticsStatus(Long logisticsId, String status) {
        Logistics logistics = getById(logisticsId);
        if (logistics == null) {
            return false;
        }
        logistics.setStatus(status);
        logistics.setUpdateTime(new Date());
        return updateById(logistics);
    }

    @Override
    public boolean updateLogisticsInfo(Long logisticsId, String logisticsCompany, String trackingNumber) {
        Logistics logistics = getById(logisticsId);
        if (logistics == null) {
            return false;
        }
        logistics.setLogisticsCompany(logisticsCompany);
        logistics.setTrackingNumber(trackingNumber);
        logistics.setUpdateTime(new Date());
        return updateById(logistics);
    }
}
