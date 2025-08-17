package com.procesor.model;

import com.procesor.interfaces.Message;

import java.util.ArrayDeque;
import java.util.Deque;

public class MessageBuffer {

    private final Deque<Message> messageQueue = new ArrayDeque<>();
    private boolean isActive = false;
    private boolean isDeleted = false;

    public Deque<Message> getMessageQueue() {
        return messageQueue;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public boolean isDeleted() {
        return isDeleted;
    }

    public void setDeleted(boolean deleted) {
        isDeleted = deleted;
    }
}
