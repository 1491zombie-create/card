package com.card.trade.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.card.trade.entity.Message;
import com.card.trade.mapper.MessageMapper;
import com.card.trade.service.MessageService;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class MessageServiceImpl extends ServiceImpl<MessageMapper, Message> implements MessageService {

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<Message> getMessagesByReceiverId(Long receiverId, int page, int size) {
        Page<Message> messagePage = new Page<>(page, size);
        return baseMapper.selectPage(messagePage, new QueryWrapper<Message>().eq("receiver_id", receiverId).orderByDesc("create_time"));
    }

    @Override
    public Message createMessage(Message message) {
        message.setStatus(0);
        message.setCreateTime(new Date());
        save(message);
        return message;
    }

    @Override
    public boolean markMessageAsRead(Long messageId) {
        Message message = getById(messageId);
        if (message == null) {
            return false;
        }
        message.setStatus(1);
        return updateById(message);
    }

    @Override
    public int getUnreadMessageCount(Long receiverId) {
        Long count = baseMapper.selectCount(new QueryWrapper<Message>().eq("receiver_id", receiverId).eq("status", 0));
        return count.intValue();
    }
}
