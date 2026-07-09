package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.entity.Activity;

public interface ActivityService extends IService<Activity> {
    /** 审核活动 */
    void audit(Long id, Integer status);
}
