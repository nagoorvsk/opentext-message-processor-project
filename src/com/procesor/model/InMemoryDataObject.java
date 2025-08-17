package com.procesor.model;

import com.procesor.interfaces.DataObject;

import java.util.stream.Stream;

public final class InMemoryDataObject implements DataObject {
    private final String id;
    private String data;
    private volatile boolean compressed;

    public InMemoryDataObject(String id, String initialData, boolean compressed) {
        this.id = id;
        this.data = (initialData == null) ? "" : initialData;
        this.compressed = compressed;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public String getData() {
        return data;
    }

    @Override
    public void setData(Stream<Character> stream) {
        if (stream == null) {
            this.data = "";
            return;
        }
        StringBuilder sb = new StringBuilder();
        try (stream) {
            stream.forEach(sb::append);
        }
        this.data = sb.toString();
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }

    @Override
    public void setCompressed(boolean c) {
        this.compressed = c;
    }
}


