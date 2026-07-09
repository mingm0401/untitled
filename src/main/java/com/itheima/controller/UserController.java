package com.itheima.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.common.Result;
import com.itheima.entity.*;
import com.itheima.service.*;
import com.itheima.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired private UserService userService;
    @Autowired private ClubMemberService clubMemberService;
    @Autowired private ClubService clubService;

    // ========== 登录 / 注册 ==========

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody User user) {
        User loginUser = userService.login(user.getUsername(), user.getPassword());
        if (loginUser == null) return Result.fail("用户名或密码错误");

        // 校验角色：用户选择的身份必须与实际角色匹配
        String selectedRole = user.getRole(); // 前端传来的角色选择
        String actualRole = loginUser.getRole();
        if (selectedRole != null && !selectedRole.isEmpty()) {
            if ("user".equals(selectedRole) && !"user".equals(actualRole)) {
                return Result.fail("该账号不是普通用户，请选择社团负责人身份登录");
            }
            if ("club_leader".equals(selectedRole) && !"club_leader".equals(actualRole)) {
                return Result.fail("该账号不是社团负责人，请选择普通用户身份登录");
            }
        }

        String token = JwtUtil.createToken(loginUser.getId(), loginUser.getUsername(), loginUser.getRole());
        loginUser.setPassword(null);
        Map<String, Object> data = new HashMap<>();
        data.put("user", loginUser);
        data.put("token", token);
        return Result.ok("登录成功", data);
    }

    @PostMapping("/register")
    public Result<Map<String, Object>> register(@RequestBody User user) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, user.getUsername());
        if (userService.count(wrapper) > 0) return Result.fail("用户名已存在");
        User newUser = userService.register(user);
        String token = JwtUtil.createToken(newUser.getId(), newUser.getUsername(), newUser.getRole());
        newUser.setPassword(null);
        Map<String, Object> data = new HashMap<>();
        data.put("user", newUser);
        data.put("token", token);
        return Result.ok("注册成功", data);
    }

    @PostMapping("/wx-login")
    public Result<Map<String, Object>> wxLogin(@RequestBody Map<String, String> body) {
        User user = userService.wxLogin(body.get("openid"));
        if (user == null) return Result.fail(1001, "该微信未绑定账号");
        String token = JwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());
        user.setPassword(null);
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("token", token);
        return Result.ok("登录成功", data);
    }

    @PostMapping("/wx-bind")
    public Result<Map<String, Object>> wxBind(@RequestBody Map<String, String> body) {
        User user = userService.bindWx(body.get("username"), body.get("password"), body.get("openid"));
        if (user == null) return Result.fail("账号密码错误或该微信已绑定");
        String token = JwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());
        user.setPassword(null);
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("token", token);
        return Result.ok("绑定成功", data);
    }

    @PostMapping("/wx-register")
    public Result<Map<String, Object>> wxRegister(@RequestBody Map<String, String> body) {
        User user = userService.wxRegister(body.get("openid"), body.get("nickname"));
        String token = JwtUtil.createToken(user.getId(), user.getUsername(), user.getRole());
        user.setPassword(null);
        Map<String, Object> data = new HashMap<>();
        data.put("user", user);
        data.put("token", token);
        return Result.ok("注册成功", data);
    }

    // ========== 个人信息 ==========

    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user != null) user.setPassword(null);
        // 查询所属社团
        LambdaQueryWrapper<ClubMember> cmWrapper = new LambdaQueryWrapper<>();
        cmWrapper.eq(ClubMember::getUserId, id).eq(ClubMember::getStatus, 1);
        ClubMember cm = clubMemberService.getOne(cmWrapper);
        if (cm != null) {
            Club club = clubService.getById(cm.getClubId());
            if (club != null) user.setName(user.getName() + "|club:" + club.getName());
        }
        return Result.ok(user);
    }

    @PostMapping
    public Result<User> add(@RequestBody User user) {
        user.setStatus(1);
        if (user.getRole() == null || user.getRole().isEmpty()) user.setRole("user");
        User newUser = userService.register(user); // 复用 register 的加密+保存逻辑
        newUser.setPassword(null);
        return Result.ok("创建成功", newUser);
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        // 如果传了密码，需要加密
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(com.itheima.util.Md5Util.encrypt(user.getPassword()));
        } else {
            user.setPassword(null); // 不更新密码
        }
        userService.updateById(user);
        return Result.ok("更新成功");
    }

    @PutMapping("/{id}/password")
    public Result<?> updatePassword(@PathVariable Long id, @RequestBody Map<String, String> body) {
        User user = userService.getById(id);
        if (!user.getPassword().equals(body.get("oldPassword")))
            return Result.fail("原密码错误");
        user.setPassword(body.get("newPassword"));
        userService.updateById(user);
        return Result.ok("密码修改成功");
    }

    // ========== 管理员：用户管理 ==========

    @GetMapping("/list")
    public Result<List<User>> list() {
        List<User> list = userService.list();
        list.forEach(u -> u.setPassword(null));
        return Result.ok(list);
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        userService.removeById(id);
        return Result.ok("删除成功");
    }

    // ========== 社团成员 ==========

    /** 查看我所属的社团（成员或负责人） */
    @GetMapping("/{id}/club")
    public Result<?> myClub(@PathVariable Long id) {
        // 1. 先查 club_member 表（普通成员）
        LambdaQueryWrapper<ClubMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ClubMember::getUserId, id).eq(ClubMember::getStatus, 1);
        ClubMember cm = clubMemberService.getOne(wrapper);
        if (cm != null) {
            Club club = clubService.getById(cm.getClubId());
            if (club != null) return Result.ok(club);
        }
        // 2. 再查 club 表的 leaderId（社团负责人）
        LambdaQueryWrapper<Club> clubWrapper = new LambdaQueryWrapper<>();
        clubWrapper.eq(Club::getLeaderId, id).eq(Club::getStatus, 1);
        Club club = clubService.getOne(clubWrapper);
        if (club != null) return Result.ok(club);
        // 3. 都没找到
        return Result.fail("暂未加入任何社团");
    }
}
