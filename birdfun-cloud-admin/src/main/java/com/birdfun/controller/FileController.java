package com.birdfun.controller;

import com.birdfun.api.consumer.ResourceClient;
import com.birdfun.entity.vo.ResponseVO;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;

/**
 * @author Afish
 * @date 2025/3/24 11:59
 */
@RestController
@RequestMapping("/file")
@Validated
@Slf4j
public class FileController extends ABaseController{
    @Resource
    private ResourceClient resourceClient;

    //TODO 改为阿里云OSS
    @RequestMapping("/uploadImage")
    public ResponseVO uploadImage(@NotNull MultipartFile file, @NotNull boolean createThumbnail){
        return getSuccessResponseVO(resourceClient.uploadImage(file, createThumbnail));
    }

    @RequestMapping("/getResource")
    public void getResource(HttpServletResponse servletResponse, @NotNull String sourceName) {
        convertFileResponse2Stream(servletResponse, resourceClient.getResource(sourceName));
    }

    @RequestMapping("/videoResource/{fileId}")
    public void getVideoResource(HttpServletResponse servletResponse, @PathVariable @NotNull String fileId) {
        convertFileResponse2Stream(servletResponse, resourceClient.videoResource(fileId));
    }

    @RequestMapping("/videoResource/{fileId}/{ts}")
    public void getVideoResourceTs(HttpServletResponse servletResponse, @PathVariable @NotNull String fileId, @PathVariable @NotNull String ts) {
        convertFileResponse2Stream(servletResponse, resourceClient.getVideoResourceTs(fileId, ts));
    }
}
