package com.procesor.interfaces;

public interface Message {

    String dataObjectId();

    Type type();

    enum Type {
        CREATE,
        COMPRESS, DECOMPRESS, DELETE
    }
}
