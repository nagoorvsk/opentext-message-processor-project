package com.procesor.model;

import com.procesor.interfaces.Message;

public record InputMessage(String dataObjectId, Type type) implements Message {

    @Override
    public String toString() {
        return "Message[" + dataObjectId + ":" + type + "]";
    }
}

