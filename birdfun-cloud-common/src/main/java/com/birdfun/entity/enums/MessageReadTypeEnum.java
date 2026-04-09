package com.birdfun.entity.enums;

/**
 * @author Afish
 * @date 2025/4/13 15:58
 */
public enum MessageReadTypeEnum {
    NO_READ(0, "未读"),
    READ(1, "已读");
    private Integer status;
    private String desc;
    MessageReadTypeEnum(Integer status, String desc) {
        this.status = status;
        this.desc = desc;
    }

    public Integer getStatus() {
        return status;
    }

    public String getDesc() {
        return desc;
    }
    public static MessageReadTypeEnum getByStatus(Integer status) {
        for (MessageReadTypeEnum statusEnum : MessageReadTypeEnum.values()) {
            if (statusEnum.getStatus().equals(status)) {
                return statusEnum;
            }
        }
        return null;
    }
}
