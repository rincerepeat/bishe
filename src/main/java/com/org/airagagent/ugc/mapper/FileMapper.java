package com.org.airagagent.ugc.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface FileMapper {

    int insert(@Param("id") String id,
               @Param("userId") String userId,
               @Param("filename") String filename,
               @Param("path") String path,
               @Param("type") String type,
               @Param("size") long size);

    List<String> selectPathsByIds(@Param("ids") List<String> ids);
}
