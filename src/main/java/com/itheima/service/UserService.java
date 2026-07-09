package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.entity.User;

public interface UserService extends IService<User> {
    /**
     * 用户登录
     * @return 登录成功返回用户信息，失败返回 null
     */
    User login(String username, String password);

    /**
     * 用户注册
     */
    User register(User user);

    /**
     * 微信登录：根据 openid 查找用户
     * @return 已绑定的用户，未绑定返回 null
     */
    User wxLogin(String openid);

    /**
     * 绑定微信：用账号密码验证后，绑定 openid
     * @return 绑定成功返回用户，失败返回 null
     */
    User bindWx(String username, String password, String openid);

    /**
     * 微信注册：直接用微信注册新账号
     */
    User wxRegister(String openid, String nickname);
}
