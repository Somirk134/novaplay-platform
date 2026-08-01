package com.novaplay.module.social.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.social.infrastructure.persistence.dataobject.SocialTopicDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SocialTopicMapper extends BaseMapper<SocialTopicDO> {
}
