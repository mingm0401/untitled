package com.itheima.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.itheima.common.Result;
import com.itheima.entity.*;
import com.itheima.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/suggestion")
public class SuggestionController {

    @Autowired private SuggestionService suggestionService;
    @Autowired private UserService userService;

    /** 社团成员提建议 */
    @PostMapping
    public Result<Suggestion> add(@RequestBody Suggestion suggestion) {
        suggestionService.save(suggestion);
        return Result.ok("建议已提交", suggestion);
    }

    /** 建议列表 */
    @GetMapping("/list")
    public Result<List<Suggestion>> list(@RequestParam(required = false) Long clubId) {
        LambdaQueryWrapper<Suggestion> wrapper = new LambdaQueryWrapper<>();
        if (clubId != null) wrapper.eq(Suggestion::getClubId, clubId);
        wrapper.orderByDesc(Suggestion::getCreateTime);
        List<Suggestion> list = suggestionService.list(wrapper);
        for (Suggestion s : list) {
            User u = userService.getById(s.getUserId());
            if (u != null) s.setUserName(u.getName());
        }
        return Result.ok(list);
    }

    /** 社团负责人回复 */
    @PutMapping("/{id}/reply")
    public Result<?> reply(@PathVariable Long id, @RequestBody Map<String, String> body) {
        suggestionService.reply(id, body.get("reply"));
        return Result.ok("回复成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        suggestionService.removeById(id);
        return Result.ok("删除成功");
    }
}
