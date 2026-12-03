package com.pharmacy.dsa;

import com.pharmacy.model.MedicineBatch;

/**
 * Custom resizable array for storing MedicineBatch records without java.util collections.
 */
public class MedicineDynamicList {
    private MedicineBatch[] data;
    private int size;

    public MedicineDynamicList(int initialCapacity) {
        this.data = new MedicineBatch[Math.max(8, initialCapacity)];
        this.size = 0;
    }

    public MedicineDynamicList() {
        this(16);
    }

    public void add(MedicineBatch batch) {
        if (batch == null) {
            return;
        }
        if (size == data.length) {
            MedicineBatch[] next = new MedicineBatch[data.length * 2];
            for (int i = 0; i < size; i++) {
                next[i] = data[i];
            }
            data = next;
        }
        data[size++] = batch;
    }

    public MedicineBatch get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        }
        return data[index];
    }

    public MedicineBatch remove(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
        }
        MedicineBatch removed = data[index];
        for (int i = index; i < size - 1; i++) {
            data[i] = data[i + 1];
        }
        data[--size] = null;
        return removed;
    }

    public boolean removeByBatchId(String batchId) {
        if (batchId == null) {
            return false;
        }
        for (int i = 0; i < size; i++) {
            if (batchId.equalsIgnoreCase(data[i].getBatchId())) {
                remove(i);
                return true;
            }
        }
        return false;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public MedicineBatch[] toArray() {
        MedicineBatch[] result = new MedicineBatch[size];
        for (int i = 0; i < size; i++) {
            result[i] = data[i];
        }
        return result;
    }
}
