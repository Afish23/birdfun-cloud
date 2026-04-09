package com.birdfun.controller;

import com.birdfun.entity.dto.TokenUserInfoDto;
import com.birdfun.entity.query.VideoPlayHistoryQuery;
import com.birdfun.entity.vo.ResponseVO;
import com.birdfun.service.VideoPlayHistoryService;
import com.birdfun.annotation.GlobalInterceptor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;

@RestController
@RequestMapping("/history")
public class VideoPlayHistoryController extends ABaseController{

	@Resource
	private VideoPlayHistoryService videoPlayHistoryService;

	@RequestMapping("/loadHistory")
	@GlobalInterceptor(checkLogin = true)
	public ResponseVO loadHistory(Integer pageNo) {
		TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
		VideoPlayHistoryQuery historyQuery = new VideoPlayHistoryQuery();
		historyQuery.setUserId(tokenUserInfoDto.getUserId());
		historyQuery.setOrderBy("last_update_time desc");
		historyQuery.setPageNo(pageNo);
		historyQuery.setQueryVideoDetail(true);
		return getSuccessResponseVO(videoPlayHistoryService.findListByPage(historyQuery));
	}

	@RequestMapping("/cleanHistory")
	@GlobalInterceptor(checkLogin = true)
	public ResponseVO cleanHistory() {
		TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
		VideoPlayHistoryQuery historyQuery = new VideoPlayHistoryQuery();
		historyQuery.setUserId(tokenUserInfoDto.getUserId());
		videoPlayHistoryService.deleteByParam(historyQuery);
		return getSuccessResponseVO(null);
	}

	@RequestMapping("/delHistory")
	@GlobalInterceptor(checkLogin = true)
	public ResponseVO delHistory(@NotEmpty String videoId) {
		TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
		videoPlayHistoryService.deleteVideoPlayHistoryByUserIdAndVideoId(tokenUserInfoDto.getUserId(), videoId);
		return getSuccessResponseVO(null);
	}
}