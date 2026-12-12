package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class SampleFileLoader {

    private static final String HEADER = "id;label;source;featureCount;status";
    private static final String[] FIELD_NAMES = {"id", "label", "source", "featureCount", "status"};

    public LoadResult load(Path path) {
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataLoadingException("Cannot read " + path, e);
        }

        if (lines.isEmpty()) {
            throw new DataLoadingException("File is empty: " + path, null);
        }

        String header = lines.get(0).trim();
        if (!HEADER.equals(header)) {
            throw new DataLoadingException("Unexpected header: " + header, null);
        }

        List<Sample> samples = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {
            int lineNumber = i + 1;
            String line = lines.get(i);
            if (line.isBlank()) {
                continue;
            }
            parseLine(lineNumber, line, samples, errors);
        }

        return new LoadResult(samples, errors);
    }

    private void parseLine(int lineNumber, String line, List<Sample> samples, List<ValidationError> errors) {
        String[] fields = line.split(";", -1);

        if (fields.length != FIELD_NAMES.length) {
            errors.add(new ValidationError(lineNumber, "row",
                    "Expected " + FIELD_NAMES.length + " fields but got " + fields.length));
            return;
        }

        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].trim();
            if (fields[i].isEmpty()) {
                errors.add(new ValidationError(lineNumber, FIELD_NAMES[i], "Field must not be empty"));
                return;
            }
        }

        int featureCount;
        try {
            featureCount = Integer.parseInt(fields[3]);
        } catch (NumberFormatException e) {
            errors.add(new ValidationError(lineNumber, "featureCount", "Not a number: " + fields[3]));
            return;
        }

        if (featureCount <= 0) {
            errors.add(new ValidationError(lineNumber, "featureCount",
                    "Feature count must be positive: " + featureCount));
            return;
        }

        SampleStatus status;
        try {
            status = SampleStatus.valueOf(fields[4].toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            errors.add(new ValidationError(lineNumber, "status", "Unknown status: " + fields[4]));
            return;
        }

        samples.add(new Sample(fields[0], fields[1], fields[2], featureCount, status));
    }
}

enum SampleStatus {
    READY,
    TRAINING,
    DONE,
    CANCELLED
}

final class Sample {

    private final String id;
    private final String label;
    private final String source;
    private final int featureCount;
    private final SampleStatus status;

    Sample(String id, String label, String source, int featureCount, SampleStatus status) {
        this.id = id;
        this.label = label;
        this.source = source;
        this.featureCount = featureCount;
        this.status = status;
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

    SampleStatus getStatus() {
        return status;
    }
}

final class ValidationError {

    private final int lineNumber;
    private final String field;
    private final String message;

    ValidationError(int lineNumber, String field, String message) {
        this.lineNumber = lineNumber;
        this.field = field;
        this.message = message;
    }

    int getLineNumber() {
        return lineNumber;
    }

    String getField() {
        return field;
    }

    String getMessage() {
        return message;
    }
}

final class LoadResult {

    private final List<Sample> samples;
    private final List<ValidationError> errors;

    LoadResult(List<Sample> samples, List<ValidationError> errors) {
        this.samples = List.copyOf(samples);
        this.errors = List.copyOf(errors);
    }

    List<Sample> getSamples() {
        return samples;
    }

    List<ValidationError> getErrors() {
        return errors;
    }

    boolean hasErrors() {
        return !errors.isEmpty();
    }
}

final class DataLoadingException extends RuntimeException {

    DataLoadingException(String message, Throwable cause) {
        super(message, cause);
    }
}
