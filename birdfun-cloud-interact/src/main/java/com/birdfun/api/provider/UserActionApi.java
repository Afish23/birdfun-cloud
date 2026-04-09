package com.birdfun.api.provider;

import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.po.UserAction;
import com.birdfun.entity.query.UserActionQuery;
import com.birdfun.entity.vo.PaginationResultVO;
import com.birdfun.service.UserActionService;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.util.List;


/**
 * @author Afish
 * @date 2025/5/3 11:45
 */
@RestController
@RequestMapping(Constants.INNER_API_PREFIX + "/userAction")
public class UserActionApi {

    @Resource
    private UserActionService userActionService;

    @RequestMapping("/getUserActionList")
    public List<UserAction> getUserActionList (@RequestBody UserActionQuery userActionQuery) {
        return userActionService.findListByParam(userActionQuery);
    }
}
