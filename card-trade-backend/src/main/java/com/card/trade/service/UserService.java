package com.card.trade.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.card.trade.entity.User;

public interface UserService extends IService<User> {
    User getUserByUsername(String username);
    User getUserByPhone(String phone);
    User getUserByEmail(String email);
    boolean register(User user);
    User login(String username, String password);
}
