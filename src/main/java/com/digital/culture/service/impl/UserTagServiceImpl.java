package com.digital.culture.service.impl;

import com.digital.culture.entity.UserTag;
import com.digital.culture.mapper.UserTagMapper;
import com.digital.culture.service.UserTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserTagServiceImpl implements UserTagService {

    @Autowired
    private UserTagMapper userTagMapper;

    @Override
    public void addTag(Long userId, String tagName) {
        UserTag existing = userTagMapper.selectByUserIdAndTag(userId, tagName);
        if (existing == null) {
            UserTag userTag = new UserTag();
            userTag.setUserId(userId);
            userTag.setTag(tagName);
            userTag.setWeight(0.5);
            userTagMapper.insert(userTag);
        }
    }

    @Override
    public void removeTag(Long userId, Long tagId) {
        userTagMapper.deleteByIdAndUserId(tagId, userId);
    }

    @Override
    public List<UserTag> getUserTags(Long userId) {
        return userTagMapper.selectByUserId(userId);
    }

    @Override
    public void updateTags(Long userId, List<String> tagNames) {
        userTagMapper.deleteByUserId(userId);
        for (String tagName : tagNames) {
            if (tagName != null && !tagName.trim().isEmpty()) {
                UserTag userTag = new UserTag();
                userTag.setUserId(userId);
                userTag.setTag(tagName.trim());
                userTag.setWeight(0.5);
                userTagMapper.insert(userTag);
            }
        }
    }
}