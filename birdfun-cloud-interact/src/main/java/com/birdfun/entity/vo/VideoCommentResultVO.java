package com.birdfun.entity.vo;

import com.birdfun.entity.po.UserAction;
import com.birdfun.entity.po.VideoComment;

import java.util.List;

/**
 * @author Afish
 * @date 2025/4/3 17:38
 */
public class VideoCommentResultVO {
    private PaginationResultVO<VideoComment> commentData;
    private List<UserAction> userActionList;

    public PaginationResultVO<VideoComment> getCommentData() {
        return commentData;
    }

    public void setCommentData(PaginationResultVO<VideoComment> commentData) {
        this.commentData = commentData;
    }

    public List<UserAction> getUserActionList() {
        return userActionList;
    }

    public void setUserActionList(List<UserAction> userActionList) {
        this.userActionList = userActionList;
    }
}
