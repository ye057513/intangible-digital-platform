package com.digital.culture.service;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.Video;
import java.util.List;

public interface VideoService {
    Result<String> publishVideo(Video video);

    Result<Video> getVideoById(Long id);

    Result<List<Video>> getVideosByCultureId(Long cultureId);

    Result<List<Video>> getVideosByPublisherId(Long publisherId);

    Result<List<Video>> getAllVideos();

    Result<String> updateVideo(Video video);

    Result<String> auditVideo(Long id, Integer status, Long auditorId);

    Result<String> deleteVideo(Long id);

    Result<List<Video>> getAllApprovedVideos();
}
