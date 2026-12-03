package com.pharmacy.dsa;

import com.pharmacy.model.MedicineBatch;

/**
 * Custom array-based Min-Heap Priority Queue ordered by inverted riskScore
 * so the highest-risk (most urgent FEFO) batch surfaces at the root in O(log n).
 */
public class ExpiryMinHeap {
    private MedicineBatch[] heap;
    private int size;

    public ExpiryMinHeap(int initialCapacity) {
        int cap = Math.max(8, initialCapacity);
        this.heap = new MedicineBatch[cap];
        this.size = 0;
    }

    public ExpiryMinHeap() {
        this(16);
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public void clear() {
        for (int i = 0; i < size; i++) {
            heap[i] = null;
        }
        size = 0;
    }

    /**
     * Inserts a MedicineBatch into the heap in O(log n).
     */
    public void insert(MedicineBatch batch) {
        if (batch == null) {
            return;
        }
        ensureCapacity();
        heap[size] = batch;
        siftUp(size);
        size++;
    }

    /**
     * Returns the highest-priority (highest riskScore) batch without removing it in O(1).
     */
    public MedicineBatch peek() {
        if (size == 0) {
            return null;
        }
        return heap[0];
    }

    /**
     * Extracts and returns the highest-priority batch in O(log n).
     */
    public MedicineBatch extractMin() {
        if (size == 0) {
            return null;
        }
        MedicineBatch top = heap[0];
        size--;
        heap[0] = heap[size];
        heap[size] = null;
        if (size > 0) {
            siftDown(0);
        }
        return top;
    }

    /**
     * Rebuilds the heap in-place in O(n) after batch risk scores change.
     */
    public void rebuildFrom(MedicineBatch[] batches) {
        clear();
        if (batches == null) {
            return;
        }
        for (int i = 0; i < batches.length; i++) {
            if (batches[i] != null && batches[i].getStockQty() > 0) {
                ensureCapacity();
                heap[size++] = batches[i];
            }
        }
        for (int i = (size / 2) - 1; i >= 0; i--) {
            siftDown(i);
        }
    }

    /**
     * Returns a non-destructive sorted snapshot from highest riskScore to lowest in O(n log n).
     */
    public MedicineBatch[] getSortedSnapshot() {
        ExpiryMinHeap copy = new ExpiryMinHeap(Math.max(8, size));
        for (int i = 0; i < size; i++) {
            copy.heap[i] = this.heap[i];
        }
        copy.size = this.size;

        MedicineBatch[] result = new MedicineBatch[size];
        for (int i = 0; i < result.length; i++) {
            result[i] = copy.extractMin();
        }
        return result;
    }

    private void siftUp(int idx) {
        int current = idx;
        while (current > 0) {
            int parent = (current - 1) / 2;
            if (hasHigherPriority(heap[current], heap[parent])) {
                swap(current, parent);
                current = parent;
            } else {
                break;
            }
        }
    }

    private void siftDown(int idx) {
        int current = idx;
        while (true) {
            int left = 2 * current + 1;
            int right = 2 * current + 2;
            int best = current;

            if (left < size && hasHigherPriority(heap[left], heap[best])) {
                best = left;
            }
            if (right < size && hasHigherPriority(heap[right], heap[best])) {
                best = right;
            }
            if (best != current) {
                swap(current, best);
                current = best;
            } else {
                break;
            }
        }
    }

    /**
     * Min-heap key is -riskScore, so higher riskScore has higher priority.
     */
    private boolean hasHigherPriority(MedicineBatch a, MedicineBatch b) {
        if (a.getRiskScore() != b.getRiskScore()) {
            return a.getRiskScore() > b.getRiskScore();
        }
        return a.getDaysUntilExpiry() < b.getDaysUntilExpiry();
    }

    private void swap(int i, int j) {
        MedicineBatch tmp = heap[i];
        heap[i] = heap[j];
        heap[j] = tmp;
    }

    private void ensureCapacity() {
        if (size == heap.length) {
            MedicineBatch[] next = new MedicineBatch[heap.length * 2];
            for (int i = 0; i < size; i++) {
                next[i] = heap[i];
            }
            heap = next;
        }
    }
}
