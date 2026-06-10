package com.sk.redsteel.module.home.service.impl;

import com.sk.redsteel.common.websocket.GlobalWsHandler;
import com.sk.redsteel.common.websocket.WsResponse;
import com.sk.redsteel.module.home.service.HomeService;
import com.sk.redsteel.module.home.service.HomeWebSocketSender;
import com.sk.redsteel.module.home.vo.HomeLatestDetectionVO;
import com.sk.redsteel.module.home.vo.HomeStatisticsVO;
import com.sk.redsteel.module.home.vo.HomeUpdateMessageVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 首页 WebSocket 推送服务实现
 *
 * @author zzy
 */
@Service
@RequiredArgsConstructor
public class HomeWebSocketSenderImpl implements HomeWebSocketSender {

    public static final String TYPE_HOME_LATEST_DETECTION = "HOME_LATEST_DETECTION";
    public static final String TYPE_HOME_STATISTICS = "HOME_STATISTICS";
    public static final String TYPE_HOME_UPDATE = "HOME_UPDATE";

    private final GlobalWsHandler globalWsHandler;

    private final HomeService homeService;

    @Override
    public void sendLatestDetectionToAll() {
        HomeLatestDetectionVO latestDetection = homeService.getLatestDetection();
        globalWsHandler.sendToAll(WsResponse.success(TYPE_HOME_LATEST_DETECTION, latestDetection));
    }

    @Override
    public void sendStatisticsToAll() {
        HomeStatisticsVO statistics = homeService.getStatistics();
        globalWsHandler.sendToAll(WsResponse.success(TYPE_HOME_STATISTICS, statistics));
    }

    @Override
    public void sendHomeUpdateToAll() {
        HomeUpdateMessageVO message = new HomeUpdateMessageVO();
        message.setLatestDetection(homeService.getLatestDetection());
        message.setStatistics(homeService.getStatistics());

        globalWsHandler.sendToAll(WsResponse.success(TYPE_HOME_UPDATE, message));
    }
}
