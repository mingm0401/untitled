package com.itheima.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.entity.User;
import com.itheima.mapper.UserMapper;
import com.itheima.service.UserService;
import com.itheima.util.Md5Util;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Override
    public User login(String username, String password) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, username)
               .eq(User::getPassword, Md5Util.encrypt(password))   // MD5 加密比对
               .eq(User::getStatus, 1);
        return getOne(wrapper);
    }

    @Override
    public User register(User user) {
        user.setStatus(1);
        user.setRole("user");
        user.setPassword(Md5Util.encrypt(user.getPassword()));     // MD5 加密存储
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        save(user);
        return user;
    }

    @Override
    public User wxLogin(String openid) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getWxOpenid, openid)
               .eq(User::getStatus, 1);
        return getOne(wrapper);
    }

    @Override
    public User bindWx(String username, String password, String openid) {
        // 先验证账号密码
        User user = login(username, password);
        if (user == null) return null;
        // 检查该 openid 是否已被其他账号绑定
        LambdaQueryWrapper<User> checkWrapper = new LambdaQueryWrapper<>();
        checkWrapper.eq(User::getWxOpenid, openid);
        if (count(checkWrapper) > 0) return null;
        // 绑定
        user.setWxOpenid(openid);
        user.setUpdateTime(LocalDateTime.now());
        updateById(user);
        return user;
    }

    @Override
    public User wxRegister(String openid, String nickname) {
        // 检查 openid 是否已被绑定
        LambdaQueryWrapper<User> check = new LambdaQueryWrapper<>();
        check.eq(User::getWxOpenid, openid);
        if (count(check) > 0) throw new RuntimeException("该微信已绑定账号，请直接登录");

        User user = new User();
        user.setUsername("wx_" + UUID.randomUUID().toString().replace("-", "").substring(0, 10));
        user.setNickname(nickname != null && !nickname.isEmpty() ? nickname : "微信用户");
        user.setPassword(Md5Util.encrypt("wx123456")); // 默认密码，后续可修改
        user.setWxOpenid(openid);
        user.setRole("user");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        save(user);
        return user;
    }
}
