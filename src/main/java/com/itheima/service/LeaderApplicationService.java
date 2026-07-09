package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.entity.LeaderApplication;

public interface LeaderApplicationService extends IService<LeaderApplication> {
    /** 用户申请成为社团负责人 */
    void apply(Long userId, Long clubId);
    /** 审核申请: status = 1通过 2拒绝 */
    void audit(Long id, Integer status);
}
