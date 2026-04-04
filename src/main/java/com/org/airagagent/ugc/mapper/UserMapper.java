package com.org.airagagent.ugc.mapper;

import com.org.airagagent.ugc.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {

    int countByUsernameLike(@Param("q") String q);

    List<User> selectPage(@Param("q") String q, @Param("offset") int offset, @Param("limit") int limit);

    int updateStatus(@Param("id") String id, @Param("status") String status);

    User selectByUsername(@Param("username") String username);

    User selectByEmail(@Param("email") String email);

    int insert(User user);

    User selectById(@Param("id") String id);

    String selectFirstUserId();
}
