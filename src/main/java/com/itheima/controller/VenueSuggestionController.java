package com.itheima.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.common.Result;
import com.itheima.entity.*;
import com.itheima.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/venue-suggestion")
public class VenueSuggestionController {

    @Autowired private VenueSuggestionService venueSuggestionService;
    @Autowired private UserService userService;
    @Autowired private VenueService venueService;

    @PostMapping
    public Result<VenueSuggestion> add(@RequestBody VenueSuggestion vs) {
        venueSuggestionService.save(vs);
        return Result.ok("建议已提交", vs);
    }

    @GetMapping("/list")
    public Result<List<VenueSuggestion>> list(@RequestParam(required = false) Long venueId) {
        LambdaQueryWrapper<VenueSuggestion> wrapper = new LambdaQueryWrapper<>();
        if (venueId != null) wrapper.eq(VenueSuggestion::getVenueId, venueId);
        wrapper.orderByDesc(VenueSuggestion::getCreateTime);
        List<VenueSuggestion> list = venueSuggestionService.list(wrapper);
        for (VenueSuggestion vs : list) {
            User u = userService.getById(vs.getUserId());
            Venue v = venueService.getById(vs.getVenueId());
            if (u != null) vs.setUserName(u.getName());
            if (v != null) vs.setVenueName(v.getName());
        }
        return Result.ok(list);
    }
}
