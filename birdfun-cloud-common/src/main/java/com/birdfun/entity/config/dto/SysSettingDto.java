package com.birdfun.entity.config.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.io.Serializable;

/**
 * @author Afish
 * @date 2025/3/25 16:57
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class SysSettingDto implements Serializable {
    private static final long serialVersionUID = -8442721656084899283L;
    private Integer registerCoinCount = 10;
    private Integer preVideoCoinCount = 5;
    private Integer VideoSize = 10;
    private Integer VideoPCount = 10;
    private Integer VideoCount = 10;
    private Integer commentCount = 20;
    private Integer danmuCount = 20;

    public Integer getRegisterCoinCount() {
        return registerCoinCount;
    }

    public void setRegisterCoinCount(Integer registerCoinCount) {
        this.registerCoinCount = registerCoinCount;
    }

    public Integer getPreVideoCoinCount() {
        return preVideoCoinCount;
    }

    public void setPreVideoCoinCount(Integer preVideoCoinCount) {
        this.preVideoCoinCount = preVideoCoinCount;
    }

    public Integer getVideoSize() {
        return VideoSize;
    }

    public void setVideoSize(Integer videoSize) {
        VideoSize = videoSize;
    }

    public Integer getVideoPCount() {
        return VideoPCount;
    }

    public void setVideoPCount(Integer videoPCount) {
        VideoPCount = videoPCount;
    }

    public Integer getVideoCount() {
        return VideoCount;
    }

    public void setVideoCount(Integer videoCount) {
        VideoCount = videoCount;
    }

    public Integer getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(Integer commentCount) {
        this.commentCount = commentCount;
    }

    public Integer getDanmuCount() {
        return danmuCount;
    }

    public void setDanmuCount(Integer danmuCount) {
        this.danmuCount = danmuCount;
    }
}
