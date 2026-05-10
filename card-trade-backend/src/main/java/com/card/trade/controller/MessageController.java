package com.card.trade.controller;

import com.card.trade.entity.Message;
import com.card.trade.service.MessageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @PostMapping
    public Map<String, Object> createMessage(@RequestBody Message message) {
        Message createdMessage = messageService.createMessage(message);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", createdMessage);
        result.put("message", "消息创建成功");
        return result;
    }

    @GetMapping("/receiver/{receiverId}")
    public Map<String, Object> getMessagesByReceiverId(@PathVariable Long receiverId, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int size) {
        com.baomidou.mybatisplus.core.metadata.IPage<Message> messages = messageService.getMessagesByReceiverId(receiverId, page, size);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("data", messages);
        return result;
    }

    @PutMapping("/{id}/read")
    public Map<String, Object> markMessageAsRead(@PathVariable Long id) {
        boolean success = messageService.markMessageAsRead(id);
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("message", success ? "消息已标记为已读" : "消息标记失败");
        return result;
    }

    @GetMapping("/unread/{receiverId}")
    public Map<String, Object> getUnreadMessageCount(@PathVariable Long receiverId) {
        int count = messageService.getUnreadMessageCount(receiverId);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("count", count);
        return result;
    }
}
