package com.example.lab6;
import java.util.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GenericRepository<T> {
    private static final Logger log = LoggerFactory.getLogger(GenericRepository.class);
    protected final List<T> items = new ArrayList<>();
    protected final IdentityExtractor<T> extractor;

    public GenericRepository(IdentityExtractor<T> extractor) {
        this.extractor = Objects.requireNonNull(extractor);
        log.info("Repository created for type with extractor");
    }

    public void add(T item) {
        Objects.requireNonNull(item);
        log.info("Adding item: {}", item);
        items.add(item);
    }

    public boolean remove(T item) {
        Objects.requireNonNull(item);
        log.info("Removing item: {}", item);
        return items.remove(item);
    }

    public List<T> getAll() {
        return Collections.unmodifiableList(items);
    }

    public Optional<T> findByIdentity(String id) {
        log.info("Searching for id={}", id);
        return items.stream().filter(i -> Objects.equals(extractor.extract(i), id)).findFirst();
    }
}
