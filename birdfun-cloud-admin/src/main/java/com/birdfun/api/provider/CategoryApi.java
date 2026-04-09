package com.birdfun.api.provider;

import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.po.CategoryInfo;
import com.birdfun.service.CategoryInfoService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author Afish
 * @date 2025/5/3 11:45
 */
@RestController
@RequestMapping(Constants.INNER_API_PREFIX)
public class CategoryApi {
    @Resource
    private CategoryInfoService categoryInfoService;

    @RequestMapping("/loadAllCategory")
    public List<CategoryInfo> loadAllCategory() {
        return categoryInfoService.getAllCategoryList();
    }
}
