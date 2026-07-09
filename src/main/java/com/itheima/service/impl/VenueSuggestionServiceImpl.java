package com.itheima.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.itheima.entity.VenueSuggestion;
import com.itheima.mapper.VenueSuggestionMapper;
import com.itheima.service.VenueSuggestionService;
import org.springframework.stereotype.Service;

@Service
public class VenueSuggestionServiceImpl extends ServiceImpl<VenueSuggestionMapper, VenueSuggestion> implements VenueSuggestionService { }
