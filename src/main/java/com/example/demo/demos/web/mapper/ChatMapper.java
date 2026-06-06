package com.example.demo.demos.web.mapper;

import com.example.demo.demos.web.entity.Chat;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ChatMapper {

    @Insert("INSERT INTO chat(user_id, target_name, sender, content) VALUES(#{userId}, #{targetName}, #{sender}, #{content})")
    void addChat(Integer userId, String targetName, String sender, String content);

    @Select("SELECT * FROM chat WHERE user_id=#{userId} AND target_name=#{targetName} ORDER BY create_time")
    List<Chat> getChatList(Integer userId, String targetName);
}