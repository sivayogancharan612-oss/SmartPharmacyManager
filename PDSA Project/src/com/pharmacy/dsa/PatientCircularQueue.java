package com.pharmacy.dsa;

import com.pharmacy.model.PatientTicket;

/**
 * Custom Circular Queue (O(1) enqueue, dequeue, peek) for FIFO customer prescription queue.
 */
public class PatientCircularQueue {
    private PatientTicket[] buffer;
    private int front;
    private int rear;
    private int size;

    public PatientCircularQueue(int capacity) {
        int cap = Math.max(4, capacity);
        this.buffer = new PatientTicket[cap];
        this.front = 0;
        this.rear = 0;
        this.size = 0;
    }

    public PatientCircularQueue() {
        this(16);
    }

    public void enqueue(PatientTicket ticket) {
        if (ticket == null) {
            return;
        }
        if (size == buffer.length) {
            resize(buffer.length * 2);
        }
        buffer[rear] = ticket;
        rear = (rear + 1) % buffer.length;
        size++;
    }

    public PatientTicket dequeue() {
        if (isEmpty()) {
            return null;
        }
        PatientTicket ticket = buffer[front];
        buffer[front] = null;
        front = (front + 1) % buffer.length;
        size--;
        return ticket;
    }

    public PatientTicket peek() {
        if (isEmpty()) {
            return null;
        }
        return buffer[front];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public PatientTicket[] toArray() {
        PatientTicket[] result = new PatientTicket[size];
        for (int i = 0; i < size; i++) {
            result[i] = buffer[(front + i) % buffer.length];
        }
        return result;
    }

    private void resize(int newCapacity) {
        PatientTicket[] next = new PatientTicket[newCapacity];
        for (int i = 0; i < size; i++) {
            next[i] = buffer[(front + i) % buffer.length];
        }
        buffer = next;
        front = 0;
        rear = size;
    }
}
