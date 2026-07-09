package com.itheima.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.common.Result;
import com.itheima.entity.*;
import com.itheima.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/checkin")
public class VenueCheckinController {

    @Autowired private VenueCheckinService venueCheckinService;
    @Autowired private UserService userService;
    @Autowired private VenueService venueService;

    @PostMapping
    public Result<VenueCheckin> checkin(@RequestBody Map<String, Long> body) {
        VenueCheckin vc = venueCheckinService.checkin(body.get("userId"), body.get("venueId"));
        return Result.ok("打卡成功", vc);
    }

    @GetMapping("/list")
    public Result<List<VenueCheckin>> list(@RequestParam(required = false) Long userId,
                                           @RequestParam(required = false) Long venueId) {
        LambdaQueryWrapper<VenueCheckin> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) wrapper.eq(VenueCheckin::getUserId, userId);
        if (venueId != null) wrapper.eq(VenueCheckin::getVenueId, venueId);
        wrapper.orderByDesc(VenueCheckin::getCreateTime);
        List<VenueCheckin> list = venueCheckinService.list(wrapper);
        for (VenueCheckin vc : list) {
            User u = userService.getById(vc.getUserId());
            Venue v = venueService.getById(vc.getVenueId());
            if (u != null) vc.setUserName(u.getName());
            if (v != null) vc.setVenueName(v.getName());
        }
        return Result.ok(list);
    }
}
