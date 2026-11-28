package edu.course.lab04;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class Lab04Test {

    @Test
    void bookFoundByEqualInstance() {
        Map<Book, String> map = new HashMap<>();
        map.put(new Book("111", "A"), "found");
        assertEquals("found", map.get(new Book("111", "B")));
    }

    @Test
    void booksWithDifferentIsbnAreNotEqual() {
        assertNotEquals(new Book("111", "A"), new Book("222", "A"));
    }

    @Test
    void equalKeyInstancesFindSameSample() {
        SampleRegistry registry = new SampleRegistry();
        registry.put(new SampleId("mnist", 1), new DataSample("seven"));
        assertEquals("seven", registry.get(new SampleId("mnist", 1)).getPayload());
    }

    @Test
    void repeatedPutReplacesValueAndKeepsSize() {
        SampleRegistry registry = new SampleRegistry();
        registry.put(new SampleId("mnist", 1), new DataSample("first"));
        registry.put(new SampleId("mnist", 1), new DataSample("second"));
        assertEquals(1, registry.size());
        assertEquals("second", registry.get(new SampleId("mnist", 1)).getPayload());
    }

    @Test
    void collidingHashCodesKeepDistinctEntries() {
        Map<CollidingKey, String> map = new HashMap<>();
        CollidingKey k1 = new CollidingKey("a", 1);
        CollidingKey k2 = new CollidingKey("b", 2);
        assertEquals(k1.hashCode(), k2.hashCode());
        assertNotEquals(k1, k2);
        map.put(k1, "v1");
        map.put(k2, "v2");
        assertEquals(2, map.size());
        assertEquals("v1", map.get(k1));
        assertEquals("v2", map.get(k2));
    }

    @Test
    void comparisonWithNullOrOtherTypeReturnsFalse() {
        SampleId id = new SampleId("iris", 42);
        assertFalse(id.equals(null));
        assertFalse(id.equals("iris#42"));
    }

    @Test
    void mutatingKeyBreaksLookup() {
        Map<MutableSampleId, String> map = new HashMap<>();
        MutableSampleId key = new MutableSampleId("iris", 1);
        map.put(key, "value");
        assertEquals("value", map.get(key));
        key.setDatasetName("wine");
        assertNull(map.get(key));
        assertEquals(1, map.size());
    }

    @Test
    void registryOperations() {
        SampleRegistry registry = new SampleRegistry();
        SampleId id = new SampleId("mnist", 7);
        assertFalse(registry.contains(id));
        assertNull(registry.get(id));
        registry.put(id, new DataSample("x"));
        assertTrue(registry.contains(id));
        assertEquals(1, registry.size());
        assertNotNull(registry.remove(id));
        assertFalse(registry.contains(id));
        assertEquals(0, registry.size());
    }

    private static final class CollidingKey {
        private final String name;
        private final int number;

        CollidingKey(String name, int number) {
            this.name = name;
            this.number = number;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof CollidingKey)) return false;
            CollidingKey other = (CollidingKey) o;
            return number == other.number && name.equals(other.name);
        }

        @Override
        public int hashCode() {
            return 42;
        }
    }
}