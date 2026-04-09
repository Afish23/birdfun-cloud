package com.birdfun.api.provider;

import com.birdfun.entity.constants.Constants;

import com.birdfun.entity.query.VideoCommentQuery;
import com.birdfun.entity.query.VideoDanmuQuery;
import com.birdfun.entity.vo.PaginationResultVO;
import com.birdfun.service.VideoDanmuService;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;


/**
 * @author Afish
 * @date 2025/5/3 11:45
 */
@RestController
@RequestMapping(Constants.INNER_API_PREFIX + "/danmu")
public class VideoDanmuApi {

    @Resource
    private VideoDanmuService videoDanmuService;

    @RequestMapping("/admin/loadDanmu")
    public PaginationResultVO loadDanmu (Integer pageNo, String videoNameFuzzy) {
        VideoDanmuQuery videoDanmuQuery = new VideoDanmuQuery();
        videoDanmuQuery.setOrderBy("danmu_id desc");
        videoDanmuQuery.setPageNo(pageNo);
        videoDanmuQuery.setQueryVideoInfo(true);
        videoDanmuQuery.setVideoNameFuzzy(videoNameFuzzy);
        PaginationResultVO resultVO = videoDanmuService.findListByPage(videoDanmuQuery);
        return resultVO;
    }

    @RequestMapping("/admin/delDanmu")
    public void delDanmu (@NotNull Integer danmuId) {
        videoDanmuService.deleteDanmu(null, danmuId);
    }

    @RequestMapping("/delDanmuByVideoId")
    public void delDanmuByVideoId (@NotEmpty String videoId) {
        VideoDanmuQuery videoDanmuQuery = new VideoDanmuQuery();
        videoDanmuQuery.setVideoId(videoId);
        videoDanmuService.deleteByParam(videoDanmuQuery);
    }
}
