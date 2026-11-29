package org.example;

/**
 * A single node in my linked list.
 * Each node holds one piece of data and a link to the next node.
 */
public class MyNode<T> {

    private T data;          // the object stored in this node
    private MyNode<T> next;  // the next node in the list (null if this is the last one)

    public MyNode(T data) {
        this.data = data;
        this.next = null;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public MyNode<T> getNext() {
        return next;
    }

    public void setNext(MyNode<T> next) {
        this.next = next;
    }
}
