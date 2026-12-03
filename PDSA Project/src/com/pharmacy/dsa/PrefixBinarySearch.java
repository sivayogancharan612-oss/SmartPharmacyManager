package com.pharmacy.dsa;

import com.pharmacy.model.MedicineBatch;

/**
 * Custom Binary Search (O(log n + k)) returning all medicines matching a typed name prefix.
 */
public class PrefixBinarySearch {

    private PrefixBinarySearch() {
    }

    /**
     * Searches the given batches for drug names starting with the specified prefix.
     * Sorts by NAME via MergeSorter first if needed, then performs lower-bound binary search.
     */
    public static MedicineBatch[] searchByPrefix(MedicineBatch[] batches, String prefix) {
        if (batches == null || batches.length == 0) {
            return new MedicineBatch[0];
        }
        MedicineBatch[] sorted = MergeSorter.sort(batches, MergeSorter.SortBy.NAME);
        if (prefix == null || prefix.trim().isEmpty()) {
            return sorted;
        }

        String lowerPrefix = prefix.trim().toLowerCase();
        int firstIdx = findLowerBound(sorted, lowerPrefix);
        if (firstIdx == -1) {
            return new MedicineBatch[0];
        }

        int count = 0;
        int idx = firstIdx;
        while (idx < sorted.length && sorted[idx].getDrugName().toLowerCase().startsWith(lowerPrefix)) {
            count++;
            idx++;
        }

        MedicineBatch[] matches = new MedicineBatch[count];
        for (int i = 0; i < count; i++) {
            matches[i] = sorted[firstIdx + i];
        }
        return matches;
    }

    private static int findLowerBound(MedicineBatch[] sorted, String lowerPrefix) {
        int low = 0;
        int high = sorted.length - 1;
        int result = -1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            String midName = sorted[mid].getDrugName().toLowerCase();
            if (midName.startsWith(lowerPrefix)) {
                result = mid;
                high = mid - 1;
            } else if (midName.compareTo(lowerPrefix) < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return result;
    }
}
