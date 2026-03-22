package com.org.airagagent.ugc.mapper;

import com.org.airagagent.ugc.entity.Merchant;
import com.org.airagagent.ugc.entity.MerchantServiceRow;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface MerchantMapper {

    int count();

    List<Merchant> selectPage(@Param("offset") int offset, @Param("limit") int limit);

    int existsById(@Param("id") String id);

    List<MerchantServiceRow> selectServiceNamesByMerchantIds(@Param("ids") List<String> ids);
}
