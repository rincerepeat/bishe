package com.org.airagagent.ugc.mapper;

import com.org.airagagent.ugc.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface CommentMapper {

    int insert(@Param("id") String id,
               @Param("contentId") String contentId,
               @Param("authorId") String authorId,
               @Param("body") String body,
               @Param("date") LocalDate date);

    List<Comment> selectByContentIds(@Param("ids") List<String> contentIds);
}
