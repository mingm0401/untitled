package com.itheima.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.common.Result;
import com.itheima.entity.*;
import com.itheima.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    @Autowired private UserService userService;
    @Autowired private ClubService clubService;
    @Autowired private VenueService venueService;
    @Autowired private ActivityService activityService;
    @Autowired private ClubMemberService clubMemberService;
    @Autowired private VenueCheckinService venueCheckinService;

    /** 仪表盘首页数据 */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userCount", userService.count());
        data.put("clubCount", clubService.count());
        data.put("venueCount", venueService.count());
        data.put("activityCount", activityService.count());
        data.put("pendingMemberCount", clubMemberService.lambdaQuery()
                .eq(ClubMember::getStatus, 0).count());
        data.put("pendingActivityCount", activityService.lambdaQuery()
                .eq(Activity::getStatus, 0).count());
        data.put("todayCheckinCount", venueCheckinService.count());
        return Result.ok(data);
    }

    /** 用户角色分布（饼图） */
    @GetMapping("/user-role")
    public Result<List<Map<String, Object>>> userRole() {
        List<Map<String, Object>> list = new ArrayList<>();
        List<User> users = userService.list();
        Map<String, Long> map = new LinkedHashMap<>();
        for (User u : users) {
            map.merge(u.getRole(), 1L, Long::sum);
        }
        Map<String, String> roleName = Map.of(
            "user", "普通用户", "club_leader", "社团负责人",
            "venue_admin", "场地管理员", "club_admin", "社团管理员",
            "super_admin", "超级管理员"
        );
        for (Map.Entry<String, Long> e : map.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", roleName.getOrDefault(e.getKey(), e.getKey()));
            item.put("value", e.getValue());
            list.add(item);
        }
        return Result.ok(list);
    }

    /** 各社团成员数量（柱状图） */
    @GetMapping("/club-member-count")
    public Result<List<Map<String, Object>>> clubMemberCount() {
        List<Map<String, Object>> list = new ArrayList<>();
        List<Club> clubs = clubService.list();
        for (Club c : clubs) {
            long count = clubMemberService.lambdaQuery()
                    .eq(ClubMember::getClubId, c.getId())
                    .eq(ClubMember::getStatus, 1).count();
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("name", c.getName());
            item.put("value", count);
            list.add(item);
        }
        return Result.ok(list);
    }

    /** 活动状态分布（饼图） */
    @GetMapping("/activity-status")
    public Result<List<Map<String, Object>>> activityStatus() {
        List<Map<String, Object>> list = new ArrayList<>();
        List<Activity> activities = activityService.list();
        Map<Integer, Long> map = new LinkedHashMap<>();
        for (Activity a : activities) {
            map.merge(a.getStatus(), 1L, Long::sum);
        }
        String[] names = {"待审核", "已通过", "已拒绝"};
        for (Map.Entry<Integer, Long> e : map.entrySet()) {
            Map<String, Object> item = new LinkedHashMap<>();
            String name = e.getKey() < names.length ? names[e.getKey()] : "未知";
            item.put("name", name);
            item.put("value", e.getValue());
            list.add(item);
        }
        return Result.ok(list);
    }
}
