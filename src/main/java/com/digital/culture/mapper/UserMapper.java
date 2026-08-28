package com.digital.culture.mapper;

import com.digital.culture.entity.User;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface UserMapper {

        // 新增用户（注册用）
        @Insert("INSERT INTO user (phone, username, password, email, role, admin_type) " +
                        "VALUES (#{phone}, #{username}, #{password}, #{email}, #{role}, #{adminType})")
        int insert(User user);

        // 根据手机号查询用户
        @Select("SELECT id, username, password, email, phone, role, admin_type as adminType, status, avatar, bio, create_time as createTime, update_time as updateTime FROM user WHERE phone = #{phone}")
        User selectByPhone(String phone);

        // 根据账号（手机号/用户名）查询用户（登录用）
        @Select("SELECT id, username, password, email, phone, role, admin_type as adminType, status, avatar, bio, create_time as createTime, update_time as updateTime FROM user WHERE phone = #{account} OR username = #{account}")
        User selectByAccount(String account);

        // 根据ID查询用户
        @Select("SELECT id, username, password, email, phone, role, admin_type as adminType, status, avatar, bio, create_time as createTime, update_time as updateTime FROM user WHERE id = #{id}")
        User selectById(Long id);

        // 更新用户信息
        @Update("UPDATE user SET username = #{username}, email = #{email}, avatar = #{avatar}, bio = #{bio}, update_time = NOW() WHERE id = #{id}")
        int updateUser(User user);

        // 更新密码
        @Update("UPDATE user SET password = #{password}, update_time = NOW() WHERE id = #{id}")
        int updatePassword(@Param("id") Long id, @Param("password") String password);

        // 查询所有用户
        @Select("SELECT id, username, password, email, phone, role, admin_type as adminType, status, avatar, bio, create_time as createTime, update_time as updateTime FROM user ORDER BY create_time DESC")
        List<User> selectAll();

        // 更新用户状态
        @Update("UPDATE user SET status = #{status}, update_time = NOW() WHERE id = #{id}")
        int updateStatus(@Param("id") Long id, @Param("status") Integer status);

        // 删除用户
        @Delete("DELETE FROM user WHERE id = #{id}")
        int deleteById(Long id);

        // 更新管理员类型
        @Update("UPDATE user SET admin_type = #{adminType}, update_time = NOW() WHERE id = #{id}")
        int updateAdminType(@Param("id") Long id, @Param("adminType") Integer adminType);

        // 更新用户角色
        @Update("UPDATE user SET role = #{role}, update_time = NOW() WHERE id = #{id}")
        int updateRole(@Param("id") Long id, @Param("role") Integer role);

        // 查询管理员列表
        @Select("SELECT id, username, password, email, phone, role, admin_type as adminType, status, avatar, bio, create_time as createTime, update_time as updateTime FROM user WHERE role = 3 ORDER BY create_time DESC")
        List<User> selectAdmins();

        // 更新用户头像
        @Update("UPDATE user SET avatar = #{avatarUrl}, update_time = NOW() WHERE id = #{userId}")
        int updateAvatar(@Param("userId") Long userId, @Param("avatarUrl") String avatarUrl);

        // 更新用户信息（管理员用）
        @Update("<script>" +
                        "UPDATE user SET update_time = NOW()" +
                        "<if test='username != null'>, username = #{username}</if>" +
                        "<if test='phone != null'>, phone = #{phone}</if>" +
                        "<if test='email != null'>, email = #{email}</if>" +
                        "<if test='bio != null'>, bio = #{bio}</if>" +
                        " WHERE id = #{id}" +
                        "</script>")
        int updateUserByAdmin(@Param("id") Long id, @Param("username") String username,
                        @Param("phone") String phone, @Param("email") String email, @Param("bio") String bio);
}