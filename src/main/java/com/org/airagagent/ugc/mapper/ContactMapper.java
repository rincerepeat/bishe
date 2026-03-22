package com.org.airagagent.ugc.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ContactMapper {

    int insert(@Param("id") String id,
               @Param("merchantId") String merchantId,
               @Param("userId") String userId,
               @Param("message") String message);
}
