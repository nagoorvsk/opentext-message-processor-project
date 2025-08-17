package com.procesor.interfaces;

import java.util.stream.Stream;

public interface MessageSequence {
    Stream<Message> getMessages();
}
