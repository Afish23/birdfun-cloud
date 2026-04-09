package com.birdfun.controller;

import com.birdfun.annotation.GlobalInterceptor;
import com.birdfun.annotation.RecordUserMessage;
import com.birdfun.component.RedisComponent;
import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.enums.MessageTypeEnum;
import com.birdfun.entity.po.UserAction;
import com.birdfun.entity.vo.ResponseVO;
import com.birdfun.service.UserActionService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

/**
 * @author Afish
 * @date 2025/4/2 14:10
 */
@RestController
@RequestMapping("/online")
@Validated
public class OnlineController extends ABaseController{
    @Resource
    private RedisComponent redisComponent;

    @RequestMapping("/reportVideoPlayOnline")
    public ResponseVO reportVideoPlayOnline(@NotEmpty String fileId, @NotEmpty String deviceId){
        return getSuccessResponseVO(redisComponent.reportVideoPlayOnline(fileId, deviceId));
    }
}
