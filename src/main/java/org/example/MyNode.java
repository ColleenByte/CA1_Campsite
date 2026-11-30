package org.example;

/** A node in my linked list: data plus a link to the next node. */
public class MyNode<T> {

    private T data;
    private MyNode<T> next;  // null if last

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
