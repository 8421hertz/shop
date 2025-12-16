package com.gamemarket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gamemarket.entity.GameItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 游戏道具Mapper接口
 */
@Mapper
public interface GameItemMapper extends BaseMapper<GameItem> {
}

