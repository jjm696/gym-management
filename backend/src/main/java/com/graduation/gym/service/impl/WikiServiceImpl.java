package com.graduation.gym.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.gym.entity.Wiki;
import com.graduation.gym.mapper.WikiMapper;
import com.graduation.gym.service.WikiService;
import org.springframework.stereotype.Service;

@Service
public class WikiServiceImpl extends ServiceImpl<WikiMapper, Wiki> implements WikiService {
}
