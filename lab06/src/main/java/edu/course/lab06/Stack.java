package edu.course.lab06;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public final class Stack<T> {

    private final List<T> elements = new ArrayList<>();

    public void push(T value) {
        elements.add(Objects.requireNonNull(value, "value must not be null"));
    }

    public T pop() {
        requireNotEmpty();
        return elements.remove(elements.size() - 1);
    }

    public T peek() {
        requireNotEmpty();
        return elements.get(elements.size() - 1);
    }

    public int size() {
        return elements.size();
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }

    private void requireNotEmpty() {
        if (elements.isEmpty()) {
            throw new NoSuchElementException("Stack is empty");
        }
    }
}

final class Box<T> {

    private T value;

    Box(T value) {
        this.value = value;
    }

    T get() {
        return value;
    }

    void set(T value) {
        this.value = value;
    }
}

enum ObservationStatus {
    READY,
    TRAINING,
    DONE,
    CANCELLED
}

final class Observation {

    private final String id;
    private final String label;
    private final String source;
    private final int featureCount;
    private final ObservationStatus status;

    Observation(String id, String label, String source, int featureCount, ObservationStatus status) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        if (label == null || label.isBlank()) {
            throw new IllegalArgumentException("label must not be blank");
        }
        if (source == null || source.isBlank()) {
            throw new IllegalArgumentException("source must not be blank");
        }
        if (featureCount <= 0) {
            throw new IllegalArgumentException("featureCount must be positive");
        }
        this.id = id;
        this.label = label;
        this.source = source;
        this.featureCount = featureCount;
        this.status = Objects.requireNonNull(status, "status must not be null");
    }

    String getId() {
        return id;
    }

    String getLabel() {
        return label;
    }

    String getSource() {
        return source;
    }

    int getFeatureCount() {
        return featureCount;
    }

    ObservationStatus getStatus() {
        return status;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Observation observation)) {
            return false;
        }
        return id.equals(observation.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "Observation{id='" + id + "', label='" + label + "', source='" + source
                + "', featureCount=" + featureCount + ", status=" + status + "}";
    }
}

final class ObservationAnalytics {

    Map<ObservationStatus, Integer> countByStatus(List<Observation> observations) {
        Objects.requireNonNull(observations, "observations must not be null");
        Map<ObservationStatus, Integer> counts = new EnumMap<>(ObservationStatus.class);
        for (Observation observation : observations) {
            counts.merge(observation.getStatus(), 1, Integer::sum);
        }
        return Collections.unmodifiableMap(counts);
    }

    Set<String> uniqueSources(List<Observation> observations) {
        Objects.requireNonNull(observations, "observations must not be null");
        Set<String> sources = new LinkedHashSet<>();
        for (Observation observation : observations) {
            sources.add(observation.getSource());
        }
        return Collections.unmodifiableSet(sources);
    }

    List<Observation> sortedByFeatureCountAndId(List<Observation> observations) {
        Objects.requireNonNull(observations, "observations must not be null");
        List<Observation> sorted = new ArrayList<>(observations);
        sorted.sort(Comparator
                .comparingInt(Observation::getFeatureCount)
                .thenComparing(Observation::getId));
        return List.copyOf(sorted);
    }
}

final class Repository<ID, T> {

    private final Map<ID, T> storage = new LinkedHashMap<>();

    void put(ID id, T value) {
        storage.put(
                Objects.requireNonNull(id, "id must not be null"),
                Objects.requireNonNull(value, "value must not be null"));
    }

    Optional<T> findById(ID id) {
        return Optional.ofNullable(storage.get(id));
    }

    boolean remove(ID id) {
        return storage.remove(id) != null;
    }

    int size() {
        return storage.size();
    }

    List<T> findAll() {
        return List.copyOf(storage.values());
    }
}
