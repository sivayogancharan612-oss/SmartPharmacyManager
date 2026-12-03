package com.pharmacy.dsa;

import com.pharmacy.model.SaleRecord;

/**
 * Custom Doubly Linked List (O(1) insert, O(n) bidirectional traversal)
 * for pharmacy sales audit history.
 */
public class SalesDoublyLinkedList {

    private static class Node {
        final SaleRecord data;
        Node prev;
        Node next;

        Node(SaleRecord data) {
            this.data = data;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    public SalesDoublyLinkedList() {
        this.head = null;
        this.tail = null;
        this.size = 0;
    }

    /**
     * Appends a SaleRecord to the tail in O(1).
     */
    public void addLast(SaleRecord record) {
        if (record == null) {
            return;
        }
        Node node = new Node(record);
        if (tail == null) {
            head = node;
            tail = node;
        } else {
            tail.next = node;
            node.prev = tail;
            tail = node;
        }
        size++;
    }

    /**
     * Traverses from tail to head (Newest-First) in O(n).
     */
    public SaleRecord[] getNewestFirst() {
        SaleRecord[] result = new SaleRecord[size];
        Node curr = tail;
        int idx = 0;
        while (curr != null) {
            result[idx++] = curr.data;
            curr = curr.prev;
        }
        return result;
    }

    /**
     * Traverses from head to tail (Oldest-First) in O(n).
     */
    public SaleRecord[] getOldestFirst() {
        SaleRecord[] result = new SaleRecord[size];
        Node curr = head;
        int idx = 0;
        while (curr != null) {
            result[idx++] = curr.data;
            curr = curr.next;
        }
        return result;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }
}
