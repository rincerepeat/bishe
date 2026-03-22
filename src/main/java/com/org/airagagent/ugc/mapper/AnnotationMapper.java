package com.org.airagagent.ugc.mapper;

import com.org.airagagent.ugc.entity.AnnotationRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface AnnotationMapper {

    int insert(@Param("id") String id, @Param("contentId") String contentId, @Param("annotation") String annotation);

    List<AnnotationRow> selectByContentIds(@Param("ids") List<String> contentIds);
}
