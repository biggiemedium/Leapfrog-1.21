package dev.px.leapfrog.Util.ADT;

import org.jetbrains.annotations.NotNull;

import java.util.AbstractQueue;
import java.util.Deque;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class CircularDequeue<E> extends AbstractQueue<E> implements Deque<E> {
    private final Object[] elements;
    private final int capacity;
    private int size = 0;
    private int head = 0;
    private int tail = 0;

    public CircularDequeue(int capacity) {
        this.capacity = capacity;
        this.elements = new Object[capacity];
    }

    // Add to the end (like offer in Queue)
    @Override
    public boolean offer(E e) {
        return offerLast(e);
    }

    // Add to the end of deque
    @Override
    public boolean offerLast(E e) {
        if (e == null) throw new NullPointerException();
        elements[tail] = e;
        tail = (tail + 1) % capacity;
        if (size < capacity) {
            size++;
        } else {
            head = (head + 1) % capacity; // evict oldest
        }
        return true;
    }

    @Override
    public E removeFirst() {
        E result = pollFirst();
        if (result == null) throw new NoSuchElementException();
        return result;
    }

    @Override
    public E removeLast() {
        E result = pollLast();
        if (result == null) throw new NoSuchElementException();
        return result;
    }

    // Add to the front of deque
    @Override
    public void addFirst(E e) {
        if (e == null) throw new NullPointerException();
        head = (head - 1 + capacity) % capacity;
        elements[head] = e;
        if (size < capacity) {
            size++;
        } else {
            tail = (tail - 1 + capacity) % capacity; // evict last
        }
    }

    @Override
    public void addLast(E e) {
        if (!offerLast(e)) throw new IllegalStateException("Deque full");
    }

    @Override
    public boolean offerFirst(E e) {
        if (e == null) throw new NullPointerException();
        head = (head - 1 + capacity) % capacity;
        elements[head] = e;
        if (size < capacity) {
            size++;
        } else {
            tail = (tail - 1 + capacity) % capacity; // evict last
        }
        return true;
    }

    @Override
    public E getFirst() {
        if (isEmpty()) throw new NoSuchElementException();
        return (E) elements[head];
    }

    @Override
    public E getLast() {
        if (isEmpty()) throw new NoSuchElementException();
        int lastIndex = (tail - 1 + capacity) % capacity;
        return (E) elements[lastIndex];
    }

    @Override
    public E poll() {
        return pollFirst();
    }

    @Override
    public E pollFirst() {
        if (isEmpty()) return null;
        E result = (E) elements[head];
        elements[head] = null;
        head = (head + 1) % capacity;
        size--;
        return result;
    }

    @Override
    public E pollLast() {
        if (isEmpty()) return null;
        tail = (tail - 1 + capacity) % capacity;
        E result = (E) elements[tail];
        elements[tail] = null;
        size--;
        return result;
    }

    @Override
    public E peek() {
        return peekFirst();
    }

    @Override
    public void push(E e) {
        addFirst(e);
    }

    @Override
    public E pop() {
        return removeFirst();
    }

    @Override
    public E peekFirst() {
        if (isEmpty()) return null;
        return (E) elements[head];
    }

    @Override
    public E peekLast() {
        if (isEmpty()) return null;
        int lastIndex = (tail - 1 + capacity) % capacity;
        return (E) elements[lastIndex];
    }

    @Override
    public boolean removeFirstOccurrence(Object o) {
        if (o == null) return false;
        int index = head;
        for (int i = 0; i < size; i++) {
            if (o.equals(elements[index])) {
                removeAt(index);
                return true;
            }
            index = (index + 1) % capacity;
        }
        return false;
    }

    @Override
    public boolean removeLastOccurrence(Object o) {
        if (o == null) return false;
        int index = (tail - 1 + capacity) % capacity;
        for (int i = 0; i < size; i++) {
            if (o.equals(elements[index])) {
                removeAt(index);
                return true;
            }
            index = (index - 1 + capacity) % capacity;
        }
        return false;
    }

    // Helper method to remove element at a specific index
    private void removeAt(int index) {
        if (index == head) {
            pollFirst();
        } else if (index == (tail - 1 + capacity) % capacity) {
            pollLast();
        } else {
            // Shift elements to fill the gap
            // Determine which direction requires fewer shifts
            int distanceFromHead = (index - head + capacity) % capacity;
            int distanceFromTail = (tail - index + capacity) % capacity;

            if (distanceFromHead < distanceFromTail) {
                // Shift from head forward
                int current = index;
                while (current != head) {
                    int prev = (current - 1 + capacity) % capacity;
                    elements[current] = elements[prev];
                    current = prev;
                }
                elements[head] = null;
                head = (head + 1) % capacity;
            } else {
                // Shift from tail backward
                int current = index;
                int next;
                while (current != (tail - 1 + capacity) % capacity) {
                    next = (current + 1) % capacity;
                    elements[current] = elements[next];
                    current = next;
                }
                tail = (tail - 1 + capacity) % capacity;
                elements[tail] = null;
            }
            size--;
        }
    }

    @Override
    public int size() {
        return size;
    }

    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {
            private int index = 0;
            private int current = head;

            @Override
            public boolean hasNext() {
                return index < size;
            }

            @Override
            @SuppressWarnings("unchecked")
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                E result = (E) elements[current];
                current = (current + 1) % capacity;
                index++;
                return result;
            }
        };
    }

    @Override
    public @NotNull Iterator<E> descendingIterator() {
        return new Iterator<>() {
            private int index = 0;
            private int current = (tail - 1 + capacity) % capacity;

            @Override
            public boolean hasNext() {
                return index < size;
            }

            @Override
            @SuppressWarnings("unchecked")
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                E result = (E) elements[current];
                current = (current - 1 + capacity) % capacity;
                index++;
                return result;
            }
        };
    }
}
