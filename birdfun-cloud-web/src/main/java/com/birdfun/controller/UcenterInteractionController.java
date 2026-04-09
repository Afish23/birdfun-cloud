package com.birdfun.controller;

import com.birdfun.entity.dto.TokenUserInfoDto;
import com.birdfun.entity.po.VideoInfo;
import com.birdfun.entity.query.VideoInfoQuery;
import com.birdfun.entity.vo.ResponseVO;
import com.birdfun.service.VideoInfoService;
import com.birdfun.annotation.GlobalInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author Afish
 * @date 2025/3/26 19:22
 */
@RestController
@RequestMapping("/ucenter")
@Validated
@Slf4j
public class UcenterInteractionController extends ABaseController{
    @Resource
    private VideoInfoService videoInfoService;

    @RequestMapping("/loadAllVideo")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO loadAllVideo () {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
        videoInfoQuery.setUserId(tokenUserInfoDto.getUserId());
        videoInfoQuery.setOrderBy("create_time desc");
        List<VideoInfo> videoInfoList = videoInfoService.findListByParam(videoInfoQuery);

        return getSuccessResponseVO(videoInfoList);
    }

}
