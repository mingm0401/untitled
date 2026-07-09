package com.itheima.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.common.Result;
import com.itheima.entity.*;
import com.itheima.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/club")
public class ClubController {

    @Autowired private ClubService clubService;
    @Autowired private UserService userService;
    @Autowired private ClubMemberService clubMemberService;
    @Autowired private ActivityService activityService;
    @Autowired private SuggestionService suggestionService;

    /** 社团列表 */
    @GetMapping("/list")
    public Result<List<Club>> list() {
        List<Club> list = clubService.list();
        // 填充负责人姓名
        for (Club c : list) {
            if (c.getLeaderId() != null) {
                User leader = userService.getById(c.getLeaderId());
                if (leader != null) c.setLeaderName(leader.getName());
            }
        }
        return Result.ok(list);
    }

    @GetMapping("/{id}")
    public Result<Club> getById(@PathVariable Long id) {
        Club club = clubService.getById(id);
        if (club != null && club.getLeaderId() != null) {
            User leader = userService.getById(club.getLeaderId());
            if (leader != null) club.setLeaderName(leader.getName());
        }
        return Result.ok(club);
    }

    @PostMapping
    public Result<Club> add(@RequestBody Club club) {
        clubService.save(club);
        return Result.ok("创建成功", club);
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Club club) {
        club.setId(id);
        clubService.updateById(club);
        return Result.ok("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        // 0. 如果有负责人，降级为普通用户
        Club club = clubService.getById(id);
        if (club != null && club.getLeaderId() != null) {
            User leader = userService.getById(club.getLeaderId());
            if (leader != null && "club_leader".equals(leader.getRole())) {
                // 检查该用户是否还负责其他社团
                LambdaQueryWrapper<Club> otherClub = new LambdaQueryWrapper<>();
                otherClub.eq(Club::getLeaderId, leader.getId()).ne(Club::getId, id);
                if (clubService.count(otherClub) == 0) {
                    leader.setRole("user");
                    userService.updateById(leader);
                }
            }
        }

        // 1. 删除社团成员记录
        LambdaQueryWrapper<ClubMember> cmWrapper = new LambdaQueryWrapper<>();
        cmWrapper.eq(ClubMember::getClubId, id);
        clubMemberService.remove(cmWrapper);

        // 2. 删除社团活动
        LambdaQueryWrapper<Activity> actWrapper = new LambdaQueryWrapper<>();
        actWrapper.eq(Activity::getClubId, id);
        activityService.remove(actWrapper);

        // 3. 删除社团建议
        LambdaQueryWrapper<Suggestion> sgWrapper = new LambdaQueryWrapper<>();
        sgWrapper.eq(Suggestion::getClubId, id);
        suggestionService.remove(sgWrapper);

        // 4. 删除社团
        clubService.removeById(id);

        return Result.ok("删除成功，关联数据已清理");
    }

    /** 设置社团负责人 */
    @PutMapping("/{id}/set-leader")
    public Result<?> setLeader(@PathVariable Long id, @RequestBody Map<String, Long> body) {
        Long userId = body.get("userId");
        Club club = clubService.getById(id);
        if (club == null) return Result.fail("社团不存在");
        if (club.getLeaderId() != null && club.getLeaderId() > 0) return Result.fail("该社团已有负责人，请先移除");

        User user = userService.getById(userId);
        if (user == null) return Result.fail("用户不存在");
        if ("club_leader".equals(user.getRole())) return Result.fail("该用户已是其他社团的负责人");

        user.setRole("club_leader");
        userService.updateById(user);

        club.setLeaderId(userId);
        clubService.updateById(club);

        return Result.ok("设置成功");
    }

    /** 移除社团负责人 */
    @PutMapping("/{id}/remove-leader")
    public Result<?> removeLeader(@PathVariable Long id) {
        Club club = clubService.getById(id);
        if (club == null) return Result.fail("社团不存在");
        if (club.getLeaderId() == null || club.getLeaderId() == 0) return Result.fail("该社团没有负责人");

        User leader = userService.getById(club.getLeaderId());
        if (leader != null && "club_leader".equals(leader.getRole())) {
            // 检查是否还负责其他社团
            LambdaQueryWrapper<Club> otherClub = new LambdaQueryWrapper<>();
            otherClub.eq(Club::getLeaderId, leader.getId()).ne(Club::getId, id);
            if (clubService.count(otherClub) == 0) {
                leader.setRole("user");
                userService.updateById(leader);
            }
        }

        club.setLeaderId(null);
        clubService.updateById(club);

        return Result.ok("已移除负责人");
    }
}
