package com.yourcompany.restaurant.controller.mini;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yourcompany.restaurant.common.result.Result;
import com.yourcompany.restaurant.entity.Table;
import com.yourcompany.restaurant.service.TableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/mini/table")
public class MiniTableController {

    @Autowired
    private TableService tableService;

    @GetMapping("/info")
    public Result<?> info(@RequestParam String tableNo) {
        QueryWrapper<Table> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("table_no", tableNo);
        Table table = tableService.getOne(queryWrapper);
        return Result.success(table);
    }
}