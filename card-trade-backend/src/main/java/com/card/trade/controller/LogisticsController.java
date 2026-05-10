package com.card.trade.controller;

import com.card.trade.entity.Logistics;
import com.card.trade.service.LogisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/logistics")
public class LogisticsController {

    @Autowired
    private LogisticsService logisticsService;

    @PostMapping
    public Map<String, Object> createLogistics(@RequestBody Logistics logistics) {
        Logistics createdLogistics = logisticsService.createLogistics(logistics);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", createdLogistics);
        result.put("message", "物流记录创建成功");
        return result;
    }

    @GetMapping("/order/{orderId}")
    public Logistics getLogisticsByOrderId(@PathVariable Long orderId) {
        return logisticsService.getLogisticsByOrderId(orderId);
    }

    @PutMapping("/{id}/status")
    public Map<String, Object> updateLogisticsStatus(@PathVariable Long id, @RequestParam String status) {
        boolean success = logisticsService.updateLogisticsStatus(id, status);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "物流状态更新成功" : "物流状态更新失败");
        return result;
    }

    @PutMapping("/{id}/info")
    public Map<String, Object> updateLogisticsInfo(@PathVariable Long id, @RequestParam String logisticsCompany, @RequestParam String trackingNumber) {
        boolean success = logisticsService.updateLogisticsInfo(id, logisticsCompany, trackingNumber);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "物流信息更新成功" : "物流信息更新失败");
        return result;
    }
}
