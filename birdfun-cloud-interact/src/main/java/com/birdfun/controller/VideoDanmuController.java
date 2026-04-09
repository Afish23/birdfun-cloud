package com.birdfun.controller;

import com.birdfun.api.consumer.VideoClient;
import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.po.VideoDanmu;
import com.birdfun.entity.po.VideoInfo;
import com.birdfun.entity.query.VideoDanmuQuery;
import com.birdfun.entity.vo.ResponseVO;
import com.birdfun.service.VideoDanmuService;
import com.birdfun.annotation.GlobalInterceptor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.Date;

/**
 * 视频弹幕 Controller
 */
@RestController("videoDanmuController")
@RequestMapping("/danmu")
public class VideoDanmuController extends ABaseController{

	@Resource
	private VideoDanmuService videoDanmuService;

	@Resource
	private VideoClient videoClient;

	@RequestMapping("/postDanmu")
	@GlobalInterceptor(checkLogin = true)
	public ResponseVO postDanmu(@NotEmpty String videoId, @NotEmpty String fileId,
								@NotEmpty @Size(max = 200) String text, @NotNull Integer mode,
								@NotEmpty String color, @NotNull Integer time) {
		VideoDanmu videoDanmu = new VideoDanmu();
		videoDanmu.setVideoId(videoId);
		videoDanmu.setFileId(fileId);
		videoDanmu.setTime(time);
		videoDanmu.setMode(mode);
		videoDanmu.setColor(color);
		videoDanmu.setText(text);
		videoDanmu.setUserId(getTokenUserInfoDto().getUserId());
		videoDanmu.setPostTime(new Date());

		videoDanmuService.saveVideoDanmu(videoDanmu);
		return getSuccessResponseVO(null);
	}

	@RequestMapping("/loadDanmu")
	public ResponseVO loadDanmu(@NotEmpty String fileId, @NotEmpty String videoId) {
		VideoInfo videoInfo = videoClient.getVideoInfoByVideoId(videoId);
		if (videoInfo.getInteraction() != null && videoInfo.getInteraction().contains(Constants.ONE.toString())) {
			return getSuccessResponseVO(new ArrayList<>());
		}
		VideoDanmuQuery videoDanmuQuery = new VideoDanmuQuery();
		videoDanmuQuery.setFileId(fileId);
		videoDanmuQuery.setOrderBy("danmu_id asc");

		return getSuccessResponseVO(videoDanmuService.findListByParam(videoDanmuQuery));
	}
}