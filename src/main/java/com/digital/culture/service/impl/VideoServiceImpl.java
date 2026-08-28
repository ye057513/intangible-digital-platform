package com.digital.culture.service.impl;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.Video;
import com.digital.culture.mapper.VideoMapper;
import com.digital.culture.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VideoServiceImpl implements VideoService {

    @Autowired
    private VideoMapper videoMapper;

    @Override
    public Result<String> publishVideo(Video video) {
        // 验证必填字段
        if (video.getTitle() == null || video.getTitle().trim().isEmpty()) {
            return Result.fail("视频标题不能为空");
        }
        if (video.getVideoUrl() == null || video.getVideoUrl().trim().isEmpty()) {
            return Result.fail("视频地址不能为空");
        }

        // 设置默认状态为待审核
        video.setStatus(0);

        int rows = videoMapper.insert(video);
        return rows > 0 ? Result.success("视频发布成功，等待审核") : Result.fail("视频发布失败");
    }

    @Override
    public Result<Video> getVideoById(Long id) {
        Video video = videoMapper.selectById(id);
        if (video == null) {
            return Result.fail("视频不存在");
        }
        return Result.success(video);
    }

    @Override
    public Result<List<Video>> getVideosByCultureId(Long cultureId) {
        // 仅返回已审核通过的视频
        List<Video> videos = videoMapper.selectByCultureId(cultureId);
        return Result.success(videos);
    }

    @Override
    public Result<List<Video>> getVideosByPublisherId(Long publisherId) {
        List<Video> videos = videoMapper.selectByPublisherId(publisherId);
        return Result.success(videos);
    }

    @Override
    public Result<List<Video>> getAllVideos() {
        // 管理员查看全部视频（含所有状态）
        List<Video> videos = videoMapper.selectAll();
        return Result.success(videos);
    }

    @Override
    public Result<String> auditVideo(Long id, Integer status, Long auditorId) {
        // 验证视频是否存在
        Video video = videoMapper.selectById(id);
        if (video == null) {
            return Result.fail("视频不存在");
        }

        // 验证状态值
        if (status == null || status < 0 || status > 2) {
            return Result.fail("无效的审核状态");
        }

        int rows = videoMapper.updateStatus(id, status);
        if (rows > 0) {
            String statusText = switch (status) {
                case 0 -> "待审核";
                case 1 -> "审核通过";
                case 2 -> "已下架";
                default -> "未知状态";
            };
            return Result.success("视频状态已更新为：" + statusText);
        }
        return Result.fail("审核操作失败");
    }

    @Override
    public Result<String> deleteVideo(Long id) {
        // 验证视频是否存在
        Video video = videoMapper.selectById(id);
        if (video == null) {
            return Result.fail("视频不存在");
        }

        int rows = videoMapper.deleteById(id);
        return rows > 0 ? Result.success("视频删除成功") : Result.fail("视频删除失败");
    }

    @Override
    public Result<String> updateVideo(Video video) {
        if (video.getId() == null) {
            return Result.fail("视频ID不能为空");
        }
        int rows = videoMapper.update(video);
        return rows > 0 ? Result.success("视频更新成功") : Result.fail("视频更新失败");
    }

    @Override
    public Result<List<Video>> getAllApprovedVideos() {
        List<Video> videos = videoMapper.selectApprovedVideos();
        return Result.success(videos);
    }
}
