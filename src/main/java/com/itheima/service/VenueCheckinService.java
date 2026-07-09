package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.entity.VenueCheckin;

public interface VenueCheckinService extends IService<VenueCheckin> {
    /** 场地打卡 */
    VenueCheckin checkin(Long userId, Long venueId);
}
