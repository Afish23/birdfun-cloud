package com.birdfun.task;

import com.birdfun.component.RedisComponent;
import com.birdfun.component.TransferFileComponent;
import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.po.VideoInfoFilePost;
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
    private TransferFileComponent transferFileComponent;

    @PostConstruct
    public void consumeTransferFileQueue() {
        executorService.execute(() -> {
           while (true) {
               try {
                   VideoInfoFilePost videoInfoFile = redisComponent.getFileFromTransferQueue();
                   if (videoInfoFile == null) {
                       Thread.sleep(1500);
                       continue;
                   }
                   transferFileComponent.transferVideoFile(videoInfoFile);
               }catch (Exception e) {
                   log.error("获取转码文件队列信息失败", e);
               }
           }
        });
    }
}
