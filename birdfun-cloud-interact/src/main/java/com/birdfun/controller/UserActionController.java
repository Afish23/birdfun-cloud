package com.birdfun.controller;

import com.birdfun.annotation.RecordUserMessage;
import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.enums.MessageTypeEnum;
import com.birdfun.entity.po.UserAction;
import com.birdfun.entity.vo.ResponseVO;
import com.birdfun.service.UserActionService;
import com.birdfun.annotation.GlobalInterceptor;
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
@RequestMapping("/userAction")
@Validated
public class UserActionController extends ABaseController{
    @Resource
    private UserActionService userActionService;

    @RequestMapping("/doAction")
    @GlobalInterceptor(checkLogin = true)
    @RecordUserMessage(messageType = MessageTypeEnum.LIKE)
    public ResponseVO doAction(@NotEmpty String videoId, @NotNull Integer actionType,
                               @Max(2) @Min(1) Integer actionCount, Integer commentId){
        UserAction userAction = new UserAction();
        userAction.setUserId(getTokenUserInfoDto().getUserId());
        userAction.setVideoId(videoId);
        userAction.setActionType(actionType);
        actionCount = actionCount == null ? Constants.ONE : actionCount;
        userAction.setActionAccount(actionCount);
        commentId = commentId == null ? Constants.ZERO : commentId;
        userAction.setCommentId(commentId);
        userActionService.saveAction(userAction);
        return getSuccessResponseVO(null);
    }
}
