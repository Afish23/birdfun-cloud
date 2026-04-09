package com.birdfun.controller;

import com.birdfun.annotation.RecordUserMessage;
import com.birdfun.api.consumer.WebClient;
import com.birdfun.entity.enums.MessageTypeEnum;
import com.birdfun.entity.po.VideoInfoFilePost;
import com.birdfun.entity.query.VideoInfoFilePostQuery;
import com.birdfun.entity.query.VideoInfoPostQuery;
import com.birdfun.entity.vo.PaginationResultVO;
import com.birdfun.entity.vo.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author Afish
 * @date 2025/3/30 16:18
 */
@RestController
@RequestMapping("/videoInfo")
@Validated
@Slf4j
public class VideoInfoController extends ABaseController{
    @Resource
    private WebClient webClient;

    @RequestMapping("/loadVideoList")
    public ResponseVO loadVideoList (VideoInfoPostQuery videoInfoPostQuery) {
        return getSuccessResponseVO(webClient.loadVideoList(videoInfoPostQuery));
    }

    @RequestMapping("/auditVideo")
    @RecordUserMessage(messageType = MessageTypeEnum.SYS)
    public ResponseVO auditVideo (@NotEmpty String videoId, @NotNull Integer status, String reason) {
        webClient.auditVideo(videoId, status, reason);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/recommendVideo")
    public ResponseVO recommendVideo (@NotEmpty String videoId) {
        webClient.recommendVideo(videoId);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/loadVideoPList")
    public ResponseVO loadVideoPList (@NotEmpty String videoId) {
        return getSuccessResponseVO(webClient.loadVideoPList(videoId));
    }

    @RequestMapping("/deleteVideo")
    public ResponseVO deleteVideo (@NotEmpty String videoId) {
        webClient.deleteVideo(videoId);
        return getSuccessResponseVO(null);
    }
}
