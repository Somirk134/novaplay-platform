package com.novaplay.module.search.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.novaplay.module.search.infrastructure.persistence.dataobject.SearchTagRelationDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SearchTagRelationMapper extends BaseMapper<SearchTagRelationDO> {
}
