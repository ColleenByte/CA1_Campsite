package org.example;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * My own generic singly linked list.
 * This is used instead of ArrayList/LinkedList for every list in the system.
 * It implements Iterable so I can use it in a for-each loop
 * (Iterable is not part of the Collection interface so it is allowed).
 */
public class MyLinkedList<T> implements Iterable<T> {

    private MyNode<T> head; // first node in the list
    private int size;       // how many items are in the list

    public MyLinkedList() {
        head = null;
        size = 0;
    }

    /** Adds an item to the end of the list. */
    public void add(T item) {
        MyNode<T> newNode = new MyNode<>(item);

        if (head == null) {
            // list is empty so the new node becomes the head
            head = newNode;
        } else {
            // walk to the last node and attach the new node after it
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
            // inserting at the front
            newNode.setNext(head);
            head = newNode;
        } else {
            // find the node just before the position we want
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
            // removing the head, so the second node becomes the head
            removed = head.getData();
            head = head.getNext();
        } else {
            // find the node before the one we want to remove and skip over it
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

    /**
     * Removes a specific object from the list.
     * Returns true if it was found and removed.
     * (Uses == so it removes that exact object.)
     */
    public boolean remove(T item) {
        if (head == null) {
            return false;
        }

        // special case: the item is the head
        if (head.getData() == item) {
            head = head.getNext();
            size--;
            return true;
        }

        // otherwise look through the rest of the list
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

    /** Returns the position of an object in the list, or -1 if it isn't there. */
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

    /** Returns true if the object is in the list. */
    public boolean contains(T item) {
        return indexOf(item) != -1;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    /** Empties the list. */
    public void clear() {
        head = null;
        size = 0;
    }

    /** Lets me use "for (T item : list)" loops. */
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
