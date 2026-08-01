package com.novaplay.module.game.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.game.infrastructure.persistence.dataobject.GameGameDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface GameGameMapper extends BaseMapper<GameGameDO> {
}
