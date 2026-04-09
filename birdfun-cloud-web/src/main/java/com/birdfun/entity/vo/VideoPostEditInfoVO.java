package com.birdfun.entity.vo;

import com.birdfun.entity.po.VideoInfoFilePost;
import com.birdfun.entity.po.VideoInfoPost;

import java.util.List;

/**
 * @author Afish
 * @date 2025/4/8 17:48
 */
public class VideoPostEditInfoVO {
    private VideoInfoPost  videoInfo;
    private List<VideoInfoFilePost> videoInfoFileList;
    public VideoInfoPost getVideoInfo() {return videoInfo;}
    public void setVideoInfo(VideoInfoPost videoInfo) {this.videoInfo = videoInfo;}
    public List<VideoInfoFilePost> getVideoInfoFileList() {
        return videoInfoFileList;
    }
    public void setVideoInfoFileList(List<VideoInfoFilePost> videoInfoFileList) {
        this.videoInfoFileList = videoInfoFileList;
    }
}
