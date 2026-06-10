package com.sk.redsteel.module.home.service;

import com.sk.redsteel.module.home.vo.HomeLatestDetectionVO;
import com.sk.redsteel.module.home.vo.HomeStatisticsVO;

/**
 * 首页服务
 *
 * @author zzy
 */
public interface HomeService {

    /**
     * 查询最新检测记录和每个摄像头最新图片
     */
    HomeLatestDetectionVO getLatestDetection();

    /**
     * 查询周统计和月统计
     */
    HomeStatisticsVO getStatistics();
}
