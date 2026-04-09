package com.birdfun.entity.enums;

/**
 * @author Afish
 * @date 2025/4/1 20:24
 */
public enum UserActionTypeEnum {
    COMMENT_LIKE(0,"like_count","评论喜欢点赞"),
    COMMENT_HATE(1,"hate_count","评论讨厌"),
    VIDEO_LIKE(2,"like_count","视频点赞"),
    VIDEO_COLLECT(3,"collect_count","视频收藏"),
    VIDEO_COIN(4,"coin_count","视频投币"),
    VIDEO_COMMENT(5,"comment_count","视频评论数"),
    VIDEO_DANMU(6,"danmu_count","视频弹幕数"),
    VIDEO_PLAY(7,"play_count","视频播放数");

    private Integer type;
    private String field;
    private String desc;
    UserActionTypeEnum(Integer type, String field, String desc) {
        this.type = type;
        this.field = field;
        this.desc = desc;
    }
    public static UserActionTypeEnum getByType(Integer type) {
        for (UserActionTypeEnum item : UserActionTypeEnum.values()) {
            if (item.getType().equals(type)) {
                return item;
            }
        }
        return null;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }
}
