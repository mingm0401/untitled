package com.itheima.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.entity.Suggestion;
import com.itheima.mapper.SuggestionMapper;
import com.itheima.service.SuggestionService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SuggestionServiceImpl extends ServiceImpl<SuggestionMapper, Suggestion> implements SuggestionService {

    @Override
    public void reply(Long id, String reply) {
        Suggestion s = new Suggestion();
        s.setId(id);
        s.setReply(reply);
        s.setReplyTime(LocalDateTime.now());
        updateById(s);
    }
}
