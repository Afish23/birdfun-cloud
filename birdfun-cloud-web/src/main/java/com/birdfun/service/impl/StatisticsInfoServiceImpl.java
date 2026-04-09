package com.birdfun.service.impl;

import com.birdfun.component.RedisComponent;
import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.enums.PageSize;
import com.birdfun.entity.enums.StatisticsTypeEnum;
import com.birdfun.entity.enums.UserActionTypeEnum;
import com.birdfun.entity.po.StatisticsInfo;
import com.birdfun.entity.po.VideoInfo;
import com.birdfun.entity.query.SimplePage;
import com.birdfun.entity.query.StatisticsInfoQuery;
import com.birdfun.entity.query.UserInfoQuery;
import com.birdfun.entity.query.VideoInfoQuery;
import com.birdfun.entity.vo.PaginationResultVO;
import com.birdfun.mappers.StatisticsInfoMapper;
import com.birdfun.mappers.UserFocusMapper;
import com.birdfun.mappers.VideoInfoMapper;
import com.birdfun.service.StatisticsInfoService;
import com.birdfun.utils.DateUtil;
import com.birdfun.utils.StringTools;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * 视频统计 业务接口实现
 */
@Service("statisticsInfoService")
public class StatisticsInfoServiceImpl implements StatisticsInfoService {

	@Resource
	private StatisticsInfoMapper<StatisticsInfo, StatisticsInfoQuery> statisticsInfoMapper;

	@Resource
	private RedisComponent redisComponent;
    @Autowired
    private VideoInfoMapper videoInfoMapper;
    @Autowired
    private UserFocusMapper userFocusMapper;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<StatisticsInfo> findListByParam(StatisticsInfoQuery param) {
		return this.statisticsInfoMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(StatisticsInfoQuery param) {
		return this.statisticsInfoMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<StatisticsInfo> findListByPage(StatisticsInfoQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<StatisticsInfo> list = this.findListByParam(param);
		PaginationResultVO<StatisticsInfo> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(StatisticsInfo bean) {
		return this.statisticsInfoMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<StatisticsInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.statisticsInfoMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<StatisticsInfo> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.statisticsInfoMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(StatisticsInfo bean, StatisticsInfoQuery param) {
		StringTools.checkParam(param);
		return this.statisticsInfoMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(StatisticsInfoQuery param) {
		StringTools.checkParam(param);
		return this.statisticsInfoMapper.deleteByParam(param);
	}

	/**
	 * 根据StatisticsDateAndUserIdAndDataType获取对象
	 */
	@Override
	public StatisticsInfo getStatisticsInfoByStatisticsDateAndUserIdAndDataType(String statisticsDate, String userId, Integer dataType) {
		return this.statisticsInfoMapper.selectByStatisticsDateAndUserIdAndDataType(statisticsDate, userId, dataType);
	}

	/**
	 * 根据StatisticsDateAndUserIdAndDataType修改
	 */
	@Override
	public Integer updateStatisticsInfoByStatisticsDateAndUserIdAndDataType(StatisticsInfo bean, String statisticsDate, String userId, Integer dataType) {
		return this.statisticsInfoMapper.updateByStatisticsDateAndUserIdAndDataType(bean, statisticsDate, userId, dataType);
	}

	/**
	 * 根据StatisticsDateAndUserIdAndDataType删除
	 */
	@Override
	public Integer deleteStatisticsInfoByStatisticsDateAndUserIdAndDataType(String statisticsDate, String userId, Integer dataType) {
		return this.statisticsInfoMapper.deleteByStatisticsDateAndUserIdAndDataType(statisticsDate, userId, dataType);
	}

	@Override
	public void statisticsData() {
		List<StatisticsInfo> statisticsInfoList = new ArrayList<>();

		final String statisticsDate = DateUtil.getYesterday(1);

		//统计播放量
		Map<String, Integer> videoPlayCountMap = redisComponent.getVideoPlayCount(statisticsDate);
		List<String> playVideoKeys = new ArrayList<>(videoPlayCountMap.keySet());
		playVideoKeys = playVideoKeys.stream().map(item->item.substring(item.lastIndexOf(":") + 1)).collect(Collectors.toList());
		VideoInfoQuery videoInfoQuery = new VideoInfoQuery();
		videoInfoQuery.setVideoIdArray(playVideoKeys.toArray(new String[playVideoKeys.size()]));
		List<VideoInfo> videoInfoList = videoInfoMapper.selectList(videoInfoQuery);
		Map<String, Integer> videoCountMap = videoInfoList.stream().collect(Collectors.groupingBy(VideoInfo::getUserId,
				Collectors.summingInt(item->videoPlayCountMap.get(Constants.REDIS_KEY_VIDEO_PLAY_COUNT + statisticsDate + ":" + item.getVideoId()))));
		videoCountMap.forEach((k,v)->{
			StatisticsInfo statisticsInfo = new StatisticsInfo();
			statisticsInfo.setStatisticsDate(statisticsDate);
			statisticsInfo.setUserId(k);
			statisticsInfo.setDataType(StatisticsTypeEnum.PLAY.getType());
			statisticsInfo.setStatisticsCount(v);
			statisticsInfoList.add(statisticsInfo);
		});
		//统计粉丝数
		List<StatisticsInfo> fansDataList = this.statisticsInfoMapper.selectStatisticsFans(statisticsDate);
		for (StatisticsInfo statisticsInfo : fansDataList) {
			statisticsInfo.setStatisticsDate(statisticsDate);
			statisticsInfo.setDataType(StatisticsTypeEnum.FANS.getType());
		}
		statisticsInfoList.addAll(fansDataList);

		//统计评论数
		List<StatisticsInfo> commentDataList = this.statisticsInfoMapper.selectStatisticsComment(statisticsDate);
		for (StatisticsInfo statisticsInfo : commentDataList) {
			statisticsInfo.setStatisticsDate(statisticsDate);
			statisticsInfo.setDataType(StatisticsTypeEnum.COMMENT.getType());
		}
		statisticsInfoList.addAll(commentDataList);

		//统计弹幕，点赞，收藏，评论数
		List<StatisticsInfo> statisticsOthers = this.statisticsInfoMapper.selectStatisticsInfo(statisticsDate, new Integer[]{
				UserActionTypeEnum.VIDEO_LIKE.getType(), UserActionTypeEnum.VIDEO_COIN.getType(),
				UserActionTypeEnum.VIDEO_COMMENT.getType(), UserActionTypeEnum.VIDEO_DANMU.getType(),
		});
		for (StatisticsInfo statisticsInfo : statisticsOthers) {
			statisticsInfo.setStatisticsDate(statisticsDate);
			if (UserActionTypeEnum.VIDEO_LIKE.getType().equals(statisticsInfo.getDataType())) {
				statisticsInfo.setDataType(StatisticsTypeEnum.LIKE.getType());
			}else if (UserActionTypeEnum.VIDEO_COIN.getType().equals(statisticsInfo.getDataType())) {
				statisticsInfo.setDataType(StatisticsTypeEnum.COIN.getType());
			}else if (UserActionTypeEnum.VIDEO_COMMENT.getType().equals(statisticsInfo.getDataType())) {
				statisticsInfo.setDataType(StatisticsTypeEnum.COMMENT.getType());
			}else if (UserActionTypeEnum.VIDEO_DANMU.getType().equals(statisticsInfo.getDataType())) {
				statisticsInfo.setDataType(StatisticsTypeEnum.DANMU.getType());
			}
		}

		statisticsInfoList.addAll(statisticsOthers);
		this.statisticsInfoMapper.insertOrUpdateBatch(statisticsInfoList);
	}

	@Override
	public Map<String, Integer> getStatisticsInfoActualTime(String userId) {
		Map<String, Integer> result = statisticsInfoMapper.selectTotalCountInfo(userId);
		if (!StringTools.isEmpty(userId)) {
			result.put("userCount", userFocusMapper.selectFansCount(userId));
		}else {
			result.put("userCount", userFocusMapper.selectCount(new UserInfoQuery()));
		}
		return result;
	}

	@Override
	public List<StatisticsInfo> findListTotalInfoByParam(StatisticsInfoQuery query) {
		return this.statisticsInfoMapper.selectListTotalInfoByParam(query);
	}

	@Override
	public List<StatisticsInfo> findUserCountTotalInfoByParam(StatisticsInfoQuery query) {
		return this.statisticsInfoMapper.selectUserCountTotalInfoByParam(query);
	}
}