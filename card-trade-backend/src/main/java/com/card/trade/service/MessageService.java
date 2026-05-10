package com.card.trade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.card.trade.entity.Message;
import com.baomidou.mybatisplus.core.metadata.IPage;

public interface MessageService extends IService<Message> {
    IPage<Message> getMessagesByReceiverId(Long receiverId, int page, int size);
    Message createMessage(Message message);
    boolean markMessageAsRead(Long messageId);
    int getUnreadMessageCount(Long receiverId);
}
