package com.birdfun.component;

import com.birdfun.api.consumer.VideoClient;
import com.birdfun.entity.config.AppConfig;
import com.birdfun.entity.constants.Constants;
import com.birdfun.entity.dto.UploadingFileDto;
import com.birdfun.entity.enums.VideoFileTransferResultEnum;
import com.birdfun.entity.enums.VideoStatusEnum;
import com.birdfun.entity.po.VideoInfoFilePost;
import com.birdfun.entity.po.VideoInfoPost;
import com.birdfun.entity.query.VideoInfoFilePostQuery;
import com.birdfun.exception.BusinessException;
import com.birdfun.utils.FFmpegUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.io.File;
import java.io.RandomAccessFile;

/**
 * @author Afish
 * @date 2025/5/8 15:42
 */
@Component
@Slf4j
public class TransferFileComponent {
    @Resource
    private RedisComponent redisComponent;

    @Resource
    private AppConfig appConfig;

    @Resource
    private FFmpegUtils ffmpegUtils;

    @Resource
    private VideoClient videoClient;

    public void transferVideoFile(VideoInfoFilePost videoInfoFilePost) {
        VideoInfoFilePost updateFilePost = new VideoInfoFilePost();
        try{
            UploadingFileDto fileDto = redisComponent.getUploadVideoFile(videoInfoFilePost.getUserId(), videoInfoFilePost.getUploadId());
            String tempFilePath = appConfig.getProjectFolder() + Constants.FILE_FOLDER + Constants.FILE_FOLDER_TEMP + fileDto.getFilePath();
            File tempFile = new File(tempFilePath);
            String targetFilePath = appConfig.getProjectFolder() + Constants.FILE_FOLDER + Constants.FILE_VIDEO + fileDto.getFilePath();
            File targetFile = new File(targetFilePath);
            FileUtils.copyDirectory(tempFile, targetFile);
            if (!targetFile.exists()) {
                targetFile.mkdirs();
            }
            //删除临时目录
            FileUtils.forceDelete(tempFile);

            redisComponent.deleteVideoFileInfo(videoInfoFilePost.getUserId(), videoInfoFilePost.getUploadId());

            //合并文件
            String completeVideo = targetFilePath + Constants.TEMP_VIDEO_NAME;
            this.union(targetFilePath, completeVideo, true);

            //获取播放时长
            Integer duration = ffmpegUtils.getVideoInfoDuration(completeVideo);
            updateFilePost.setDuration(duration);
            updateFilePost.setFileSize(new File(completeVideo).length());
            updateFilePost.setFilePath(Constants.FILE_VIDEO + fileDto.getFilePath());
            updateFilePost.setTranferResult(VideoFileTransferResultEnum.SUCCESS.getStatus());

            this.convertVideo2Ts(completeVideo);

        }catch(Exception e){
            log.error("文件转码失败", e);
            updateFilePost.setTranferResult(VideoFileTransferResultEnum.FAIL.getStatus());
        }finally {
            videoClient.transferVideoFile4Db(videoInfoFilePost.getVideoId(), videoInfoFilePost.getUploadId(), videoInfoFilePost.getUserId(), updateFilePost);
        }
    }

    private void convertVideo2Ts(String completeVideo) {
        File videoFile = new File(completeVideo);
        File tsFolder = videoFile.getParentFile();
        String codec = ffmpegUtils.getVideoCodec(completeVideo);
        if (Constants.VIDEO_CODE_HEVC.equals(codec)) {
            String newFileName = completeVideo + Constants.VIDEO_CODE_TEMP_FILE_SUFFIX;
            new File(completeVideo).renameTo(new File(newFileName));
            ffmpegUtils.convertHevc2Mp4(newFileName, completeVideo);
            new File(newFileName).delete();
        }
        ffmpegUtils.convertVideo2Ts(tsFolder, completeVideo);
        videoFile.delete();
    }

    private void union(String dirPath, String toFilePath, Boolean delSource){
        File dir = new File(dirPath);
        if(!dir.exists()){
            throw new BusinessException("目录不存在");
        }
        File[] fileList = dir.listFiles();
        File targetFile = new File(toFilePath);
        try (RandomAccessFile writeFile = new RandomAccessFile(targetFile, "rw")) {
            byte[] b = new byte[1024 * 10];
            for (int i = 0; i < fileList.length; i++) {
                int len = i;
                //创建读块文件的对象
                File chunkFile = new File(dirPath + File.separator + i);
                RandomAccessFile readFile = null;
                try {
                    readFile = new RandomAccessFile(chunkFile, "r");
                    while ((len = readFile.read(b)) != -1) {
                        writeFile.write(b, 0, len);
                    }
                }catch (Exception e){
                    log.error("合并分片失败", e);
                    throw new BusinessException("合并文件失败");
                }finally {
                    readFile.close();
                }
            }
        }catch (Exception e){
            throw new BusinessException("合并文件" + dirPath + "出错了");
        }finally {
            if(delSource){
                for (int i = 0; i < fileList.length; i++) {
                    fileList[i].delete();
                }
            }
        }
    }
}
