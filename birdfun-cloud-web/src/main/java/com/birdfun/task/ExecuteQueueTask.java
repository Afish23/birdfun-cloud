package com.birdfun.task;

import com.birdfun.component.EsSearchComponent;
import com.birdfun.component.RedisComponent;
import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.dto.VideoPlayInfoDto;
import com.birdfun.entity.enums.SearchOrderTypeEnum;
import com.birdfun.service.VideoInfoService;
import com.birdfun.service.VideoPlayHistoryService;
import com.birdfun.utils.StringTools;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * @author Afish
 * @date 2025/3/28 16:31
 */
@Component
@Slf4j
public class ExecuteQueueTask {
    private ExecutorService executorService = Executors.newFixedThreadPool(Constants.TWO);

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private VideoInfoService videoInfoService;
    @Resource
    private EsSearchComponent esSearchComponent;
    @Resource
    private VideoPlayHistoryService videoPlayHistoryService;

    @PostConstruct
    public void consumeVideoPlayQueue() {
        executorService.execute(() -> {
            while (true) {
                try {
                    VideoPlayInfoDto videoPlayInfoDto = redisComponent.getVideoPlayFromVideoPlayQueue();
                    if (videoPlayInfoDto == null) {
                        Thread.sleep(1500);
                        continue;
                    }
                    //更新播放数
                    videoInfoService.addReadCount(videoPlayInfoDto.getVideoId());
                    if (!StringTools.isEmpty(videoPlayInfoDto.getUserId())){
                        videoPlayHistoryService.saveHistory(videoPlayInfoDto.getUserId(), videoPlayInfoDto.getVideoId(), videoPlayInfoDto.getFileIndex());
                    }
                    //按天记录视频播放
                    redisComponent.recordVideoPlayCount(videoPlayInfoDto.getVideoId());
                    //更新es播放数
                    esSearchComponent.updateDocCount(videoPlayInfoDto.getVideoId(), SearchOrderTypeEnum.VIDEO_PLAY.getField(), 1);
                }catch (Exception e) {
                    log.error("获取视频播放文件队列信息失败", e);
                }
            }
        });
    }

}
