package com.example.demo.demos.web.mapper;

import com.example.demo.demos.web.entity.Friend;
import com.example.demo.demos.web.entity.User; // 新增：导入 User 类
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface FriendMapper {
    @Insert("INSERT INTO friend (user_id, friend_id) VALUES (#{userId}, #{friendId})")
    void addFriend(@Param("userId") Integer userId, @Param("friendId") Integer friendId);

    @Select("SELECT COUNT(*) FROM friend WHERE user_id = #{userId} AND friend_id = #{friendId}")
    int isFriend(@Param("userId") Integer userId, @Param("friendId") Integer friendId);

    @Select("SELECT u.id, u.name, u.avatar FROM friend f JOIN user u ON f.friend_id = u.id WHERE f.user_id = #{userId}")
    List<User> getFriendList(@Param("userId") Integer userId);
}
