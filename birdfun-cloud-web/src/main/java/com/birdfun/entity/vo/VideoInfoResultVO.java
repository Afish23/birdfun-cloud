package com.birdfun.entity.vo;

import com.birdfun.entity.po.VideoInfo;

import java.util.List;

/**
 * @author Afish
 * @date 2025/3/31 17:24
 */
public class VideoInfoResultVO {
    private VideoInfo videoInfo;

    private List userActionList;

    public List getUserActionList() {
        return userActionList;
    }

    public void setUserActionList(List userActionList) {
        this.userActionList = userActionList;
    }

    public VideoInfoResultVO() {

    }

    public VideoInfoResultVO(VideoInfo videoInfo, List userActionList) {
        this.videoInfo = videoInfo;
        this.userActionList = userActionList;
    }

    public VideoInfo getVideoInfo() {
        return videoInfo;
    }

    public void setVideoInfo(VideoInfo videoInfo) {
        this.videoInfo = videoInfo;
    }
}
