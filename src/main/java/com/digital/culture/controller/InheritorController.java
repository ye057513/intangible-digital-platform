package com.digital.culture.controller;

import com.digital.culture.common.result.Result;
import com.digital.culture.entity.*;
import com.digital.culture.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/inheritor")
public class InheritorController {

    @Autowired
    private InheritorService inheritorService;

    @Autowired
    private VideoService videoService;

    @Autowired
    private ChatRoomService chatRoomService;

    @Autowired
    private MaterialService materialService;

    // 获取已通过的传承人列表（公开接口）
    @GetMapping("/list")
    public Result<List<Inheritor>> getInheritorList() {
        return inheritorService.getApprovedInheritors();
    }

    // 根据ID获取传承人详情（公开接口）
    @GetMapping("/{id}")
    public Result<Inheritor> getInheritorById(@PathVariable Long id) {
        return inheritorService.getInheritorById(id);
    }

    // 申请成为传承人
    @PostMapping("/apply")
    public Result<String> applyInheritor(@RequestBody Inheritor inheritor, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return inheritorService.applyToInheritor(inheritor, userId);
    }

    // 获取传承人个人资料
    @GetMapping("/profile")
    public Result<Inheritor> getProfile(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return inheritorService.getProfileByUserId(userId);
    }

    // 更新传承人资料
    @PutMapping("/profile")
    public Result<String> updateProfile(@RequestBody Inheritor inheritor, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        inheritor.setUserId(userId);
        return inheritorService.updateProfile(inheritor);
    }

    // 更新关联非遗资料
    @PutMapping("/culture/update")
    public Result<String> updateCulture(@RequestBody IntangibleCulture culture, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return inheritorService.updateCultureInfo(culture, userId);
    }

    // 添加非遗资料
    @PostMapping("/culture/add")
    public Result<String> addCulture(@RequestBody IntangibleCulture culture, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return inheritorService.addCultureInfo(culture, userId);
    }

    // 传承人获取我的视频列表
    @GetMapping("/videos")
    public Result<List<Video>> getMyVideos(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return videoService.getVideosByPublisherId(userId);
    }

    // 传承人发布视频
    @PostMapping("/video/publish")
    public Result<String> publishVideo(@RequestBody Video video, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        video.setPublisherId(userId);
        return videoService.publishVideo(video);
    }

    // 传承人删除视频
    @DeleteMapping("/video/delete/{id}")
    public Result<String> deleteVideo(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        // 检查是否是该传承人发布的视频
        Result<Video> videoResult = videoService.getVideoById(id);
        if (videoResult.getCode() == 1 && videoResult.getData() != null) {
            Video video = videoResult.getData();
            if (video.getPublisherId() != null && !video.getPublisherId().equals(userId)) {
                return Result.fail("无权删除他人发布的视频");
            }
        }
        return videoService.deleteVideo(id);
    }

    // 传承人创建协作房间
    @PostMapping("/room/create")
    public Result<String> createRoom(@RequestBody ChatRoom room, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        room.setOwnerId(userId);
        return chatRoomService.addChatRoom(room);
    }

    // 传承人获取我的协作房间列表
    @GetMapping("/rooms")
    public Result<List<ChatRoom>> getMyRooms(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return chatRoomService.getRoomsByOwnerId(userId);
    }

    // 传承人删除协作房间
    @DeleteMapping("/room/delete/{id}")
    public Result<String> deleteRoom(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        Integer role = (Integer) request.getAttribute("role");
        return chatRoomService.deleteChatRoom(id, userId, role);
    }

    // 传承人添加材料
    @PostMapping("/material/add")
    public Result<String> addMaterial(@RequestBody Material material, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        material.setUploaderId(userId);
        return materialService.addMaterial(material);
    }

    // 传承人获取我的材料列表
    @GetMapping("/materials")
    public Result<List<Material>> getMyMaterials(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return materialService.getMaterialsByUploaderId(userId);
    }

    // 传承人删除材料
    @DeleteMapping("/material/delete/{id}")
    public Result<String> deleteMaterial(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        // 检查是否是该传承人上传的材料
        Result<Material> materialResult = materialService.getMaterialById(id);
        if (materialResult.getCode() == 1 && materialResult.getData() != null) {
            Material material = materialResult.getData();
            if (material.getUploaderId() != null && !material.getUploaderId().equals(userId)) {
                return Result.fail("无权删除他人上传的材料");
            }
        }
        return materialService.deleteMaterial(id);
    }
}
