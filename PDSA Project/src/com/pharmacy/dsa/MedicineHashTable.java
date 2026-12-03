package com.pharmacy.dsa;

import com.pharmacy.model.MedicineBatch;

/**
 * Custom Hash Table with Separate Chaining & Polynomial Rolling Hash (O(1) average)
 * for instant lookup of MedicineBatch and rack location by batchId.
 */
public class MedicineHashTable {

    private static class HashNode {
        final String key;
        MedicineBatch value;
        HashNode next;

        HashNode(String key, MedicineBatch value, HashNode next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private HashNode[] buckets;
    private int size;

    public MedicineHashTable(int initialCapacity) {
        int cap = Math.max(16, initialCapacity);
        this.buckets = new HashNode[cap];
        this.size = 0;
    }

    public MedicineHashTable() {
        this(32);
    }

    /**
     * Polynomial Rolling Hash over uppercase key characters.
     */
    private int hash(String key, int capacity) {
        String normalized = key.trim().toUpperCase();
        long h = 0;
        long base = 31;
        for (int i = 0; i < normalized.length(); i++) {
            h = (h * base + normalized.charAt(i)) & 0x7FFFFFFFL;
        }
        return (int) (h % capacity);
    }

    public void put(String batchId, MedicineBatch batch) {
        if (batchId == null || batch == null) {
            return;
        }
        String key = batchId.trim().toUpperCase();
        if ((double) (size + 1) / buckets.length > 0.75) {
            rehash();
        }
        int idx = hash(key, buckets.length);
        HashNode curr = buckets[idx];
        while (curr != null) {
            if (curr.key.equals(key)) {
                curr.value = batch;
                return;
            }
            curr = curr.next;
        }
        buckets[idx] = new HashNode(key, batch, buckets[idx]);
        size++;
    }

    public MedicineBatch get(String batchId) {
        if (batchId == null || batchId.trim().isEmpty()) {
            return null;
        }
        String key = batchId.trim().toUpperCase();
        int idx = hash(key, buckets.length);
        HashNode curr = buckets[idx];
        while (curr != null) {
            if (curr.key.equals(key)) {
                return curr.value;
            }
            curr = curr.next;
        }
        return null;
    }

    public String getRackLocation(String batchId) {
        MedicineBatch found = get(batchId);
        return found != null ? found.getRackLocation() : null;
    }

    public boolean containsKey(String batchId) {
        return get(batchId) != null;
    }

    public MedicineBatch remove(String batchId) {
        if (batchId == null || batchId.trim().isEmpty()) {
            return null;
        }
        String key = batchId.trim().toUpperCase();
        int idx = hash(key, buckets.length);
        HashNode curr = buckets[idx];
        HashNode prev = null;
        while (curr != null) {
            if (curr.key.equals(key)) {
                if (prev == null) {
                    buckets[idx] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                size--;
                return curr.value;
            }
            prev = curr;
            curr = curr.next;
        }
        return null;
    }

    public int size() {
        return size;
    }

    private void rehash() {
        HashNode[] oldBuckets = buckets;
        buckets = new HashNode[oldBuckets.length * 2];
        for (int i = 0; i < oldBuckets.length; i++) {
            HashNode curr = oldBuckets[i];
            while (curr != null) {
                HashNode next = curr.next;
                int newIdx = hash(curr.key, buckets.length);
                curr.next = buckets[newIdx];
                buckets[newIdx] = curr;
                curr = next;
            }
        }
    }
}
