package com.gamemarket.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.gamemarket.dto.GameItemDTO;
import com.gamemarket.entity.GameItem;

/**
 * 游戏道具服务接口
 */
public interface GameItemService extends IService<GameItem> {

    /**
     * 分页查询道具列表
     */
    Page<GameItem> listItems(Integer pageNum, Integer pageSize, String keyword, 
                              Long categoryId, String gameName, String rarity);

    /**
     * 获取道具详情
     */
    GameItem getItemDetail(Long id);

    /**
     * 发布道具（卖家）
     */
    void publishItem(Long sellerId, GameItemDTO dto);

    /**
     * 更新道具信息
     */
    void updateItem(Long sellerId, GameItemDTO dto);

    /**
     * 下架道具
     */
    void offShelf(Long sellerId, Long itemId);

    /**
     * 上架道具
     */
    void onShelf(Long sellerId, Long itemId);

    /**
     * 删除道具
     */
    void deleteItem(Long sellerId, Long itemId);

    /**
     * 获取卖家的道具列表
     */
    Page<GameItem> getSellerItems(Long sellerId, Integer pageNum, Integer pageSize, Integer status);

    /**
     * 获取热门道具
     */
    java.util.List<GameItem> getHotItems(Integer limit);
}

