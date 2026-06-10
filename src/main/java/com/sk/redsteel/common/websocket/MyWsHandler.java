package com.sk.redsteel.common.websocket;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 这是一个普通的 Spring Bean
 * @author zzy
 */
@Slf4j
@Component
public class MyWsHandler extends TextWebSocketHandler {

    // 注入 Jackson 的 ObjectMapper 用于转 JSON
    @Autowired
    private ObjectMapper objectMapper;

    // 保存连接 Session
    private static final Map<Long, Set<WebSocketSession>> USER_SESSIONS = new ConcurrentHashMap<>();
    // 定义一个原子计数器，线程安全
    private static final AtomicInteger TOTAL_CONNECT_COUNT = new AtomicInteger(0);
    /**
     * 连接建立成功 (对应 @OnOpen)
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long userId = (Long) session.getAttributes().get("WEBSOCKET_USERID");
        String userName = (String) session.getAttributes().get("WEBSOCKET_USERNAME");
        USER_SESSIONS
                .computeIfAbsent(userId, k -> ConcurrentHashMap.newKeySet())
                .add(session);
        int currentCount = TOTAL_CONNECT_COUNT.incrementAndGet();
        log.info("用户：{} 连接成功，当前总连接数：{}", userName, currentCount);
    }

    /**
     * 收到消息 (对应 @OnMessage)
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String username = (String) session.getAttributes().get("WEBSOCKET_USERNAME");
        String payload = message.getPayload();
        //前端发的是 JSON: { "type": "PING" }
        Map<String, Object> msgMap;
        try {
            msgMap = objectMapper.readValue(payload, Map.class);
        } catch (Exception e) {
            log.error("JSON解析失败", e);
            return;
        }
        //获取消息类型
        String type = (String) msgMap.get("type");
        //如果是心跳处理心跳
        if ("PING".equals(type)) {
            // 可以在这里打个 debug 日志，不要打 info，否则日志会爆炸
            log.debug("收到心跳 PING，来自用户: {}", username);
            // 回复 PONG
            WsResponse<String> pongMap = WsResponse.heartbeat();
            // 发送回去
            session.sendMessage(new TextMessage(objectMapper.writeValueAsString(pongMap)));
            return;
        }
        //如果不是心跳，则处理业务逻辑
    }

    /**
     * 连接关闭 (对应 @OnClose)
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = (Long) session.getAttributes().get("WEBSOCKET_USERID");
        String username = (String) session.getAttributes().get("WEBSOCKET_USERNAME");
        Set<WebSocketSession> sessions = USER_SESSIONS.get(userId);
        if (sessions != null) {
            sessions.remove(session);
            // 连接断开 -1
            int currentCount = TOTAL_CONNECT_COUNT.decrementAndGet();
            log.info("用户 {} 连接断开，当前总连接数：{}", username, currentCount);
            int remaining = sessions.size();
            if (remaining > 0) {
                // 用户还有其他连接
                log.info("用户 {} 剩余连接数：{}", username, remaining);
            } else {
                // 用户所有连接都关闭了
                USER_SESSIONS.remove(userId);
                log.info("用户 {} 所有连接均已断开", username);
            }
        }
    }

    /**
     * 【重载方法】支持发送对象
     */
    public void sendToUser(Long userId, Object msgObj) {
        try {
            // 1. 对象转 JSON 字符串
            String jsonStr = objectMapper.writeValueAsString(msgObj);
            // 2. 调用原本发送字符串的方法
            this.sendToUser(userId, jsonStr);
        } catch (Exception e) {
            log.error("JSON序列化失败", e);
        }
    }
    /**
     * 给指定用户发送文本消息 (支持多端)
     */
    public void sendToUser(Long userId, String message) {
        Set<WebSocketSession> sessions = USER_SESSIONS.get(userId);
        if (sessions == null || sessions.isEmpty()) {
            log.info("用户:{} 不在线", userId);
            return;
        }
        for (WebSocketSession session : sessions) {
            if (session != null && session.isOpen()) {
                try {
                    session.sendMessage(new TextMessage(message));
                } catch (IOException e) {
                    log.error("消息推送失败 userId={}, sessionId={}", userId, session.getId(), e);
                }
            }
        }
    }

    /**
     * 【重载方法】群发消息
     */
    public void sendToAll(Object msgObj) {
        try {
            // 1. 获取 JSON 字符串
            String jsonStr = objectMapper.writeValueAsString(msgObj);
            // 2. 调用原本的群发方法
            this.sendToAll(jsonStr);
        } catch (JsonProcessingException e) {
            log.error("JSON序列化失败", e);
        }
    }
    /**
     * 群发消息
     */
    public void sendToAll(String message) {
        USER_SESSIONS.forEach((userId, sessions) -> {
            for (WebSocketSession session : sessions) {
                if (session != null && session.isOpen()) {
                    try {
                        session.sendMessage(new TextMessage(message));
                    } catch (IOException e) {
                        log.error("群发失败 userId={}, sessionId={}", userId, session.getId(), e);
                    }
                }
            }
        });
    }
}