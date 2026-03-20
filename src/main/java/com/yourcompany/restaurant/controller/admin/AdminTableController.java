package com.yourcompany.restaurant.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yourcompany.restaurant.common.auth.StaffContext;
import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.entity.Table;
import com.yourcompany.restaurant.service.TableService;
import com.yourcompany.restaurant.service.WxMiniappCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.List;

@RestController
@RequestMapping("/admin/table")
public class AdminTableController {

    @Autowired
    private TableService tableService;

    @Autowired
    private WxMiniappCodeService wxMiniappCodeService;

    @PostMapping("/save")
    public Result<?> save(@RequestBody Table table) {
        Long staffShopId = StaffContext.getShopId();
        if (staffShopId != null) {
            table.setShopId(staffShopId);
        }
        tableService.saveOrUpdate(table);
        return Result.success();
    }

    @PostMapping("/delete")
    public Result<?> delete(@RequestParam Long id) {
        Long staffShopId = StaffContext.getShopId();
        Table table = tableService.getById(id);
        if (table == null) {
            return Result.error("桌位不存在");
        }
        if (staffShopId != null && !staffShopId.equals(table.getShopId())) {
            return Result.error("无权限");
        }
        tableService.removeById(id);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<?> list(@RequestParam Long shopId) {
        Long staffShopId = StaffContext.getShopId();
        if (staffShopId != null && !staffShopId.equals(shopId)) {
            return Result.error("无权限");
        }
        QueryWrapper<Table> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("shop_id", staffShopId == null ? shopId : staffShopId);
        List<Table> list = tableService.list(queryWrapper);
        return Result.success(list);
    }

    @GetMapping("/qrcode")
    public Result<?> qrcode(@RequestParam Long id) {
        Long staffShopId = StaffContext.getShopId();
        Table table = tableService.getById(id);
        if (table == null) {
            return Result.error("桌位不存在");
        }
        if (staffShopId != null && !staffShopId.equals(table.getShopId())) {
            return Result.error("无权限");
        }
        byte[] png = wxMiniappCodeService.createTableMenuCode(table.getShopId(), table.getTableNo());
        String base64 = Base64.getEncoder().encodeToString(png);
        return Result.success(base64);
    }
}
