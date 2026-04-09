package com.birdfun.api.consumer;

import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.po.StatisticsInfo;
import com.birdfun.entity.po.VideoInfoFilePost;
import com.birdfun.entity.query.UserInfoQuery;
import com.birdfun.entity.query.VideoInfoPostQuery;
import com.birdfun.entity.query.VideoInfoQuery;
import com.birdfun.entity.vo.PaginationResultVO;
import com.birdfun.entity.vo.ResponseVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @author Afish
 * @date 2025/5/6 09:56
 */
@FeignClient(name = Constants.SERVER_NAME_WEB)
public interface WebClient {

    @RequestMapping(Constants.INNER_API_PREFIX + "/statistics/admin/getActualTimeStatisticsInfo")
    Map<String, Object> getActualTimeStatisticsInfo();

    @RequestMapping(Constants.INNER_API_PREFIX + "/statistics/admin/getWeekStatisticsInfo")
    List<StatisticsInfo> getWeekStatisticsInfo(@RequestParam Integer dataType);

    @RequestMapping(Constants.INNER_API_PREFIX + "/video/admin/loadVideoList")
    PaginationResultVO loadVideoList(@RequestBody VideoInfoPostQuery videoInfoPostQuery);

    @RequestMapping(Constants.INNER_API_PREFIX + "/video/admin/auditVideo")
    void auditVideo(@RequestParam  String videoId, @RequestParam Integer status, @RequestParam String reason);

    @RequestMapping(Constants.INNER_API_PREFIX + "/video/admin/recommendVideo")
    void recommendVideo(@RequestParam  String videoId);

    @RequestMapping(Constants.INNER_API_PREFIX + "/video/admin/loadVideoPList")
    List<VideoInfoFilePost> loadVideoPList(@RequestParam  String videoId);

    @RequestMapping(Constants.INNER_API_PREFIX + "/video/admin/deleteVideo")
    void deleteVideo(@RequestParam  String videoId);

    @RequestMapping(Constants.INNER_API_PREFIX + "/user/loadUser")
    PaginationResultVO loadUser (@RequestParam UserInfoQuery userInfoQuery);

    @RequestMapping(Constants.INNER_API_PREFIX + "/user/changeStatus")
    void changeStatus (@RequestParam String userId, @RequestParam Integer status);

    @RequestMapping(Constants.INNER_API_PREFIX + "/video/getVideoCount")
    Integer getVideoCount(@RequestBody VideoInfoQuery videoInfoQuery);
}
