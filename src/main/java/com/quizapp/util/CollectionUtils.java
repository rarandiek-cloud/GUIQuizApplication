package com.quizapp.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Reusable generic helper methods.
 */
public final class CollectionUtils {

    private CollectionUtils() {
    }

    /**
     * Groups a list of items by a key, keeping the original order.
     * Example: {@code groupBy(questions, Question::getTopic)}.
     */
    public static <T, K> Map<K, List<T>> groupBy(List<T> items, Function<T, K> keyExtractor) {
        Map<K, List<T>> groups = new LinkedHashMap<>();
        for (T item : items) {
            groups.computeIfAbsent(keyExtractor.apply(item), k -> new ArrayList<>()).add(item);
        }
        return groups;
    }

    /**
     * Counts the items that match a condition.
     */
    public static <T> int countMatching(Iterable<T> items, Predicate<? super T> condition) {
        int count = 0;
        for (T item : items) {
            if (condition.test(item)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Returns the value if it is not null, otherwise throws an
     * {@link IllegalArgumentException} with the given message.
     */
    public static <T> T requireNonNull(T value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
        return value;
    }
}
