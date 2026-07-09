package com.itheima.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.common.Result;
import com.itheima.entity.*;
import com.itheima.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/activity")
public class ActivityController {

    @Autowired private ActivityService activityService;
    @Autowired private ClubService clubService;
    @Autowired private VenueService venueService;
    @Autowired private UserService userService;

    /** 活动列表 */
    @GetMapping("/list")
    public Result<List<Activity>> list(@RequestParam(required = false) Long clubId) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        if (clubId != null) wrapper.eq(Activity::getClubId, clubId);
        wrapper.orderByDesc(Activity::getCreateTime);
        List<Activity> list = activityService.list(wrapper);
        fillInfo(list);
        return Result.ok(list);
    }

    /** 活动申请（社团负责人） */
    @PostMapping
    public Result<Activity> add(@RequestBody Activity activity) {
        activity.setStatus(0); // 待审核
        activityService.save(activity);
        return Result.ok("申请已提交", activity);
    }

    /** 审核活动 */
    @PutMapping("/{id}/audit")
    public Result<?> audit(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        activityService.audit(id, body.get("status"));
        return Result.ok(body.get("status") == 1 ? "已通过" : "已拒绝");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Activity activity) {
        activity.setId(id);
        activityService.updateById(activity);
        return Result.ok("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        activityService.removeById(id);
        return Result.ok("删除成功");
    }

    @GetMapping("/{id}")
    public Result<Activity> getById(@PathVariable Long id) {
        Activity a = activityService.getById(id);
        if (a != null) {
            if (a.getClubId() != null) {
                Club c = clubService.getById(a.getClubId());
                if (c != null) a.setClubName(c.getName());
            }
            if (a.getVenueId() != null) {
                Venue v = venueService.getById(a.getVenueId());
                if (v != null) a.setVenueName(v.getName());
            }
            if (a.getCreateBy() != null) {
                User u = userService.getById(a.getCreateBy());
                if (u != null) a.setCreatorName(u.getName());
            }
        }
        return Result.ok(a);
    }

    private void fillInfo(List<Activity> list) {
        for (Activity a : list) {
            if (a.getClubId() != null) {
                Club c = clubService.getById(a.getClubId());
                if (c != null) a.setClubName(c.getName());
            }
            if (a.getVenueId() != null) {
                Venue v = venueService.getById(a.getVenueId());
                if (v != null) a.setVenueName(v.getName());
            }
        }
    }
}
