package com.museum.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.museum.common.PageResult;
import com.museum.common.Result;
import com.museum.entity.Banner;
import com.museum.service.BannerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/banner")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    @GetMapping("/list")
    public Result<List<Banner>> getActiveBanners() {
        List<Banner> list = bannerService.getActiveBanners();
        return Result.success(list);
    }

    @GetMapping("/page")
    public Result<PageResult<Banner>> getBannerPage(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        Page<Banner> page = bannerService.getBannerPage(current, size);
        PageResult<Banner> pageResult = new PageResult<>(page.getTotal(), page.getRecords());
        return Result.success(pageResult);
    }

    @PostMapping
    public Result<Void> addBanner(@RequestBody Banner banner) {
        bannerService.save(banner);
        return Result.success("添加成功");
    }

    @PutMapping("/{id}")
    public Result<Void> updateBanner(@PathVariable Long id, @RequestBody Banner banner) {
        banner.setId(id);
        bannerService.updateById(banner);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteBanner(@PathVariable Long id) {
        bannerService.removeById(id);
        return Result.success("删除成功");
    }
}
