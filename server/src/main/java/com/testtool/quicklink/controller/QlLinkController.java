package com.testtool.quicklink.controller;

import com.testtool.common.core.PageResult;
import com.testtool.common.core.R;
import com.testtool.quicklink.domain.QlLink;
import com.testtool.quicklink.service.QlLinkService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 快捷链接接口。
 */
@Tag(name = "快捷链接")
@RestController
@RequestMapping("/quicklink/link")
@RequiredArgsConstructor
public class QlLinkController {

    private final QlLinkService linkService;

    @Operation(summary = "分页查询")
    @GetMapping("/page")
    public R<PageResult<QlLink>> page(@RequestParam(defaultValue = "1") Integer pageNum,
                                      @RequestParam(defaultValue = "10") Integer pageSize,
                                      @RequestParam(required = false) String name,
                                      @RequestParam(required = false) String category) {
        return R.ok(PageResult.of(linkService.page(pageNum, pageSize, name, category)));
    }

    @Operation(summary = "全部链接（按分类分组展示用）")
    @GetMapping("/all")
    public R<List<QlLink>> all() {
        return R.ok(linkService.listAll());
    }

    @Operation(summary = "详情")
    @GetMapping("/{id}")
    public R<QlLink> get(@PathVariable Long id) {
        return R.ok(linkService.getById(id));
    }

    @Operation(summary = "新增")
    @PostMapping
    public R<Long> add(@Valid @RequestBody QlLink link) {
        return R.ok(linkService.create(link));
    }

    @Operation(summary = "修改")
    @PutMapping
    public R<Void> update(@RequestBody QlLink link) {
        linkService.update(link);
        return R.ok();
    }

    @Operation(summary = "删除")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        linkService.delete(id);
        return R.ok();
    }
}
