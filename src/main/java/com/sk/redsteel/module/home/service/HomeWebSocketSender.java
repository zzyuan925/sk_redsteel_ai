package com.sk.redsteel.module.home.service;

/**
 * 首页 WebSocket 推送服务
 *
 * @author zzy
 */
public interface HomeWebSocketSender {

    /**
     * 推送首页最新检测记录
     */
    void sendLatestDetectionToAll();

    /**
     * 推送首页统计
     */
    void sendStatisticsToAll();

    /**
     * 推送首页完整更新数据
     */
    void sendHomeUpdateToAll();
}
