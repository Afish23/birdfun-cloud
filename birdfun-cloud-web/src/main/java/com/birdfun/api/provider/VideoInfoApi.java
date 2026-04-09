package com.birdfun.api.provider;

import com.birdfun.annotation.RecordUserMessage;
import com.birdfun.component.EsSearchComponent;
import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.enums.MessageTypeEnum;
import com.birdfun.entity.enums.SearchOrderTypeEnum;
import com.birdfun.entity.po.VideoInfo;
import com.birdfun.entity.po.VideoInfoFile;
import com.birdfun.entity.po.VideoInfoFilePost;
import com.birdfun.entity.po.VideoInfoPost;
import com.birdfun.entity.query.VideoInfoFilePostQuery;
import com.birdfun.entity.query.VideoInfoPostQuery;
import com.birdfun.entity.query.VideoInfoQuery;
import com.birdfun.entity.vo.PaginationResultVO;
import com.birdfun.entity.vo.ResponseVO;
import com.birdfun.service.VideoInfoFilePostService;
import com.birdfun.service.VideoInfoFileService;
import com.birdfun.service.VideoInfoPostService;
import com.birdfun.service.VideoInfoService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author Afish
 * @date 2025/5/4 11:41
 */
@RestController
@RequestMapping(Constants.INNER_API_PREFIX + "/video")
@Validated
public class VideoInfoApi {
    @Resource
    private VideoInfoService videoInfoService;

    @Resource
    private VideoInfoFileService videoInfoFileService;

    @Resource
    private VideoInfoPostService videoInfoPostService;

    @Resource
    private EsSearchComponent esSearchComponent;

    @Resource
    private VideoInfoFilePostService videoInfoFilePostService;


    @RequestMapping("/getVideoInfoFileByFileId")
    public VideoInfoFile getVideoInfo(@NotEmpty String fileId) {
        return videoInfoFileService.getVideoInfoFileByFileId(fileId);
    }

    @RequestMapping("/getVideoInfoByVideoId")
    public VideoInfo getVideoInfoByVideoId(@NotEmpty String videoId) {
        return videoInfoService.getVideoInfoByVideoId(videoId);
    }

    @RequestMapping("/updateCountInfo")
    public void updateCountInfo(String videoId, String fileId, Integer changeCount) {
        videoInfoService.updateCountInfo(videoId, fileId, changeCount);
    }

    @RequestMapping("/getVideoInfoPostByVideoId")
    public VideoInfoPost getVideoInfoPostByVideoId(@NotEmpty String videoId) {
        return videoInfoPostService.getVideoInfoPostByVideoId(videoId);
    }

    @RequestMapping("/updateDocCount")
    public void updateDocCount(String videoId, SearchOrderTypeEnum searchOrderTypeEnum, Integer changeCount) {
        esSearchComponent.updateDocCount(videoId, searchOrderTypeEnum.getField(), changeCount);
    }

    @RequestMapping("/admin/loadVideoList")
    public PaginationResultVO loadVideoList (VideoInfoPostQuery videoInfoPostQuery) {
        videoInfoPostQuery.setOrderBy("v.last_update_time desc");
        videoInfoPostQuery.setQueryCountInfo(true);
        videoInfoPostQuery.setQueryUserInfo(true);

        PaginationResultVO resultVO = videoInfoPostService.findListByPage(videoInfoPostQuery);
        return resultVO;
    }

    @RequestMapping("/admin/auditVideo")
    @RecordUserMessage(messageType = MessageTypeEnum.SYS)
    public void auditVideo (@NotEmpty String videoId, @NotNull Integer status, String reason) {
        videoInfoPostService.auditVideo(videoId, status, reason);
    }

    @RequestMapping("/admin/recommendVideo")
    public void recommendVideo (@NotEmpty String videoId) {
        videoInfoService.recommendVideo(videoId);
    }

    @RequestMapping("/admin/loadVideoPList")
    public List<VideoInfoFilePost> loadVideoPList (@NotEmpty String videoId) {
        VideoInfoFilePostQuery postQuery = new VideoInfoFilePostQuery();
        postQuery.setOrderBy("file_index asc");
        postQuery.setVideoId(videoId);
        List<VideoInfoFilePost> videoInfoFilePostList = videoInfoFilePostService.findListByParam(postQuery);
        return videoInfoFilePostList;
    }

    @RequestMapping("/admin/deleteVideo")
    public void deleteVideo (@NotEmpty String videoId) {
        videoInfoService.deleteVideo(videoId, null);
    }

    @RequestMapping("/getVideoCount")
    public Integer getVideoCount (@RequestBody VideoInfoQuery videoInfoQuery) {
        return videoInfoService.findCountByParam(videoInfoQuery);
    }

    @RequestMapping("/transferVideoFile4Db")
    public void transferVideoFile4Db (@RequestParam String videoId,
                                      @RequestParam String uploadId,
                                      @RequestParam String userId,
                                      @RequestBody VideoInfoFilePost uploadFilePost) {
        videoInfoPostService.transferVideoFile4Db(videoId, uploadId, userId, uploadFilePost);
    }
}
