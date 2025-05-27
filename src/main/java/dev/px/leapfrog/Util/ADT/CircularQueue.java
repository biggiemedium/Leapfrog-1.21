package dev.px.leapfrog.Util.ADT;

import java.util.AbstractQueue;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Queue;

/**
 * Circular queue just like from data stuctures I
 */
public class CircularQueue<E> extends AbstractQueue<E> implements Queue<E> {

    private final Object[] elements;
    private final int capacity;
    private int size = 0;
    private int head = 0;
    private int tail = 0;

    /**
     * Creates a new circular buffer with the specified capacity
     *
     * @param capacity maximum number of elements to hold
     */
    public CircularQueue(int capacity) {
        this.capacity = capacity;
        this.elements = new Object[capacity];
    }

    /**
     * Adds an element to the buffer, overwriting oldest element if full
     *
     * @param e element to add
     * @return always true as the buffer never rejects elements
     */
    @Override
    public boolean offer(E e) {
        if (e == null) {
            throw new NullPointerException("Element cannot be null");
        }

        elements[tail] = e;
        tail = (tail + 1) % capacity;

        if (size < capacity) {
            size++;
        } else {
            head = (head + 1) % capacity;
        }

        return true;
    }

    /**
     * Retrieves and removes the head of this queue
     *
     * @return the head of this queue, or null if empty
     */
    @Override
    @SuppressWarnings("unchecked")
    public E poll() {
        if (isEmpty()) {
            return null;
        }

        E result = (E) elements[head];
        elements[head] = null;
        head = (head + 1) % capacity;
        size--;

        return result;
    }

    /**
     * Retrieves but does not remove the head of this queue
     *
     * @return the head of this queue, or null if empty
     */
    @Override
    @SuppressWarnings("unchecked")
    public E peek() {
        if (isEmpty()) {
            return null;
        }
        return (E) elements[head];
    }

    /**
     * Returns an iterator over the elements in this queue
     *
     * @return an iterator over the elements in this queue
     */
    @Override
    public Iterator<E> iterator() {
        return new Iterator<E>() {
            private int index = 0;
            private int current = head;

            @Override
            public boolean hasNext() {
                return index < size;
            }

            @Override
            @SuppressWarnings("unchecked")
            public E next() {
                if (!hasNext()) {
                    throw new NoSuchElementException();
                }
                E result = (E) elements[current];
                current = (current + 1) % capacity;
                index++;
                return result;
            }
        };
    }

    /**
     * Returns the number of elements in this buffer
     *
     * @return the number of elements in this buffer
     */
    @Override
    public int size() {
        return size;
    }

    /**
     * Returns the capacity of this buffer
     *
     * @return the maximum number of elements this buffer can hold
     */
    public int capacity() {
        return capacity;
    }

    /**
     * Adds an element to the buffer, same as offer
     *
     * @param e element to add
     * @return always true
     */
    @Override
    public boolean add(E e) {
        return offer(e);
    }
}