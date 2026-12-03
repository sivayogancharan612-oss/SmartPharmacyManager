package com.pharmacy.dsa;

import com.pharmacy.model.MedicineBatch;

/**
 * Custom recursive Merge Sort (O(n log n)) for MedicineBatch arrays.
 */
public class MergeSorter {

    public enum SortBy {
        EXPIRY,
        PRICE,
        STOCK,
        NAME
    }

    private MergeSorter() {
    }

    /**
     * Returns a new sorted MedicineBatch[] without mutating the input array.
     */
    public static MedicineBatch[] sort(MedicineBatch[] input, SortBy criteria) {
        if (input == null || input.length == 0) {
            return new MedicineBatch[0];
        }
        MedicineBatch[] copy = new MedicineBatch[input.length];
        for (int i = 0; i < input.length; i++) {
            copy[i] = input[i];
        }
        if (copy.length > 1) {
            MedicineBatch[] temp = new MedicineBatch[copy.length];
            mergeSort(copy, temp, 0, copy.length - 1, criteria);
        }
        return copy;
    }

    private static void mergeSort(MedicineBatch[] arr, MedicineBatch[] temp, int left, int right, SortBy criteria) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(arr, temp, left, mid, criteria);
        mergeSort(arr, temp, mid + 1, right, criteria);
        merge(arr, temp, left, mid, right, criteria);
    }

    private static void merge(MedicineBatch[] arr, MedicineBatch[] temp, int left, int mid, int right, SortBy criteria) {
        for (int i = left; i <= right; i++) {
            temp[i] = arr[i];
        }
        int i = left;
        int j = mid + 1;
        int k = left;

        while (i <= mid && j <= right) {
            if (compare(temp[i], temp[j], criteria) <= 0) {
                arr[k++] = temp[i++];
            } else {
                arr[k++] = temp[j++];
            }
        }
        while (i <= mid) {
            arr[k++] = temp[i++];
        }
        while (j <= right) {
            arr[k++] = temp[j++];
        }
    }

    private static int compare(MedicineBatch a, MedicineBatch b, SortBy criteria) {
        switch (criteria) {
            case EXPIRY:
                return Integer.compare(a.getDaysUntilExpiry(), b.getDaysUntilExpiry());
            case PRICE:
                return Double.compare(a.getUnitPrice(), b.getUnitPrice());
            case STOCK:
                return Integer.compare(a.getStockQty(), b.getStockQty());
            case NAME:
            default:
                return a.getDrugName().compareToIgnoreCase(b.getDrugName());
        }
    }
}
