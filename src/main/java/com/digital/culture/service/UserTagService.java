package com.digital.culture.service;

import com.digital.culture.entity.UserTag;

import java.util.List;

public interface UserTagService {

    void addTag(Long userId, String tagName);

    void removeTag(Long userId, Long tagId);

    List<UserTag> getUserTags(Long userId);

    void updateTags(Long userId, List<String> tagNames);
}