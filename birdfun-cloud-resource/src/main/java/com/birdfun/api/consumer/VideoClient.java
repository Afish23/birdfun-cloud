package com.birdfun.api.consumer;

import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.po.VideoInfoFile;
import com.birdfun.entity.po.VideoInfoFilePost;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @author Afish
 * @date 2025/5/4 11:03
 */
@FeignClient(name = Constants.SERVER_NAME_WEB)
public interface VideoClient {

    @RequestMapping(Constants.INNER_API_PREFIX + "/video/getVideoInfoFileByFileId")
    VideoInfoFile getVideoInfoFileByFileId(@RequestParam String fileId);

    @RequestMapping(Constants.INNER_API_PREFIX + "/video/transferVideoFile4Db")
    VideoInfoFile transferVideoFile4Db(@RequestParam String videoId,
                                       @RequestParam String uploadId,
                                       @RequestParam String userId,
                                       @RequestBody VideoInfoFilePost videoInfoFilePost);
}
