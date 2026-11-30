package org.example;

import java.util.Iterator;
import java.util.NoSuchElementException;

/** My own generic singly linked list, used for every list in the system. */
public class MyLinkedList<T> implements Iterable<T> {

    private MyNode<T> head; // first node
    private int size;

    public MyLinkedList() {
        head = null;
        size = 0;
    }

    /** Adds an item to the end of the list. */
    public void add(T item) {
        MyNode<T> newNode = new MyNode<>(item);

        if (head == null) {
            // empty list
            head = newNode;
        } else {
            // walk to the end and attach
            MyNode<T> current = head;
            while (current.getNext() != null) {
                current = current.getNext();
            }
            current.setNext(newNode);
        }
        size++;
    }

    /** Inserts an item at a given position (0 = front of the list). */
    public void add(int index, T item) {
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        MyNode<T> newNode = new MyNode<>(item);

        if (index == 0) {
            // insert at front
            newNode.setNext(head);
            head = newNode;
        } else {
            // find the node before the position
            MyNode<T> current = head;
            for (int i = 0; i < index - 1; i++) {
                current = current.getNext();
            }
            newNode.setNext(current.getNext());
            current.setNext(newNode);
        }
        size++;
    }

    /** Returns the item at a given position. */
    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        MyNode<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }
        return current.getData();
    }

    /** Removes the item at a given position and returns it. */
    public T removeAt(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        T removed;
        if (index == 0) {
            // remove head
            removed = head.getData();
            head = head.getNext();
        } else {
            // skip over the node
            MyNode<T> current = head;
            for (int i = 0; i < index - 1; i++) {
                current = current.getNext();
            }
            removed = current.getNext().getData();
            current.setNext(current.getNext().getNext());
        }
        size--;
        return removed;
    }

    /** Removes this exact object (==). Returns true if found. */
    public boolean remove(T item) {
        if (head == null) {
            return false;
        }

        // item is the head
        if (head.getData() == item) {
            head = head.getNext();
            size--;
            return true;
        }

        MyNode<T> current = head;
        while (current.getNext() != null) {
            if (current.getNext().getData() == item) {
                current.setNext(current.getNext().getNext());
                size--;
                return true;
            }
            current = current.getNext();
        }
        return false; // not found
    }

    /** Position of the object, or -1 if not found. */
    public int indexOf(T item) {
        MyNode<T> current = head;
        int index = 0;
        while (current != null) {
            if (current.getData() == item) {
                return index;
            }
            current = current.getNext();
            index++;
        }
        return -1;
    }

    public boolean contains(T item) {
        return indexOf(item) != -1;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        head = null;
        size = 0;
    }

    /** Allows for-each loops. */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private MyNode<T> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public T next() {
                if (current == null) {
                    throw new NoSuchElementException();
                }
                T data = current.getData();
                current = current.getNext();
                return data;
            }
        };
    }
}
