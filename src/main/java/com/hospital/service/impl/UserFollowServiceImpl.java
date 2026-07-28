package com.hospital.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hospital.entity.UserFollow;
import com.hospital.mapper.UserFollowMapper;
import com.hospital.service.UserFollowService;
import org.springframework.stereotype.Service;

@Service
public class UserFollowServiceImpl extends ServiceImpl<UserFollowMapper, UserFollow> implements UserFollowService {
}