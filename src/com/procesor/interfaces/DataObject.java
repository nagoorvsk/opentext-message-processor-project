package com.procesor.interfaces;

import java.util.stream.Stream;

public interface DataObject {
    String getId();
    String getData();
    void setData(Stream<Character> data);
    boolean isCompressed();
    void setCompressed(boolean compressed);
}