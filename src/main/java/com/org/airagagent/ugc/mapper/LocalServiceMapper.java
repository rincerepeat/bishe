package com.org.airagagent.ugc.mapper;

import com.org.airagagent.ugc.entity.LocalService;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface LocalServiceMapper {

    int count();

    List<LocalService> selectPage(
            @Param("offset") int offset,
            @Param("limit") int limit,
            @Param("preferredType") String preferredType);

    int existsById(@Param("id") String id);
}
