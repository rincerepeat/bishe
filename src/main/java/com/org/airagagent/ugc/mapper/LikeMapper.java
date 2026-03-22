package com.org.airagagent.ugc.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface LikeMapper {

    int exists(@Param("contentId") String contentId, @Param("userId") String userId);

    int insert(@Param("id") String id, @Param("contentId") String contentId, @Param("userId") String userId);

    int delete(@Param("contentId") String contentId, @Param("userId") String userId);
}
