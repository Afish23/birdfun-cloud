package com.birdfun.api.consumer;

import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.po.CategoryInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * @author Afish
 * @date 2025/5/3 11:45
 */
@FeignClient(name = Constants.SERVER_NAME_ADMIN)
public interface CategoryClient {

    @RequestMapping(Constants.INNER_API_PREFIX + "/loadAllCategory")
    List<CategoryInfo> loadAllCategory();
}
