package com.sk.redsteel.module.home.vo;

import com.sk.redsteel.module.alarm.vo.AlarmHistoryVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 首页最新检测记录返回对象
 *
 * @author zzy
 */
@Schema(description = "首页最新检测记录返回对象")
@Data
public class HomeLatestDetectionVO {

    @Schema(description = "最新检测记录")
    private AlarmHistoryVO latestRecord;

    @Schema(description = "最新检测记录下每个摄像头的最新图片")
    private List<HomeCameraImageVO> cameraImages;
}
