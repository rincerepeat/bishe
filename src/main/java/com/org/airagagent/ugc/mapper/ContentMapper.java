package com.org.airagagent.ugc.mapper;

import com.org.airagagent.ugc.entity.ContentFeedRow;
import com.org.airagagent.ugc.entity.ContentModerationRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ContentMapper {

    List<ContentFeedRow> selectFeed(
            @Param("category") String category,
            @Param("sort") String sort,
            @Param("userId") String userId,
            @Param("preferredType") String preferredType,
            @Param("offset") int offset,
            @Param("limit") int limit);

    int countFeed(@Param("category") String category);

    int insert(@Param("id") String id,
               @Param("type") String type,
               @Param("title") String title,
               @Param("description") String description,
               @Param("url") String url,
               @Param("authorId") String authorId,
               @Param("date") LocalDate date,
               @Param("likes") int likes,
               @Param("status") String status);

    int updateStatus(@Param("id") String id, @Param("status") String status);

    int incrementLikes(@Param("id") String id);

    int decrementLikes(@Param("id") String id);

    List<ContentModerationRow> selectModerationList(
            @Param("status") String status,
            @Param("offset") int offset,
            @Param("limit") int limit);

    int countModeration(@Param("status") String status);

    ContentFeedRow selectByIdForViewer(@Param("id") String id, @Param("userId") String userId);
}
