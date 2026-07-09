package com.itheima.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.entity.*;
import com.itheima.mapper.LeaderApplicationMapper;
import com.itheima.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class LeaderApplicationServiceImpl extends ServiceImpl<LeaderApplicationMapper, LeaderApplication> implements LeaderApplicationService {

    @Autowired private UserService userService;
    @Autowired private ClubService clubService;

    @Override
    public void apply(Long userId, Long clubId) {
        // 1. 检查用户是否已经是社团负责人
        User user = userService.getById(userId);
        if (user == null) throw new RuntimeException("用户不存在");
        if ("club_leader".equals(user.getRole())) {
            throw new RuntimeException("您已是社团负责人，不能重复申请");
        }

        // 2. 检查社团是否存在
        Club club = clubService.getById(clubId);
        if (club == null) throw new RuntimeException("社团不存在");

        // 3. 检查社团是否已有负责人
        if (club.getLeaderId() != null) {
            throw new RuntimeException("该社团已有负责人");
        }

        // 4. 检查是否已申请过（待审核状态）
        LambdaQueryWrapper<LeaderApplication> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(LeaderApplication::getUserId, userId)
               .eq(LeaderApplication::getClubId, clubId)
               .eq(LeaderApplication::getStatus, 0);
        if (count(wrapper) > 0) throw new RuntimeException("您已申请过该社团，请等待审核");

        // 5. 创建申请
        LeaderApplication app = new LeaderApplication();
        app.setUserId(userId);
        app.setClubId(clubId);
        app.setStatus(0);
        app.setCreateTime(LocalDateTime.now());
        save(app);
    }

    @Override
    @Transactional
    public void audit(Long id, Integer status) {
        LeaderApplication app = getById(id);
        if (app == null) throw new RuntimeException("申请记录不存在");

        if (status == 1) {
            // 通过：把用户设为社团负责人
            User user = userService.getById(app.getUserId());
            Club club = clubService.getById(app.getClubId());

            if (user == null || club == null) throw new RuntimeException("用户或社团不存在");
            if ("club_leader".equals(user.getRole())) throw new RuntimeException("该用户已是其他社团的负责人");
            if (club.getLeaderId() != null) throw new RuntimeException("该社团已有负责人，请先移除");

            user.setRole("club_leader");
            userService.updateById(user);

            club.setLeaderId(app.getUserId());
            clubService.updateById(club);
        }

        // 更新申请状态
        LeaderApplication update = new LeaderApplication();
        update.setId(id);
        update.setStatus(status);
        updateById(update);
    }
}
