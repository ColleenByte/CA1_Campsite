package org.example;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for my custom linked list.
 */
public class MyLinkedListTest {

    private MyLinkedList<String> list;

    @Before
    public void setUp() {
        list = new MyLinkedList<>();
    }

    @Test
    public void newListIsEmpty() {
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void addPutsItemsAtTheEnd() {
        list.add("A");
        list.add("B");
        list.add("C");
        assertEquals(3, list.size());
        assertEquals("A", list.get(0));
        assertEquals("C", list.get(2));
    }

    @Test
    public void addAtIndexInsertsInTheRightPlace() {
        list.add("A");
        list.add("C");
        list.add(1, "B");  // middle
        list.add(0, "Z");  // front
        list.add(4, "D");  // end
        assertEquals("Z", list.get(0));
        assertEquals("A", list.get(1));
        assertEquals("B", list.get(2));
        assertEquals("C", list.get(3));
        assertEquals("D", list.get(4));
    }

    @Test
    public void removeAtRemovesHeadMiddleAndEnd() {
        list.add("A");
        list.add("B");
        list.add("C");
        list.add("D");
        assertEquals("A", list.removeAt(0));
        assertEquals("C", list.removeAt(1));
        assertEquals("D", list.removeAt(1));
        assertEquals(1, list.size());
        assertEquals("B", list.get(0));
    }

    @Test
    public void removeObjectReturnsFalseIfNotThere() {
        String a = "A";
        list.add(a);
        assertTrue(list.remove(a));
        assertFalse(list.remove(a));
        assertTrue(list.isEmpty());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void getWithBadIndexThrows() {
        list.add("A");
        list.get(5);
    }

    @Test
    public void forEachLoopVisitsEveryItemInOrder() {
        list.add("A");
        list.add("B");
        list.add("C");
        String result = "";
        for (String s : list) {
            result += s;
        }
        assertEquals("ABC", result);
    }

    @Test
    public void clearEmptiesTheList() {
        list.add("A");
        list.add("B");
        list.clear();
        assertTrue(list.isEmpty());
        assertFalse(list.iterator().hasNext());
    }
}
