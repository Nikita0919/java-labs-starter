package edu.course.lab06;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Lab06Test {

    private final ObservationAnalytics observationAnalytics = new ObservationAnalytics();

    private static List<Observation> observations() {
        return List.of(
                new Observation("O-2", "cat", "camera-2", 64, ObservationStatus.READY),
                new Observation("O-1", "dog", "camera-1", 64, ObservationStatus.DONE),
                new Observation("O-3", "bird", "camera-3", 128, ObservationStatus.TRAINING),
                new Observation("O-4", "fish", "camera-1", 16, ObservationStatus.DONE));
    }

    @Test
    void boxStoresString() {
        Box<String> box = new Box<>("java");

        assertEquals("java", box.get());

        box.set("maven");

        assertEquals("maven", box.get());
    }

    @Test
    void boxStoresInteger() {
        Box<Integer> box = new Box<>(42);

        assertEquals(42, box.get());

        box.set(7);

        assertEquals(7, box.get());
    }

    // Не компилируется: Box<String> box = new Box<>("text"); box.set(42);

    @Test
    void stackWorksWithStrings() {
        Stack<String> stack = new Stack<>();

        assertTrue(stack.isEmpty());

        stack.push("first");
        stack.push("second");

        assertEquals(2, stack.size());
        assertEquals("second", stack.peek());
        assertEquals("second", stack.pop());
        assertEquals("first", stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void stackWorksWithIntegers() {
        Stack<Integer> stack = new Stack<>();

        stack.push(10);
        stack.push(20);
        stack.push(30);

        assertEquals(30, stack.peek());
        assertEquals(30, stack.pop());
        assertEquals(20, stack.pop());
        assertEquals(10, stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void popEmptyStackThrows() {
        Stack<String> stack = new Stack<>();

        assertThrows(NoSuchElementException.class, stack::pop);
    }

    @Test
    void peekEmptyStackThrows() {
        Stack<String> stack = new Stack<>();

        assertThrows(NoSuchElementException.class, stack::peek);
    }

    @Test
    void pushNullThrows() {
        Stack<String> stack = new Stack<>();

        assertThrows(NullPointerException.class, () -> stack.push(null));
    }

    @Test
    void countsObservationsByStatus() {
        Map<ObservationStatus, Integer> counts = observationAnalytics.countByStatus(observations());

        assertEquals(1, counts.get(ObservationStatus.READY));
        assertEquals(1, counts.get(ObservationStatus.TRAINING));
        assertEquals(2, counts.get(ObservationStatus.DONE));
        assertFalse(counts.containsKey(ObservationStatus.CANCELLED));
    }

    @Test
    void returnsUniqueSourcesInEncounterOrder() {
        Set<String> sources = observationAnalytics.uniqueSources(observations());

        assertEquals(3, sources.size());
        assertIterableEquals(List.of("camera-2", "camera-1", "camera-3"), sources);
    }

    @Test
    void sortsObservationsByFeatureCountAndId() {
        List<Observation> sorted = observationAnalytics.sortedByFeatureCountAndId(observations());

        assertEquals(List.of("O-4", "O-1", "O-2", "O-3"),
                sorted.stream().map(Observation::getId).toList());
    }

    @Test
    void observationSortingDoesNotChangeSourceList() {
        List<Observation> source = observations();
        List<Observation> snapshot = List.copyOf(source);

        observationAnalytics.sortedByFeatureCountAndId(source);

        assertEquals(snapshot, source);
        assertEquals("O-2", source.get(0).getId());
    }

    @Test
    void observationAnalyticsHandlesEmptyList() {
        List<Observation> empty = List.of();

        assertTrue(observationAnalytics.countByStatus(empty).isEmpty());
        assertTrue(observationAnalytics.uniqueSources(empty).isEmpty());
        assertTrue(observationAnalytics.sortedByFeatureCountAndId(empty).isEmpty());
    }

    @Test
    void repositoryStoresAndFindsValue() {
        Repository<String, Observation> repository = new Repository<>();
        Observation observation = new Observation("O-1", "cat", "camera-1", 5, ObservationStatus.READY);

        repository.put("O-1", observation);

        assertEquals(1, repository.size());
        assertEquals(Optional.of(observation), repository.findById("O-1"));
        assertTrue(repository.findById("O-404").isEmpty());
        assertEquals(List.of(observation), repository.findAll());
    }

    @Test
    void repositoryUpdatesValueWithSameId() {
        Repository<String, Observation> repository = new Repository<>();
        repository.put("O-1", new Observation("O-1", "cat", "camera-1", 5, ObservationStatus.READY));
        Observation updated = new Observation("O-1", "cat", "camera-1", 5, ObservationStatus.DONE);

        repository.put("O-1", updated);

        assertEquals(1, repository.size());
        assertEquals(Optional.of(updated), repository.findById("O-1"));
    }

    @Test
    void repositoryRemovesValue() {
        Repository<String, Observation> repository = new Repository<>();
        repository.put("O-1", new Observation("O-1", "cat", "camera-1", 5, ObservationStatus.READY));

        assertTrue(repository.remove("O-1"));
        assertFalse(repository.remove("O-1"));
        assertEquals(0, repository.size());
    }

    @Test
    void repositoryRejectsNullArguments() {
        Repository<String, Observation> repository = new Repository<>();
        Observation observation = new Observation("O-1", "cat", "camera-1", 5, ObservationStatus.READY);

        assertThrows(NullPointerException.class, () -> repository.put(null, observation));
        assertThrows(NullPointerException.class, () -> repository.put("O-1", null));
    }
}
