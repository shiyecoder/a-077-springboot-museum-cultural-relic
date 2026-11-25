package com.museum.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.museum.common.PageResult;
import com.museum.common.Result;
import com.museum.entity.Artifact;
import com.museum.service.ArtifactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/artifact")
public class ArtifactController {

    @Autowired
    private ArtifactService artifactService;

    @GetMapping("/list")
    public Result<PageResult<Artifact>> getArtifactList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String dynasty,
            @RequestParam(required = false) String material,
            @RequestParam(required = false) String status) {
        Page<Artifact> page = artifactService.getArtifactList(current, size, keyword, categoryId, dynasty, material, status);
        PageResult<Artifact> pageResult = new PageResult<>(page.getTotal(), page.getRecords());
        return Result.success(pageResult);
    }

    @GetMapping("/{id}")
    public Result<Artifact> getArtifactDetail(@PathVariable Long id) {
        Artifact artifact = artifactService.getArtifactDetail(id);
        if (artifact == null) {
            return Result.error("文物不存在");
        }
        return Result.success(artifact);
    }

    @PostMapping
    public Result<Void> addArtifact(@RequestBody Artifact artifact) {
        artifactService.save(artifact);
        return Result.success("添加成功");
    }

    @PutMapping("/{id}")
    public Result<Void> updateArtifact(@PathVariable Long id, @RequestBody Artifact artifact) {
        artifact.setId(id);
        artifactService.updateById(artifact);
        return Result.success("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteArtifact(@PathVariable Long id) {
        artifactService.removeById(id);
        return Result.success("删除成功");
    }

    /**
     * 借出文物
     */
    @PostMapping("/{id}/borrow")
    public Result<Void> borrowArtifact(@PathVariable Long id, @RequestBody java.util.Map<String, String> request) {
        String museumName = request.get("museumName");
        if (museumName == null || museumName.trim().isEmpty()) {
            return Result.error("请填写借出博物馆名称");
        }
        try {
            artifactService.borrowArtifact(id, museumName);
            return Result.success("借出成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 归还文物
     */
    @PostMapping("/{id}/return")
    public Result<Void> returnArtifact(@PathVariable Long id) {
        try {
            artifactService.returnArtifact(id);
            return Result.success("归还成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}










