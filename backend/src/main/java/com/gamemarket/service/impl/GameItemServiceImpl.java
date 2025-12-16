package com.gamemarket.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.gamemarket.common.BusinessException;
import com.gamemarket.dto.GameItemDTO;
import com.gamemarket.entity.GameItem;
import com.gamemarket.mapper.GameItemMapper;
import com.gamemarket.service.GameItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 游戏道具服务实现类
 */
@Service
@RequiredArgsConstructor
public class GameItemServiceImpl extends ServiceImpl<GameItemMapper, GameItem> implements GameItemService {

    private final StringRedisTemplate redisTemplate;
    private static final String HOT_ITEMS_KEY = "game:hot:items";

    @Override
    public Page<GameItem> listItems(Integer pageNum, Integer pageSize, String keyword,
                                     Long categoryId, String gameName, String rarity) {
        Page<GameItem> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<GameItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GameItem::getStatus, 1)  // 只查询在售的
                .like(StrUtil.isNotBlank(keyword), GameItem::getName, keyword)
                .eq(categoryId != null, GameItem::getCategoryId, categoryId)
                .eq(StrUtil.isNotBlank(gameName), GameItem::getGameName, gameName)
                .eq(StrUtil.isNotBlank(rarity), GameItem::getRarity, rarity)
                .orderByDesc(GameItem::getCreateTime);

        return this.page(page, wrapper);
    }

    @Override
    public GameItem getItemDetail(Long id) {
        GameItem item = this.getById(id);
        if (item == null || item.getDeleted() == 1) {
            throw BusinessException.of("道具不存在");
        }
        return item;
    }

    @Override
    @Transactional
    public void publishItem(Long sellerId, GameItemDTO dto) {
        GameItem item = BeanUtil.copyProperties(dto, GameItem.class);
        item.setSellerId(sellerId);
        item.setStatus(1);  // 默认在售
        item.setSales(0);
        item.setDeleted(0);

        this.save(item);
    }

    @Override
    @Transactional
    public void updateItem(Long sellerId, GameItemDTO dto) {
        if (dto.getId() == null) {
            throw BusinessException.of("道具ID不能为空");
        }

        GameItem item = this.getById(dto.getId());
        if (item == null) {
            throw BusinessException.of("道具不存在");
        }

        // 验证是否是道具所有者
        if (!item.getSellerId().equals(sellerId)) {
            throw BusinessException.of("无权操作此道具");
        }

        // 更新道具信息
        BeanUtil.copyProperties(dto, item, "id", "sellerId", "sales", "deleted", "createTime");
        this.updateById(item);
    }

    @Override
    @Transactional
    public void offShelf(Long sellerId, Long itemId) {
        GameItem item = this.getById(itemId);
        if (item == null) {
            throw BusinessException.of("道具不存在");
        }

        if (!item.getSellerId().equals(sellerId)) {
            throw BusinessException.of("无权操作此道具");
        }

        item.setStatus(0);
        this.updateById(item);
    }

    @Override
    @Transactional
    public void onShelf(Long sellerId, Long itemId) {
        GameItem item = this.getById(itemId);
        if (item == null) {
            throw BusinessException.of("道具不存在");
        }

        if (!item.getSellerId().equals(sellerId)) {
            throw BusinessException.of("无权操作此道具");
        }

        if (item.getStock() <= 0) {
            throw BusinessException.of("库存不足，无法上架");
        }

        item.setStatus(1);
        this.updateById(item);
    }

    @Override
    @Transactional
    public void deleteItem(Long sellerId, Long itemId) {
        GameItem item = this.getById(itemId);
        if (item == null) {
            throw BusinessException.of("道具不存在");
        }

        if (!item.getSellerId().equals(sellerId)) {
            throw BusinessException.of("无权操作此道具");
        }

        // 逻辑删除
        this.removeById(itemId);
    }

    @Override
    public Page<GameItem> getSellerItems(Long sellerId, Integer pageNum, Integer pageSize, Integer status) {
        Page<GameItem> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<GameItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GameItem::getSellerId, sellerId)
                .eq(status != null, GameItem::getStatus, status)
                .orderByDesc(GameItem::getCreateTime);

        return this.page(page, wrapper);
    }

    @Override
    public List<GameItem> getHotItems(Integer limit) {
        // 按销量排序获取热门道具
        return this.lambdaQuery()
                .eq(GameItem::getStatus, 1)
                .orderByDesc(GameItem::getSales)
                .last("LIMIT " + limit)
                .list();
    }
}

