package com.testtool.quicklink.controller;

import com.testtool.common.core.R;
import com.testtool.quicklink.dto.QlAccountDTO;
import com.testtool.quicklink.service.QlAccountService;
import com.testtool.quicklink.vo.QlAccountVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 链接关联账号接口。密码默认不返回，需通过 reveal 获取并审计。
 */
@Tag(name = "链接账号")
@RestController
@RequestMapping("/quicklink/account")
@RequiredArgsConstructor
public class QlAccountController {

    private final QlAccountService accountService;

    @Operation(summary = "某链接下我可见的账号列表")
    @GetMapping("/byLink/{linkId}")
    public R<List<QlAccountVO>> listByLink(@PathVariable Long linkId) {
        return R.ok(accountService.listVisibleByLink(linkId));
    }

    @Operation(summary = "新增账号")
    @PostMapping
    public R<Long> add(@Valid @RequestBody QlAccountDTO dto) {
        return R.ok(accountService.create(dto));
    }

    @Operation(summary = "修改账号")
    @PutMapping
    public R<Void> update(@Valid @RequestBody QlAccountDTO dto) {
        accountService.update(dto);
        return R.ok();
    }

    @Operation(summary = "删除账号")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        accountService.delete(id);
        return R.ok();
    }

    @Operation(summary = "查看/复制密码（解密并审计）")
    @GetMapping("/{id}/password")
    public R<Map<String, String>> reveal(@PathVariable Long id) {
        return R.ok(Map.of("password", accountService.revealPassword(id)));
    }
}
