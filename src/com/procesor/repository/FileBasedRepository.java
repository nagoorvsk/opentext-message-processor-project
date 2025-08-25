package com.procesor.repository;

import com.procesor.model.InMemoryDataObject;
import com.procesor.interfaces.DataObject;
import com.procesor.interfaces.Repository;
import com.procesor.util.Converter;

import java.io.BufferedReader;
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

    public FileBasedRepository(Path root) {
        this.root = root;
    }

    private static String fromCharStream(Stream<Character> s) {
        return Converter.CharStreamToString(s);
    }

    @Override
    public Optional<DataObject> findById(String id) {

        Path fileName = root.resolve(id + ".txt");

        try(BufferedReader br = Files.newBufferedReader(fileName)){
            String line = br.readLine();
            if(line != null){
                return Optional.of(new InMemoryDataObject(id, line, false));
            }
        }catch (IOException e){
            System.out.println("Error occured while reading file with Id: " + id);
        }

        return Optional.empty();
    }

    @Override
    public void save(DataObject obj) {

        try {
            Path file = root.resolve(obj.getId() + ".txt");
            Files.writeString(file, obj.getData(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void deleteById(String id) {
        Path data = root.resolve(id + ".txt");
        try {
            Files.deleteIfExists(data);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public void addData(String id, Stream<Character> data, boolean compressed) {
        String text = fromCharStream(data);
        try {
            Files.createDirectories(root);
            Path file = root.resolve(id + ".txt");
            Files.writeString(file, text,StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
