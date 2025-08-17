package com.procesor.interfaces;

import java.util.Optional;

public interface Repository {
    Optional<DataObject> findById(String objectId);

    void save(DataObject obj);

    void deleteById(String id);
}
