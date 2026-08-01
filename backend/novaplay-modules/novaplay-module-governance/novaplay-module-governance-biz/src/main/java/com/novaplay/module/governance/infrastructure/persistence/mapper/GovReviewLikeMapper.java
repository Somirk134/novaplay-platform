package com.novaplay.module.governance.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.governance.infrastructure.persistence.dataobject.GovReviewLikeDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GovReviewLikeMapper extends BaseMapper<GovReviewLikeDO> {
}
