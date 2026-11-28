package edu.course.lab04;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

final class Book {

    private final String isbn;
    private final String title;

    public Book(String isbn, String title) {
        this.isbn = Objects.requireNonNull(isbn);
        this.title = Objects.requireNonNull(title);
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Book)) return false;
        return isbn.equals(((Book) o).isbn);
    }

    @Override
    public int hashCode() {
        return isbn.hashCode();
    }

    @Override
    public String toString() {
        return "Book{isbn='" + isbn + "', title='" + title + "'}";
    }
}

class DataSample {

    private final String payload;

    DataSample(String payload) {
        this.payload = Objects.requireNonNull(payload);
    }

    String getPayload() {
        return payload;
    }

    @Override
    public String toString() {
        return "DataSample{payload='" + payload + "'}";
    }
}

class SampleId {

    private final String datasetName;
    private final int observationNumber;

    SampleId(String datasetName, int observationNumber) {
        this.datasetName = Objects.requireNonNull(datasetName);
        this.observationNumber = observationNumber;
    }

    String getDatasetName() {
        return datasetName;
    }

    int getObservationNumber() {
        return observationNumber;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SampleId)) return false;
        SampleId other = (SampleId) o;
        return observationNumber == other.observationNumber
                && datasetName.equals(other.datasetName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(datasetName, observationNumber);
    }

    @Override
    public String toString() {
        return "SampleId{" + datasetName + "#" + observationNumber + "}";
    }
}

class MutableSampleId {

    private String datasetName;
    private int observationNumber;

    MutableSampleId(String datasetName, int observationNumber) {
        this.datasetName = datasetName;
        this.observationNumber = observationNumber;
    }

    void setDatasetName(String datasetName) {
        this.datasetName = datasetName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MutableSampleId)) return false;
        MutableSampleId other = (MutableSampleId) o;
        return observationNumber == other.observationNumber
                && datasetName.equals(other.datasetName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(datasetName, observationNumber);
    }
}

class SampleRegistry {

    private final Map<SampleId, DataSample> storage = new HashMap<>();

    void put(SampleId id, DataSample sample) {
        storage.put(Objects.requireNonNull(id), Objects.requireNonNull(sample));
    }

    DataSample get(SampleId id) {
        return storage.get(Objects.requireNonNull(id));
    }

    DataSample remove(SampleId id) {
        return storage.remove(Objects.requireNonNull(id));
    }

    boolean contains(SampleId id) {
        return storage.containsKey(Objects.requireNonNull(id));
    }

    int size() {
        return storage.size();
    }
}