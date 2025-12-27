package com.swampgame.game.domain.model;

public class PrivateMessage {
        private String targetUserId;
        private String content;
        public String getTargetUserId() { return targetUserId; }
        public void setTargetUserId(String targetUserId) { this.targetUserId = targetUserId; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }