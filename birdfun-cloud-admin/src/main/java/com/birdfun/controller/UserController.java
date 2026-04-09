package com.birdfun.controller;

import com.birdfun.api.consumer.WebClient;
import com.birdfun.entity.query.UserInfoQuery;
import com.birdfun.entity.vo.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

/**
 * @author Afish
 * @date 2025/3/26 19:22
 */
@RestController
@RequestMapping("/user")
@Validated
@Slf4j
public class UserController extends ABaseController{
    @Resource
    private WebClient webClient;

    @RequestMapping("/loadUser")
    public ResponseVO loadUser (UserInfoQuery userInfoQuery) {
        return getSuccessResponseVO(webClient.loadUser(userInfoQuery));
    }

    @RequestMapping("/changeStatus")
    public void changeStatus (String userId, Integer status) {
        webClient.changeStatus(userId, status);
    }
}
