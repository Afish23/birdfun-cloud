package com.birdfun.task;

import com.birdfun.service.StatisticsInfoService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @author Afish
 * @date 2025/4/15 16:39
 */
@Component
public class SysTask {
    @Resource
    private StatisticsInfoService statisticsInfoService;

    @Scheduled(cron = "0 0 0 * * ?")
    public void statisticsData(){
        statisticsInfoService.statisticsData();
    }
}
