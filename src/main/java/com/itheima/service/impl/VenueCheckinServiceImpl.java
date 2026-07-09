package com.itheima.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.entity.VenueCheckin;
import com.itheima.mapper.VenueCheckinMapper;
import com.itheima.service.VenueCheckinService;
import org.springframework.stereotype.Service;

@Service
public class VenueCheckinServiceImpl extends ServiceImpl<VenueCheckinMapper, VenueCheckin> implements VenueCheckinService {

    @Override
    public VenueCheckin checkin(Long userId, Long venueId) {
        VenueCheckin vc = new VenueCheckin();
        vc.setUserId(userId);
        vc.setVenueId(venueId);
        save(vc);
        return vc;
    }
}
