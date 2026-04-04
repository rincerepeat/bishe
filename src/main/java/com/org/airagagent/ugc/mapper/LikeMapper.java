package com.org.airagagent.ugc.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LikeMapper {

    int exists(@Param("contentId") String contentId, @Param("userId") String userId);

    int insert(@Param("id") String id, @Param("contentId") String contentId, @Param("userId") String userId);

    int delete(@Param("contentId") String contentId, @Param("userId") String userId);

    /** 按点赞过的内容类型计数，返回占比最高的一类（image/video），无数据返回 null */
    String selectDominantLikedContentType(@Param("userId") String userId);
}
