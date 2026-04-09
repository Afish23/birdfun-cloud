package com.birdfun.controller;

import com.birdfun.api.consumer.VideoClient;
import com.birdfun.component.RedisComponent;
import com.birdfun.entity.config.AppConfig;
import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.dto.SysSettingDto;
import com.birdfun.entity.dto.TokenUserInfoDto;
import com.birdfun.entity.dto.UploadingFileDto;
import com.birdfun.entity.dto.VideoPlayInfoDto;
import com.birdfun.entity.enums.DateTimePatternEnum;
import com.birdfun.entity.enums.ResponseCodeEnum;
import com.birdfun.entity.po.VideoInfoFile;
import com.birdfun.entity.vo.ResponseVO;
import com.birdfun.exception.BusinessException;
//import com.birdfun.service.VideoInfoFileService;
import com.birdfun.utils.DateUtil;
import com.birdfun.utils.FFmpegUtils;
import com.birdfun.utils.StringTools;
import com.birdfun.annotation.GlobalInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Date;

/**
 * @author Afish
 * @date 2025/3/24 11:59
 */
@RestController
@Validated
@Slf4j
public class FileController extends ABaseController{
    @Resource
    private AppConfig appConfig;

    @Resource
    private RedisComponent redisComponent;

    @Resource
    private FFmpegUtils ffmpegUtils;

    @Resource
    private VideoClient videoClient;

//    @Resource
//    private VideoInfoFileService videoInfoFileService;

    @RequestMapping("/getResource")
    public void getResource(HttpServletResponse response, @NotNull String sourceName) {
       if (!StringTools.pathIsOk(sourceName)) {
           throw  new BusinessException(ResponseCodeEnum.CODE_600);
       }
       String suffix = StringTools.getFileSuffix(sourceName);
       response.setContentType("image/" + suffix.replace(".", ""));
       response.setHeader("Cache-Control", "max-age=2592000");
       readFile(response, sourceName);
    }

    protected void readFile(HttpServletResponse response, String filePath) {
        File file = new File(appConfig.getProjectFolder() + Constants.FILE_FOLDER + filePath);
        if(!file.exists()){
            return;
        }
        try (OutputStream out = response.getOutputStream(); FileInputStream in = new FileInputStream(file)){
            byte[] byteData = new byte[1024];
            int len = 0;
            while ((len = in.read(byteData)) != -1){
                out.write(byteData, 0, len);
            }
            out.flush();
        }catch (Exception e){
            log.error("读取文件异常", e);
        }
    }

    @RequestMapping("/preUploadVideo")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO preUploadVideo(@NotEmpty String fileName, @NotNull Integer chunks) {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        String uploadId = redisComponent.savePreVideoFileInfo(tokenUserInfoDto.getUserId(), fileName, chunks);
        return getSuccessResponseVO(uploadId);
    }

    @RequestMapping("/uploadVideo")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO uploadVideo(@NotNull MultipartFile chunkFile,
                                  @NotNull Integer chunkIndex,
                                  @NotEmpty String uploadId) throws IOException {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        UploadingFileDto fileDto = redisComponent.getUploadVideoFile(tokenUserInfoDto.getUserId(), uploadId);
        if(fileDto == null){
            throw new BusinessException("文件不存在，请重新上传");
        }
        SysSettingDto sysSettingDto = redisComponent.getSysSettingDto();
        if(fileDto.getFileSize() > sysSettingDto.getVideoSize() * Constants.MB_SIZE){
            throw new BusinessException("文件超过大小限制");
        }

        //判断分片
        if (chunkIndex - 1 > fileDto.getChunkIndex() || chunkIndex > fileDto.getChunks() - 1){
            throw new BusinessException(ResponseCodeEnum.CODE_600);
        }

        String folder = appConfig.getProjectFolder() + Constants.FILE_FOLDER + Constants.FILE_FOLDER_TEMP + fileDto.getFilePath();
        File targetFile = new File(folder + "/" + chunkIndex);
        chunkFile.transferTo(targetFile);
        fileDto.setChunkIndex(chunkIndex);
        fileDto.setFileSize(fileDto.getFileSize() + chunkFile.getSize());
        redisComponent.updateVideoFileInfo(tokenUserInfoDto.getUserId(), fileDto);
        return getSuccessResponseVO(null);
    }

    @RequestMapping("/delUploadVideo")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO delUploadVideo (@NotEmpty String uploadId) throws IOException {
        TokenUserInfoDto tokenUserInfoDto = getTokenUserInfoDto();
        UploadingFileDto fileDto = redisComponent.getUploadVideoFile(tokenUserInfoDto.getUserId(), uploadId);
        if (fileDto == null){
            throw new BusinessException("文件不存在，请重新上传");
        }
        redisComponent.deleteVideoFileInfo(tokenUserInfoDto.getUserId(), uploadId);
        FileUtils.deleteDirectory(new File(appConfig.getProjectFolder() + Constants.FILE_FOLDER + Constants.FILE_FOLDER_TEMP + fileDto.getFilePath()));
        return getSuccessResponseVO(uploadId);
    }

    @RequestMapping("/uploadImage")
    @GlobalInterceptor(checkLogin = true)
    public ResponseVO uploadImage (@NotNull MultipartFile file, @NotNull Boolean createThumbnail) throws IOException {
        return getSuccessResponseVO(uploadImageInner(file, createThumbnail));
    }

    public String uploadImageInner(MultipartFile file, Boolean createThumbnail) throws IOException{
        String day = DateUtil.format(new Date(), DateTimePatternEnum.YYYY_MM_DD.getPattern());
        String folder = appConfig.getProjectFolder() + Constants.FILE_FOLDER + Constants.FILE_COVER + day;
        File folderFile = new File(folder);
        if(!folderFile.exists()){
            folderFile.mkdirs();
        }
        String fileName = file.getOriginalFilename();
        String fileSuffix = StringTools.getFileSuffix(fileName);
        String realFileName = StringTools.getRandomString(Constants.LENGTH_THIRTY) + fileSuffix;
        String filePath = folder + "/" + realFileName;
        file.transferTo(new File(filePath));
        if (createThumbnail != null && createThumbnail){
            ffmpegUtils.createImageThumbnail(filePath);
        }
        return Constants.FILE_COVER + day + "/" + realFileName;
    }

    @RequestMapping("/videoResource/{fileId}")
    public void getVideoResource (HttpServletResponse response, @PathVariable @NotEmpty String fileId) {
       VideoInfoFile videoInfoFile = videoClient.getVideoInfoFileByFileId(fileId);
       String filePath = videoInfoFile.getFilePath();
       readFile(response, filePath + "/" + Constants.M3U8_NAME);

        VideoPlayInfoDto videoPlayInfoDto = new VideoPlayInfoDto();
        videoPlayInfoDto.setVideoId(videoInfoFile.getVideoId());
        videoPlayInfoDto.setFileIndex(videoInfoFile.getFileIndex());
        TokenUserInfoDto tokenUserInfoDto = getTokenInfoFromCookie();
        if (tokenUserInfoDto != null){
            videoPlayInfoDto.setUserId(tokenUserInfoDto.getUserId());
        }
        redisComponent.addVideoPlay(videoPlayInfoDto);
    }

    @RequestMapping("/videoResource/{fileId}/{ts}")
    public void getVideoResourceTs (HttpServletResponse response, @PathVariable @NotEmpty String fileId, @PathVariable @NotEmpty String ts) {
        VideoInfoFile videoInfoFile = videoClient.getVideoInfoFileByFileId(fileId);
        String filePath = videoInfoFile.getFilePath();
        readFile(response, filePath + "/" + ts);
    }
}
