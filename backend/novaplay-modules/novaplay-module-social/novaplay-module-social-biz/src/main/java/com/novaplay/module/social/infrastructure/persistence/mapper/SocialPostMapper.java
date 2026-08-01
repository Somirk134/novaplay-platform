package com.novaplay.module.social.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialPostDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SocialPostMapper extends BaseMapper<SocialPostDO> {
}
