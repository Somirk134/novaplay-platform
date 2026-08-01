package com.novaplay.module.game.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.game.infrastructure.persistence.dataobject.GameCategoryDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GameCategoryMapper extends BaseMapper<GameCategoryDO> {
}
