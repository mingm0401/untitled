package com.itheima.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.common.Result;
import com.itheima.entity.*;
import com.itheima.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/leader-application")
public class LeaderApplicationController {

    @Autowired private LeaderApplicationService leaderApplicationService;
    @Autowired private UserService userService;
    @Autowired private ClubService clubService;

    /** 用户申请 */
    @PostMapping("/apply")
    public Result<?> apply(@RequestBody Map<String, Long> body) {
        leaderApplicationService.apply(body.get("userId"), body.get("clubId"));
        return Result.ok("申请已提交");
    }

    /** 申请列表（管理员查看） */
    @GetMapping("/list")
    public Result<List<LeaderApplication>> list() {
        List<LeaderApplication> list = leaderApplicationService.list(
            new LambdaQueryWrapper<LeaderApplication>().orderByDesc(LeaderApplication::getCreateTime)
        );
        for (LeaderApplication app : list) {
            User u = userService.getById(app.getUserId());
            Club c = clubService.getById(app.getClubId());
            if (u != null) app.setUserName(u.getName() != null ? u.getName() : u.getUsername());
            if (c != null) app.setClubName(c.getName());
        }
        return Result.ok(list);
    }

    /** 审核申请 */
    @PutMapping("/{id}/audit")
    public Result<?> audit(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        leaderApplicationService.audit(id, body.get("status"));
        return Result.ok(body.get("status") == 1 ? "已通过" : "已拒绝");
    }

    /** 获取没有负责人的社团列表 */
    @GetMapping("/no-leader-clubs")
    public Result<List<Club>> noLeaderClubs() {
        List<Club> list = clubService.list(
            new LambdaQueryWrapper<Club>().isNull(Club::getLeaderId).or().eq(Club::getLeaderId, 0)
        );
        return Result.ok(list);
    }
}
