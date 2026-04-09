package com.birdfun.entity.config.dto;

/**
 * @author Afish
 * @date 2025/4/14 21:49
 */
public class CountInfoDto {
    private Integer playCount;
    private Integer likeCount;

    public Integer getPlayCount() {
        return playCount;
    }

    public void setPlayCount(Integer playCount) {
        this.playCount = playCount;
    }

    public Integer getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(Integer likeCount) {
        this.likeCount = likeCount;
    }
}
