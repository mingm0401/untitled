package com.itheima.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.common.Result;
import com.itheima.entity.*;
import com.itheima.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/club-member")
public class ClubMemberController {

    @Autowired private ClubMemberService clubMemberService;
    @Autowired private UserService userService;
    @Autowired private ClubService clubService;

    /** 申请加入社团 */
    @PostMapping("/apply")
    public Result<ClubMember> apply(@RequestBody Map<String, Long> body) {
        ClubMember cm = clubMemberService.apply(body.get("userId"), body.get("clubId"));
        return Result.ok("申请已提交，等待审核", cm);
    }

    /** 所有申请列表（社团负责人/管理员查看） */
    @GetMapping("/list")
    public Result<List<ClubMember>> list(@RequestParam(required = false) Long clubId) {
        LambdaQueryWrapper<ClubMember> wrapper = new LambdaQueryWrapper<>();
        if (clubId != null) wrapper.eq(ClubMember::getClubId, clubId);
        wrapper.orderByDesc(ClubMember::getCreateTime);
        List<ClubMember> list = clubMemberService.list(wrapper);
        for (ClubMember cm : list) {
            User u = userService.getById(cm.getUserId());
            Club c = clubService.getById(cm.getClubId());
            if (u != null) cm.setUserName(u.getName());
            if (c != null) cm.setClubName(c.getName());
        }
        return Result.ok(list);
    }

    /** 审核申请 */
    @PutMapping("/{id}/audit")
    public Result<?> audit(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        clubMemberService.audit(id, body.get("status"));
        return Result.ok(body.get("status") == 1 ? "已通过" : "已拒绝");
    }

    /** 删除成员 */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        clubMemberService.remove(id);
        return Result.ok("已移除成员");
    }
}
