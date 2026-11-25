package com.museum.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.museum.entity.Banner;

import java.util.List;

public interface BannerService extends IService<Banner> {
    List<Banner> getActiveBanners();
    Page<Banner> getBannerPage(Long current, Long size);
}
