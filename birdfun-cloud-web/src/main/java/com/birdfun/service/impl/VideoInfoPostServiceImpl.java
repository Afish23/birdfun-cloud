package com.birdfun.service.impl;

import com.birdfun.component.EsSearchComponent;
import com.birdfun.component.RedisComponent;
import com.birdfun.entity.config.AppConfig;
import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.dto.SysSettingDto;
import com.birdfun.entity.enums.*;
import com.birdfun.entity.po.*;
import com.birdfun.entity.query.*;
import com.birdfun.entity.vo.PaginationResultVO;
import com.birdfun.exception.BusinessException;
import com.birdfun.mappers.*;
import com.birdfun.service.VideoInfoPostService;
import com.birdfun.utils.CopyTools;
import com.birdfun.utils.FFmpegUtils;
import com.birdfun.utils.StringTools;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;


/**
 * 视频信息 业务接口实现
 */
@Slf4j
@Service("videoInfoPostService")
public class VideoInfoPostServiceImpl implements VideoInfoPostService {

	@Resource
	private VideoInfoPostMapper<VideoInfoPost, VideoInfoPostQuery> videoInfoPostMapper;

	@Resource
	private VideoInfoMapper<VideoInfo, VideoInfoQuery> videoInfoMapper;

	@Resource
	private VideoInfoFilePostMapper<VideoInfoFilePost, VideoInfoFilePostQuery> videoInfoFilePostMapper;

	@Resource
	private VideoInfoFileMapper<VideoInfoFile, VideoInfoFileQuery> videoInfoFileMapper;

	@Resource
	private RedisComponent redisComponent;

	@Resource
	private AppConfig appConfig;

	@Resource
	private FFmpegUtils ffmpegUtils;

	@Resource
	private EsSearchComponent esSearchComponent;
    @Resource
	private UserInfoMapper<UserInfo, UserInfoQuery> userInfoMapper;

	/**
	 * 根据条件查询列表
	 */
	@Override
	public List<VideoInfoPost> findListByParam(VideoInfoPostQuery param) {
		return this.videoInfoPostMapper.selectList(param);
	}

	/**
	 * 根据条件查询列表
	 */
	@Override
	public Integer findCountByParam(VideoInfoPostQuery param) {
		return this.videoInfoPostMapper.selectCount(param);
	}

	/**
	 * 分页查询方法
	 */
	@Override
	public PaginationResultVO<VideoInfoPost> findListByPage(VideoInfoPostQuery param) {
		int count = this.findCountByParam(param);
		int pageSize = param.getPageSize() == null ? PageSize.SIZE15.getSize() : param.getPageSize();

		SimplePage page = new SimplePage(param.getPageNo(), count, pageSize);
		param.setSimplePage(page);
		List<VideoInfoPost> list = this.findListByParam(param);
		PaginationResultVO<VideoInfoPost> result = new PaginationResultVO(count, page.getPageSize(), page.getPageNo(), page.getPageTotal(), list);
		return result;
	}

	/**
	 * 新增
	 */
	@Override
	public Integer add(VideoInfoPost bean) {
		return this.videoInfoPostMapper.insert(bean);
	}

	/**
	 * 批量新增
	 */
	@Override
	public Integer addBatch(List<VideoInfoPost> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoInfoPostMapper.insertBatch(listBean);
	}

	/**
	 * 批量新增或者修改
	 */
	@Override
	public Integer addOrUpdateBatch(List<VideoInfoPost> listBean) {
		if (listBean == null || listBean.isEmpty()) {
			return 0;
		}
		return this.videoInfoPostMapper.insertOrUpdateBatch(listBean);
	}

	/**
	 * 多条件更新
	 */
	@Override
	public Integer updateByParam(VideoInfoPost bean, VideoInfoPostQuery param) {
		StringTools.checkParam(param);
		return this.videoInfoPostMapper.updateByParam(bean, param);
	}

	/**
	 * 多条件删除
	 */
	@Override
	public Integer deleteByParam(VideoInfoPostQuery param) {
		StringTools.checkParam(param);
		return this.videoInfoPostMapper.deleteByParam(param);
	}

	/**
	 * 根据VideoId获取对象
	 */
	@Override
	public VideoInfoPost getVideoInfoPostByVideoId(String videoId) {
		return this.videoInfoPostMapper.selectByVideoId(videoId);
	}

	/**
	 * 根据VideoId修改
	 */
	@Override
	public Integer updateVideoInfoPostByVideoId(VideoInfoPost bean, String videoId) {
		return this.videoInfoPostMapper.updateByVideoId(bean, videoId);
	}

	/**
	 * 根据VideoId删除
	 */
	@Override
	public Integer deleteVideoInfoPostByVideoId(String videoId) {
		return this.videoInfoPostMapper.deleteByVideoId(videoId);
	}

	@Override
	@GlobalTransactional(rollbackFor = Exception.class)
	public void saveVideoInfo(VideoInfoPost videoInfoPost, List<VideoInfoFilePost> uploadFilList) {
		if (uploadFilList.size() > redisComponent.getSysSettingDto().getVideoPCount()) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		if (!StringTools.isEmpty(videoInfoPost.getVideoId())) {
			VideoInfoPost videoInfoPostDb = this.videoInfoPostMapper.selectByVideoId(videoInfoPost.getVideoId());
			if (videoInfoPostDb == null) {
				throw new BusinessException(ResponseCodeEnum.CODE_600);
			}
			if (ArrayUtils.contains(new Integer[]{VideoStatusEnum.STATUS0.getStatus(),
					VideoStatusEnum.STATUS2.getStatus()}, videoInfoPostDb.getStatus())){
				throw new BusinessException(ResponseCodeEnum.CODE_600);
			}
		}
		Date curDate = new Date();
		String videoId = videoInfoPost.getVideoId();
		List<VideoInfoFilePost> deleteFileList = new ArrayList<>();
		List<VideoInfoFilePost> addFileList = uploadFilList;
		if (StringTools.isEmpty(videoId)) {
			videoId = StringTools.getRandomString(Constants.LENGTH_TEN);
			videoInfoPost.setVideoId(videoId);
			videoInfoPost.setCreateTime(curDate);
			videoInfoPost.setLastUpdateTime(curDate);
			videoInfoPost.setStatus(VideoStatusEnum.STATUS0.getStatus());
			this.videoInfoPostMapper.insert(videoInfoPost);
		}else {
			VideoInfoFilePostQuery fileQuery = new VideoInfoFilePostQuery();
			fileQuery.setVideoId(videoId);
			fileQuery.setUserId(videoInfoPost.getUserId());
			List<VideoInfoFilePost> dbInfoFileList = this.videoInfoFilePostMapper.selectList(fileQuery);
			Map<String, VideoInfoFilePost> uploadFileMap = uploadFilList.stream().collect(Collectors.
					toMap(item->item.getUploadId(), Function.identity(),
							(data1, data2)->data2));
			Boolean updateFileName = false;
			for (VideoInfoFilePost fileInfo : dbInfoFileList) {
				VideoInfoFilePost updateFile = uploadFileMap.get(fileInfo.getUploadId());
				if (updateFile == null) {
					deleteFileList.add(fileInfo);
				}else if (!updateFile.getFileName().equals(fileInfo.getFileName())) {
					updateFileName = true;
				}
			}
			addFileList = uploadFilList.stream().filter(item->item.getFileId() == null).collect(Collectors.toList());
			videoInfoPost.setLastUpdateTime(curDate);

			Boolean changeVideoInfo = this.changeVideoInfo(videoInfoPost);
			if (addFileList != null && !addFileList.isEmpty()) {
				videoInfoPost.setStatus(VideoStatusEnum.STATUS0.getStatus());
			} else if (changeVideoInfo || updateFileName) {
				videoInfoPost.setStatus(VideoStatusEnum.STATUS2.getStatus());
			}
			this.videoInfoPostMapper.updateByVideoId(videoInfoPost, videoInfoPost.getVideoId());
		}
		if (!deleteFileList.isEmpty()) {
			List<String> delFileList = deleteFileList.stream().map(item->item.getFileId()).collect(Collectors.toList());
			this.videoInfoFilePostMapper.deleteBatchByFileId(delFileList, videoInfoPost.getUserId());

			List<String> delFilePathList = deleteFileList.stream().map(item->item.getFilePath()).collect(Collectors.toList());
			redisComponent.addFile2DelQueue(videoId, delFilePathList);
		}
		Integer index = 1;
		for (VideoInfoFilePost videoInfoFile : uploadFilList) {
			videoInfoFile.setFileIndex(index++);
			videoInfoFile.setVideoId(videoId);
			videoInfoFile.setUserId(videoInfoPost.getUserId());
			if (videoInfoFile.getFileId() == null) {
				videoInfoFile.setFileId(StringTools.getRandomString(Constants.LENGTH_TWENTY));
				videoInfoFile.setUpdateType(VideoFileUpdateTypeEnum.UPDATE.getStatus());
				videoInfoFile.setTranferResult(VideoFileTransferResultEnum.TRANSFER.getStatus());
			}
		}
		this.videoInfoFilePostMapper.insertOrUpdateBatch(uploadFilList);
		if (addFileList != null && !addFileList.isEmpty()){
			for (VideoInfoFilePost file : addFileList) {
				file.setUserId(videoInfoPost.getUserId());
				file.setVideoId(videoId);
			}
			redisComponent.addFile2TransferQueue(addFileList);
		}
	}

	@Override
	@GlobalTransactional(rollbackFor = Exception.class)
	public void auditVideo(String videoId, Integer status, String reason) {
		VideoStatusEnum videoStatusEnum = VideoStatusEnum.getByStatus(status);
		if (videoStatusEnum == null) {
			throw new BusinessException(ResponseCodeEnum.CODE_600);
		}
		VideoInfoPost videoInfoPost = new VideoInfoPost();
		videoInfoPost.setStatus(status);

		VideoInfoPostQuery videoInfoPostQuery = new VideoInfoPostQuery();
		videoInfoPostQuery.setStatus(VideoStatusEnum.STATUS2.getStatus());
		videoInfoPostQuery.setVideoId(videoId);
		Integer auditCount = this.videoInfoPostMapper.updateByParam(videoInfoPost, videoInfoPostQuery);
		if (auditCount == 0) {
			throw new BusinessException("审核失败，请稍后重试");
		}
		VideoInfoFilePost videoInfoFilePost = new VideoInfoFilePost();
		videoInfoFilePost.setUpdateType(VideoFileUpdateTypeEnum.NO_UPDATE.getStatus());

		VideoInfoFilePostQuery filePostQuery = new VideoInfoFilePostQuery();
		filePostQuery.setVideoId(videoId);
		this.videoInfoFilePostMapper.updateByParam(videoInfoFilePost, filePostQuery);

		if (VideoStatusEnum.STATUS4 == videoStatusEnum) {
			return;
		}
		VideoInfoPost infoPost = this.videoInfoPostMapper.selectByVideoId(videoId);

		VideoInfo dbVideoInfo = this.videoInfoMapper.selectByVideoId(videoId);
		if (dbVideoInfo == null) {
			SysSettingDto sysSettingDto = redisComponent.getSysSettingDto();
			userInfoMapper.updateCoinCountInfo(infoPost.getUserId(), sysSettingDto.getPreVideoCoinCount());
		}

		//更新发布信息到正式表
		VideoInfo videoInfo = CopyTools.copy(infoPost, VideoInfo.class);
		this.videoInfoMapper.insertOrUpdate(videoInfo);

		//更新视频信息到正式表
		VideoInfoFileQuery videoInfoFileQuery = new VideoInfoFileQuery();
		videoInfoFileQuery.setVideoId(videoId);
		this.videoInfoFileMapper.deleteByParam(videoInfoFileQuery);

		VideoInfoFilePostQuery videoInfoFilePostQuery = new VideoInfoFilePostQuery();
		videoInfoFilePostQuery.setVideoId(videoId);
		List<VideoInfoFilePost> videoInfoFilePostList = this.videoInfoFilePostMapper.selectList(videoInfoFilePostQuery);

		List<VideoInfoFile> videoInfoFileList = CopyTools.copyList(videoInfoFilePostList, VideoInfoFile.class);
		this.videoInfoFileMapper.insertBatch(videoInfoFileList);

		/**
		 * 删除文件
		 */
		List<String> filePathList = redisComponent.getDelFileList(videoId);
		if (filePathList != null && !filePathList.isEmpty()) {
			for (String path : filePathList) {
				File file = new File(appConfig.getProjectFolder() + Constants.FILE_FOLDER + path);
				if (file.exists()) {
                    try {
                        FileUtils.deleteDirectory(file);
                    } catch (IOException e) {
                        log.error("删除文件失败", e);
                    }
                }
			}
		}
		redisComponent.cleanDelFileList(videoId);

		esSearchComponent.saveDoc(videoInfo);
	}

	private Boolean changeVideoInfo(VideoInfoPost videoInfoPost) {
		VideoInfoPost dbInfo = this.videoInfoPostMapper.selectByVideoId(videoInfoPost.getVideoId());
		//标题，封面，标签，简介
        return (!videoInfoPost.getVideoName().equals(dbInfo.getVideoName())
                || !videoInfoPost.getVideoCover().equals(dbInfo.getVideoCover())
                || !videoInfoPost.getTags().equals(dbInfo.getTags())
                || !videoInfoPost.getIntroduction().equals(dbInfo.getIntroduction()==null?"":dbInfo.getIntroduction()));
	}

	@Override
	public void transferVideoFile4Db(String videoId, String uploadId, String userId, VideoInfoFilePost videoInfoFilePost) {
		videoInfoFilePostMapper.updateByUploadIdAndUserId(videoInfoFilePost, videoInfoFilePost.getUploadId(), videoInfoFilePost.getUserId());

		VideoInfoFilePostQuery filePostQuery = new VideoInfoFilePostQuery();
		filePostQuery.setVideoId(videoInfoFilePost.getVideoId());
		filePostQuery.setTranferResult(VideoFileTransferResultEnum.FAIL.getStatus());
		Integer failCount = videoInfoFilePostMapper.selectCount(filePostQuery);
		if (failCount > 0) {
			VideoInfoPost videoUpdate = new VideoInfoPost();
			videoUpdate.setStatus(VideoStatusEnum.STATUS1.getStatus());
			videoInfoPostMapper.updateByVideoId(videoUpdate, videoInfoFilePost.getVideoId());
			return;
		}
		filePostQuery.setTranferResult(VideoFileTransferResultEnum.TRANSFER.getStatus());
		Integer transferCount = videoInfoFilePostMapper.selectCount(filePostQuery);
		if (transferCount == 0) {
			Integer duration = videoInfoFilePostMapper.sumDuration(videoInfoFilePost.getVideoId());
			VideoInfoPost videoUpdate = new VideoInfoPost();
			videoUpdate.setStatus(VideoStatusEnum.STATUS2.getStatus());
			videoUpdate.setDuration(duration);
			videoInfoPostMapper.updateByVideoId(videoUpdate, videoInfoFilePost.getVideoId());
		}
	}
}