package com.itheima.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.entity.ClubMember;
import com.itheima.mapper.ClubMemberMapper;
import com.itheima.service.ClubMemberService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ClubMemberServiceImpl extends ServiceImpl<ClubMemberMapper, ClubMember> implements ClubMemberService {

    @Override
    public ClubMember apply(Long userId, Long clubId) {
        // 检查是否已经是任何社团的正式成员
        LambdaQueryWrapper<ClubMember> approved = new LambdaQueryWrapper<>();
        approved.eq(ClubMember::getUserId, userId)
                .eq(ClubMember::getStatus, 1);
        if (count(approved) > 0) {
            throw new RuntimeException("您已加入社团，请先退出当前社团再申请");
        }

        // 检查是否已申请过同一社团（待审核/已拒绝可重新申请）
        LambdaQueryWrapper<ClubMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClubMember::getUserId, userId)
               .eq(ClubMember::getClubId, clubId);
        ClubMember exist = getOne(wrapper);
        if (exist != null) {
            // 如果之前被拒绝，重置为待审核
            if (exist.getStatus() == 2) {
                exist.setStatus(0);
                updateById(exist);
            }
            return exist;
        }

        ClubMember cm = new ClubMember();
        cm.setUserId(userId);
        cm.setClubId(clubId);
        cm.setStatus(0); // 待审核
        save(cm);
        return cm;
    }

    @Override
    public void audit(Long id, Integer status) {
        ClubMember record = getById(id);
        if (record == null) throw new RuntimeException("申请记录不存在");

        // 通过时检查用户是否已加入其他社团
        if (status == 1) {
            LambdaQueryWrapper<ClubMember> approved = new LambdaQueryWrapper<>();
            approved.eq(ClubMember::getUserId, record.getUserId())
                    .eq(ClubMember::getStatus, 1)
                    .ne(ClubMember::getId, id);
            if (count(approved) > 0) {
                throw new RuntimeException("该用户已加入其他社团，请先处理");
            }
        }

        ClubMember cm = new ClubMember();
        cm.setId(id);
        cm.setStatus(status);
        updateById(cm);
    }

    @Override
    public void remove(Long id) {
        ClubMember record = getById(id);
        if (record == null) throw new RuntimeException("成员记录不存在");
        removeById(id);
    }
}
