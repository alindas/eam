package com.eam.controller;

import com.eam.common.annotation.Log;
import com.eam.common.constant.Constants;
import com.eam.common.core.PageResult;
import com.eam.common.core.Result;
import com.eam.system.domain.AssetBorrow;
import com.eam.system.dto.AssetBorrowDTO;
import com.eam.system.service.IAssetBorrowService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 资产借用控制器
 *
 * 【借用流程对应的API】
 *   申请借用 → POST   /asset/borrow/apply
 *   审批     → PUT    /asset/borrow/approve
 *   归还     → PUT    /asset/borrow/return
 *   列表     → GET    /asset/borrow/list
 */
@RestController
@RequestMapping("/asset/borrow")
@RequiredArgsConstructor
public class AssetBorrowController {

    private final IAssetBorrowService borrowService;

    /**
     * 查询借用记录列表
     * GET /api/asset/borrow/list
     */
    @GetMapping("/list")
    @PreAuthorize("hasAuthority('asset:borrow:list')")
    public Result<PageResult<AssetBorrow>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        PageResult<AssetBorrow> pageResult = borrowService.selectBorrowPage(pageNum, pageSize, status);
        return Result.success(pageResult);
    }

    /**
     * 提交借用申请
     * POST /api/asset/borrow/apply
     *
     * 前端传入：assetId（必填）、borrowerId（必填）、borrowReason、expectedReturnDate
     */
    @PostMapping("/apply")
    @PreAuthorize("hasAuthority('asset:borrow:add')")
    @Log(title = "资产借用", businessType = Constants.BUSINESS_TYPE_INSERT)
    public Result<Void> apply(@Valid @RequestBody AssetBorrowDTO dto) {
        borrowService.applyBorrow(dto);
        return Result.successMsg("借用申请提交成功");
    }

    /**
     * 审批借用申请
     * PUT /api/asset/borrow/approve
     *
     * 前端传入：borrowId（必填）、status（1=通过/借出 3=驳回）、approveRemark
     */
    @PutMapping("/approve")
    @PreAuthorize("hasAuthority('asset:borrow:approve')")
    @Log(title = "借用审批", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> approve(@RequestBody AssetBorrowDTO dto) {
        borrowService.approveBorrow(dto);
        return Result.successMsg("审批完成");
    }

    /**
     * 归还资产
     * PUT /api/asset/borrow/return
     *
     * 前端传入：borrowId（必填）、returnCondition（设备状况描述）
     *
     * 【为什么路径用 /return 而不是 RESTful 风格？】
     * 严格的RESTful会用 PATCH /asset/borrow/{id}/status 来更新状态，
     * 但业务操作型接口用动词命名更易理解。
     * 实际项目中常混合使用，保证语义清晰即可。
     */
    @PutMapping("/return")
    @PreAuthorize("hasAuthority('asset:borrow:return')")
    @Log(title = "资产归还", businessType = Constants.BUSINESS_TYPE_UPDATE)
    public Result<Void> returnAsset(@RequestBody AssetBorrowDTO dto) {
        borrowService.returnAsset(dto);
        return Result.successMsg("归还成功");
    }
}
