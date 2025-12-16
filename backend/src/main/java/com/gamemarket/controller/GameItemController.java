package com.gamemarket.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gamemarket.common.PageResult;
import com.gamemarket.common.Result;
import com.gamemarket.dto.GameItemDTO;
import com.gamemarket.entity.GameItem;
import com.gamemarket.service.GameItemService;
import com.gamemarket.util.UserContext;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 游戏道具控制器
 */
@RestController
@RequestMapping("/item")
@RequiredArgsConstructor
public class GameItemController {

    private final GameItemService gameItemService;

    /**
     * 分页查询道具列表（公开接口）
     */
    @GetMapping("/list")
    public Result<PageResult<GameItem>> listItems(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String gameName,
            @RequestParam(required = false) String rarity) {
        Page<GameItem> page = gameItemService.listItems(pageNum, pageSize, keyword, categoryId, gameName, rarity);
        return Result.success(PageResult.of(page));
    }

    /**
     * 获取道具详情（公开接口）
     */
    @GetMapping("/detail/{id}")
    public Result<GameItem> getItemDetail(@PathVariable Long id) {
        GameItem item = gameItemService.getItemDetail(id);
        return Result.success(item);
    }

    /**
     * 获取热门道具（公开接口）
     */
    @GetMapping("/hot")
    public Result<List<GameItem>> getHotItems(@RequestParam(defaultValue = "10") Integer limit) {
        List<GameItem> hotItems = gameItemService.getHotItems(limit);
        return Result.success(hotItems);
    }

    /**
     * 发布道具
     */
    @PostMapping("/publish")
    public Result<Void> publishItem(@Valid @RequestBody GameItemDTO dto) {
        Long sellerId = UserContext.getUserId();
        gameItemService.publishItem(sellerId, dto);
        return Result.success("发布成功", null);
    }

    /**
     * 更新道具
     */
    @PutMapping("/update")
    public Result<Void> updateItem(@Valid @RequestBody GameItemDTO dto) {
        Long sellerId = UserContext.getUserId();
        gameItemService.updateItem(sellerId, dto);
        return Result.success("更新成功", null);
    }

    /**
     * 下架道具
     */
    @PostMapping("/off-shelf/{id}")
    public Result<Void> offShelf(@PathVariable Long id) {
        Long sellerId = UserContext.getUserId();
        gameItemService.offShelf(sellerId, id);
        return Result.success("下架成功", null);
    }

    /**
     * 上架道具
     */
    @PostMapping("/on-shelf/{id}")
    public Result<Void> onShelf(@PathVariable Long id) {
        Long sellerId = UserContext.getUserId();
        gameItemService.onShelf(sellerId, id);
        return Result.success("上架成功", null);
    }

    /**
     * 删除道具
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteItem(@PathVariable Long id) {
        Long sellerId = UserContext.getUserId();
        gameItemService.deleteItem(sellerId, id);
        return Result.success("删除成功", null);
    }

    /**
     * 获取我发布的道具
     */
    @GetMapping("/my")
    public Result<PageResult<GameItem>> getMyItems(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer status) {
        Long sellerId = UserContext.getUserId();
        Page<GameItem> page = gameItemService.getSellerItems(sellerId, pageNum, pageSize, status);
        return Result.success(PageResult.of(page));
    }
}

