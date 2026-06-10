package com.sk.redsteel.common.websocket;

import lombok.*;

/**
 * @author zzy
 */
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class WsResponse<T> {

    /**
     * 消息类型
     * 前端 switch(type) 来决定弹窗、刷新列表还是更新红点
     */
    private String type;

    /**
     * 状态码
     */
    private Integer code;

    /**
     * 提示信息
     */
    private String msg;

    /**
     * 数据
     */
    private T data;

    /**
     * 成功，不带数据
     */
    public static <T> WsResponse<T> success(String type) {
        return new WsResponse<>(type, 200, "操作成功", null);
    }

    /**
     * 成功，带数据
     */
    public static <T> WsResponse<T> success(String type, T data) {
        return new WsResponse<>(type, 200, "操作成功", data);
    }

    /**
     * 心跳
     */
    public static <T> WsResponse<T> heartbeat() {
        return new WsResponse<>("PONG", 200, "心跳", null);
    }

    /**
     * 失败
     */
    public static <T> WsResponse<T> error(String type, String msg) {
        return new WsResponse<>(type, 500, msg, null);
    }
}