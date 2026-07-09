package com.itheima.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.itheima.entity.Suggestion;

public interface SuggestionService extends IService<Suggestion> {
    /** 社团负责人回复建议 */
    void reply(Long id, String reply);
}
