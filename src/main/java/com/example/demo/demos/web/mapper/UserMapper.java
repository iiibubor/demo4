package com.example.demo.demos.web.mapper;

import com.example.demo.demos.web.entity.User;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface UserMapper {
    @Select("SELECT * FROM user WHERE email = #{email} AND password = #{password}")
    User login(@Param("email") String email, @Param("password") String password);

    @Insert("INSERT INTO user (name, email, password) VALUES (#{name}, #{email}, #{password})")
    void register(@Param("name") String name, @Param("email") String email, @Param("password") String password);

    @Select("SELECT id, name, avatar FROM user WHERE name LIKE CONCAT('%', #{name}, '%') AND id != #{userId}")
    List<User> searchUsers(@Param("name") String name, @Param("userId") Integer userId);

    @Update("UPDATE user SET avatar = #{avatar} WHERE id = #{userId}")
    void updateAvatar(@Param("userId") Integer userId, @Param("avatar") String avatar);
}