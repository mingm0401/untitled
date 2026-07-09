package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.entity.ClubMember;

public interface ClubMemberService extends IService<ClubMember> {
    /** 申请加入社团 */
    ClubMember apply(Long userId, Long clubId);
    /** 审核申请: status = 1通过 2拒绝 */
    void audit(Long id, Integer status);
    /** 删除成员（社团负责人移除成员） */
    void remove(Long id);
}
