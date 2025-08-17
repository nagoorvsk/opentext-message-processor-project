package com.procesor.repository;

import com.procesor.model.InMemoryDataObject;
import com.procesor.interfaces.DataObject;
import com.procesor.interfaces.Repository;
import com.procesor.util.Converter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

public class FileBasedRepository implements Repository {

    private final Path root;
    private final Map<String, InMemoryDataObject> localCache = new ConcurrentHashMap<>();

    public FileBasedRepository(Path root) {
        this.root = root;
    }

    private static String fromCharStream(Stream<Character> s) {
        return Converter.CharStreamToString(s);
    }

    public Map<String, InMemoryDataObject> getMap() {
        return localCache;
    }

    @Override
    public Optional<DataObject> findById(String id) {

        InMemoryDataObject inMem = localCache.get(id);

        if (inMem != null)
            return Optional.of(inMem);

        return Optional.empty();
    }

    @Override
    public void save(DataObject obj) {

        // Update file and local cache as well
        try {
            Files.createDirectories(root);
            Path file = root.resolve(obj.getId() + ".txt");
            Files.writeString(file, obj.getData(), StandardCharsets.UTF_8);
            localCache.put(obj.getId(), new InMemoryDataObject(obj.getId(), obj.getData(), obj.isCompressed()));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void addData(String id, Stream<Character> data, boolean compressed) {
        String text = fromCharStream(data);
        try {
            Files.createDirectories(root);
            Path file = root.resolve(id + ".txt");
            Files.writeString(file, text, StandardCharsets.UTF_8);
            localCache.put(id, new InMemoryDataObject(id, text, compressed));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void deleteById(String id) {
        localCache.remove(id);
        Path data = root.resolve(id + ".txt");
        try {
            Files.deleteIfExists(data);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
