package com.org.airagagent.ugc.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;

@Mapper
public interface BookingMapper {

    int insert(@Param("id") String id,
               @Param("serviceId") String serviceId,
               @Param("userId") String userId,
               @Param("date") LocalDate date,
               @Param("time") String time,
               @Param("people") int people,
               @Param("status") String status);
}
