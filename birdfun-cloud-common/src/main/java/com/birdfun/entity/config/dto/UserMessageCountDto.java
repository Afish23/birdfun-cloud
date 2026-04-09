package com.birdfun.entity.config.dto;

/**
 * @author Afish
 * @date 2025/4/13 16:17
 */
public class UserMessageCountDto {
    public Integer messageType;
    public Integer messageCount;

    public Integer getMessageType() {
        return messageType;
    }

    public void setMessageType(Integer messageType) {
        this.messageType = messageType;
    }

    public Integer getMessageCount() {
        return messageCount;
    }

    public void setMessageCount(Integer messageCount) {
        this.messageCount = messageCount;
    }
}
