package edu.course.lab05;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Lab05Test {

    private static final String HEADER = "id;label;source;featureCount;status";

    @TempDir
    Path tempDir;

    private final SampleFileLoader loader = new SampleFileLoader();

    private Path writeFile(String... lines) throws IOException {
        Path file = tempDir.resolve("samples.txt");
        Files.write(file, List.of(lines), StandardCharsets.UTF_8);
        return file;
    }

    // Подготовительная часть

    @Test
    void fileIsReadAsUtf8() throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);

        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        assertEquals(List.of("10", "bad", "20"), lines);
    }

    @Test
    void loopConvertsOnlyValidLines() throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        List<Integer> numbers = new ArrayList<>();
        for (String line : lines) {
            try {
                numbers.add(Integer.parseInt(line));
            } catch (NumberFormatException e) {
                // ошибочная строка пропускается
            }
        }

        assertEquals(List.of(10, 20), numbers);
    }

    @Test
    void badLineThrowsNumberFormatException() throws IOException {
        Path file = tempDir.resolve("numbers.txt");
        Files.write(file, List.of("10", "bad", "20"), StandardCharsets.UTF_8);
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);

        assertThrows(NumberFormatException.class, () -> {
            for (String line : lines) {
                Integer.parseInt(line);
            }
        });
    }

    // Инженерия систем искусственного интеллекта

    @Test
    void loadsValidFile() throws IOException {
        Path file = writeFile(
                HEADER,
                "S-101;cat;camera-1;128;READY",
                "S-102;dog;camera-2;64;DONE");

        LoadResult result = loader.load(file);

        assertEquals(2, result.getSamples().size());
        assertFalse(result.hasErrors());

        Sample first = result.getSamples().get(0);
        assertEquals("S-101", first.getId());
        assertEquals("cat", first.getLabel());
        assertEquals("camera-1", first.getSource());
        assertEquals(128, first.getFeatureCount());
        assertEquals(SampleStatus.READY, first.getStatus());
    }

    @Test
    void readsUnicodeText() throws IOException {
        Path file = writeFile(
                HEADER,
                "S-201;кошка;камера-1;128;READY");

        LoadResult result = loader.load(file);

        assertEquals(1, result.getSamples().size());
        assertEquals("кошка", result.getSamples().get(0).getLabel());
        assertEquals("камера-1", result.getSamples().get(0).getSource());
    }

    @Test
    void emptyFieldIsReportedAsError() throws IOException {
        Path file = writeFile(
                HEADER,
                "S-101;;camera-1;128;READY");

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        ValidationError error = result.getErrors().get(0);
        assertEquals(2, error.getLineNumber());
        assertEquals("label", error.getField());
    }

    @Test
    void invalidNumberIsReportedAsError() throws IOException {
        Path file = writeFile(
                HEADER,
                "S-101;cat;camera-1;many;READY");

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        ValidationError error = result.getErrors().get(0);
        assertEquals(2, error.getLineNumber());
        assertEquals("featureCount", error.getField());
    }

    @Test
    void unknownStatusIsReportedAsError() throws IOException {
        Path file = writeFile(
                HEADER,
                "S-101;cat;camera-1;128;PAUSED");

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals("status", result.getErrors().get(0).getField());
    }

    @Test
    void wrongColumnCountIsReportedAsError() throws IOException {
        Path file = writeFile(
                HEADER,
                "S-101;cat;camera-1;128");

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals("row", result.getErrors().get(0).getField());
    }

    @Test
    void nonPositiveFeatureCountIsReportedAsError() throws IOException {
        Path file = writeFile(
                HEADER,
                "S-101;cat;camera-1;0;READY");

        LoadResult result = loader.load(file);

        assertTrue(result.getSamples().isEmpty());
        assertEquals(1, result.getErrors().size());
        assertEquals("featureCount", result.getErrors().get(0).getField());
    }

    @Test
    void validAndInvalidLinesAreProcessedTogether() throws IOException {
        Path file = writeFile(
                HEADER,
                "S-101;cat;camera-1;128;READY",
                "S-102;;camera-2;64;READY",
                "S-103;dog;camera-3;many;READY",
                "S-104;bird;camera-4;32;PAUSED",
                "S-105;fish;camera-5;16;DONE");

        LoadResult result = loader.load(file);

        assertEquals(2, result.getSamples().size());
        assertEquals("S-101", result.getSamples().get(0).getId());
        assertEquals("S-105", result.getSamples().get(1).getId());

        assertEquals(3, result.getErrors().size());
        assertEquals(3, result.getErrors().get(0).getLineNumber());
        assertEquals(4, result.getErrors().get(1).getLineNumber());
        assertEquals(5, result.getErrors().get(2).getLineNumber());
    }

    @Test
    void missingFileThrowsWithCause() {
        Path missing = tempDir.resolve("missing.txt");

        DataLoadingException exception = assertThrows(DataLoadingException.class,
                () -> loader.load(missing));

        assertTrue(exception.getCause() instanceof IOException);
        assertTrue(exception.getMessage().contains("missing.txt"));
    }

    @Test
    void wrongHeaderThrowsDataLoadingException() throws IOException {
        Path file = writeFile(
                "id;label;features;status",
                "S-101;cat;128;READY");

        assertThrows(DataLoadingException.class, () -> loader.load(file));
    }

    @Test
    void emptyFileThrowsDataLoadingException() throws IOException {
        Path file = tempDir.resolve("empty.txt");
        Files.write(file, List.of(), StandardCharsets.UTF_8);

        assertThrows(DataLoadingException.class, () -> loader.load(file));
    }
}
