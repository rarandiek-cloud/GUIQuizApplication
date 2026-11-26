package com.quizapp.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Generic class that moves forwards and backwards through a list of items.
 * The quiz screen uses it as {@code QuestionNavigator<Question>} for the
 * Next / Previous buttons.
 *
 * @param <T> the type of item being navigated
 */
public class QuestionNavigator<T> {

    private final List<T> items;
    private int index;

    public QuestionNavigator(List<T> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Cannot navigate an empty list");
        }
        this.items = new ArrayList<>(items);
        this.index = 0;
    }

    public T current() {
        return items.get(index);
    }

    public boolean hasNext() {
        return index < items.size() - 1;
    }

    public boolean hasPrevious() {
        return index > 0;
    }

    public T next() {
        if (!hasNext()) {
            throw new IllegalStateException("Already at the last item");
        }
        return items.get(++index);
    }

    public T previous() {
        if (!hasPrevious()) {
            throw new IllegalStateException("Already at the first item");
        }
        return items.get(--index);
    }

    /** @return zero-based position of the current item */
    public int index() {
        return index;
    }

    public int size() {
        return items.size();
    }

    public List<T> getAll() {
        return List.copyOf(items);
    }
}
