package org.example;

import java.util.Iterator;
import java.util.NoSuchElementException;

// NOTES
// It is a chain of nodes. Each node holds one item and a link to the next node.
// head -> [A] -> [B] -> [C] -> null
// <T> means it can hold any type (Campsite, Plot, Booking, etc.)
public class MyLinkedList<T> implements Iterable<T> {

    private MyNode<T> head; // the first node (null when the list is empty)
    private int size;       // how many items are in the list

    // A new list starts empty
    public MyLinkedList() {
        head = null;
        size = 0;
    }

    // Adds an item to the end of the list
    public void add(T item) {
        MyNode<T> newNode = new MyNode<>(item);

        if (head == null) {
            // list is empty, so the new node becomes the head
            head = newNode;
        } else {
            // start at the head and keep moving until we reach the last node
            MyNode<T> current = head;
            while (current.getNext() != null) {
                current = current.getNext();
            }
            // link the last node to the new node
            current.setNext(newNode);
        }
        size++;
    }

    // Inserts an item at a given position (0 = front of the list)
    public void add(int index, T item) {
        // stop if the position doesn't exist
        if (index < 0 || index > size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        MyNode<T> newNode = new MyNode<>(item);

        if (index == 0) {
            // new node points to the old head, then becomes the head
            newNode.setNext(head);
            head = newNode;
        } else {
            // move to the node just before the position
            MyNode<T> current = head;
            for (int i = 0; i < index - 1; i++) {
                current = current.getNext();
            }
            // link the new node in between: current -> newNode -> (old next)
            newNode.setNext(current.getNext());
            current.setNext(newNode);
        }
        size++;
    }

    // Returns the item at a given position
    public T get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        // start at the head and move forward 'index' times
        MyNode<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }
        return current.getData();
    }

    // Removes the item at a given position and returns it
    public T removeAt(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }

        T removed;
        if (index == 0) {
            // removing the first item: the second node becomes the head
            removed = head.getData();
            head = head.getNext();
        } else {
            // move to the node just before the one to remove
            MyNode<T> current = head;
            for (int i = 0; i < index - 1; i++) {
                current = current.getNext();
            }
            removed = current.getNext().getData();
            // skip over the removed node so it drops out of the chain
            current.setNext(current.getNext().getNext());
        }
        size--;
        return removed;
    }

    // Removes this exact object (uses ==). Returns true if it was found
    public boolean remove(T item) {
        if (head == null) {
            return false; // list is empty
        }

        // the item is the first node
        if (head.getData() == item) {
            head = head.getNext();
            size--;
            return true;
        }

        // look at each next node until we find the item
        MyNode<T> current = head;
        while (current.getNext() != null) {
            if (current.getNext().getData() == item) {
                // skip over it to remove it
                current.setNext(current.getNext().getNext());
                size--;
                return true;
            }
            current = current.getNext();
        }
        return false; // not found
    }

    // Returns the position of the object, or -1 if not found
    public int indexOf(T item) {
        MyNode<T> current = head;
        int index = 0;
        // walk through the list, counting as we go
        while (current != null) {
            if (current.getData() == item) {
                return index;
            }
            current = current.getNext();
            index++;
        }
        return -1;
    }

    // True if the object is in the list
    public boolean contains(T item) {
        return indexOf(item) != -1;
    }

    // Number of items in the list
    public int size() {
        return size;
    }

    // True if the list has no items
    public boolean isEmpty() {
        return size == 0;
    }

    // Empties the list (no head means no nodes)
    public void clear() {
        head = null;
        size = 0;
    }

    // Lets the list be used in for-each loops, e.g. for (Plot p : plots)
    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private MyNode<T> current = head; // start at the first node

            // more items left if we haven't reached the end
            @Override
            public boolean hasNext() {
                return current != null;
            }

            // return the current item and move to the next node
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
