package com.manacommunity.travel.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

public interface ExpoPushService {
    void sendToUser(Long userId, String title, String body, Map<String, Object> data, String channelId);
    void sendToUsers(List<Long> userIds, String title, String body, Map<String, Object> data, String channelId);

    @Slf4j
    @Service
    class DefaultExpoPushService implements ExpoPushService {
        @Override
        public void sendToUser(Long userId, String title, String body, Map<String, Object> data, String channelId) {
            log.info("[TRAVEL PUSH] To user {}: '{}' - '{}' (channel={})", userId, title, body, channelId);
        }

        @Override
        public void sendToUsers(List<Long> userIds, String title, String body, Map<String, Object> data, String channelId) {
            log.info("[TRAVEL PUSH] To {} users: '{}' - '{}' (channel={})", userIds != null ? userIds.size() : 0, title, body, channelId);
        }
    }
}
