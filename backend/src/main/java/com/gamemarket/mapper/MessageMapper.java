package com.gamemarket.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gamemarket.entity.Message;
import org.apache.ibatis.annotations.Mapper;

/**
 * 消息通知Mapper接口
 */
@Mapper
public interface MessageMapper extends BaseMapper<Message> {
}

