package com.cbh.com;

import java.util.Arrays;
import java.util.Comparator;

/**
 * An introspective sort implementation (quicksort + heapsort fallback + insertion sort for small ranges).
 *
 * - For large partitions we use quicksort with median-of-three pivot selection.
 * - We track recursion depth; when it exceeds a threshold (2 * floor(log2(n))), we fall back to heapsort
 *   to guarantee O(n log n) worst-case performance.
 * - For small partitions (size <= 16), we use insertion sort which is faster for tiny ranges.
 *
 * This class provides overloads for primitive int arrays and for generic arrays using a Comparator.
 */
public final class IntroSort {
    private static final int INSERTION_SORT_THRESHOLD = 16;

    private IntroSort() {}

    // -------------- int[] versions --------------

    public static void sort(int[] array) {
        if (array == null || array.length <= 1) return;
        int depthLimit = 2 * floorLog2(array.length);
        introSort(array, 0, array.length - 1, depthLimit);
    }

    private static void introSort(int[] a, int left, int right, int depthLimit) {
        while (right - left > INSERTION_SORT_THRESHOLD) {
            if (depthLimit == 0) {
                heapSort(a, left, right);
                return;
            }
            depthLimit--;
            int pivotIndex = partitionAroundMedianOfThree(a, left, right);
            // Tail-call elimination: recurse into smaller part first, then iterate into the larger
            if (pivotIndex - left < right - pivotIndex) {
                introSort(a, left, pivotIndex - 1, depthLimit);
                left = pivotIndex + 1;
            } else {
                introSort(a, pivotIndex + 1, right, depthLimit);
                right = pivotIndex - 1;
            }
        }
        insertionSort(a, left, right);
    }

    private static int partitionAroundMedianOfThree(int[] a, int left, int right) {
        int mid = (left + right) >>> 1;
        // Order left, mid, right
        if (a[mid] < a[left]) swap(a, left, mid);
        if (a[right] < a[left]) swap(a, left, right);
        if (a[right] < a[mid]) swap(a, mid, right);
        int pivot = a[mid];
        // Move pivot near right-1 to partition
        swap(a, mid, right - 1);
        int i = left;
        int j = right - 1;
        while (true) {
            while (a[++i] < pivot) {}
            while (a[--j] > pivot) {}
            if (i >= j) break;
            swap(a, i, j);
        }
        swap(a, i, right - 1); // restore pivot
        return i;
    }

    private static void insertionSort(int[] a, int left, int right) {
        for (int i = left + 1; i <= right; i++) {
            int v = a[i];
            int j = i - 1;
            while (j >= left && a[j] > v) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = v;
        }
    }

    private static void heapSort(int[] a, int left, int right) {
        int n = right - left + 1;
        // Build heap
        for (int i = (n >>> 1) - 1; i >= 0; i--) {
            siftDown(a, i, n, left);
        }
        // Extract
        for (int end = n - 1; end > 0; end--) {
            swap(a, left, left + end);
            siftDown(a, 0, end, left);
        }
    }

    private static void siftDown(int[] a, int root, int size, int offset) {
        int value = a[offset + root];
        int half = size >>> 1; // nodes with children
        while (root < half) {
            int child = (root << 1) + 1;
            int childIndex = offset + child;
            int rightIndex = childIndex + 1;
            int bestChild = childIndex;
            if (rightIndex < offset + size && a[childIndex] < a[rightIndex]) {
                bestChild = rightIndex;
            }
            if (value >= a[bestChild]) break;
            a[offset + root] = a[bestChild];
            root = bestChild - offset;
        }
        a[offset + root] = value;
    }

    private static void swap(int[] a, int i, int j) {
        int t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    // -------------- Generic versions --------------

    public static <T extends Comparable<? super T>> void sort(T[] array) {
        sort(array, Comparator.naturalOrder());
    }

    public static <T> void sort(T[] array, Comparator<? super T> comparator) {
        if (array == null || array.length <= 1) return;
        int depthLimit = 2 * floorLog2(array.length);
        introSort(array, 0, array.length - 1, depthLimit, comparator);
    }

    private static <T> void introSort(T[] a, int left, int right, int depthLimit, Comparator<? super T> c) {
        while (right - left > INSERTION_SORT_THRESHOLD) {
            if (depthLimit == 0) {
                heapSort(a, left, right, c);
                return;
            }
            depthLimit--;
            int pivotIndex = partitionAroundMedianOfThree(a, left, right, c);
            if (pivotIndex - left < right - pivotIndex) {
                introSort(a, left, pivotIndex - 1, depthLimit, c);
                left = pivotIndex + 1;
            } else {
                introSort(a, pivotIndex + 1, right, depthLimit, c);
                right = pivotIndex - 1;
            }
        }
        insertionSort(a, left, right, c);
    }

    private static <T> int partitionAroundMedianOfThree(T[] a, int left, int right, Comparator<? super T> c) {
        int mid = (left + right) >>> 1;
        // Order left, mid, right
        if (c.compare(a[mid], a[left]) < 0) swap(a, left, mid);
        if (c.compare(a[right], a[left]) < 0) swap(a, left, right);
        if (c.compare(a[right], a[mid]) < 0) swap(a, mid, right);
        T pivot = a[mid];
        swap(a, mid, right - 1);
        int i = left;
        int j = right - 1;
        while (true) {
            while (c.compare(a[++i], pivot) < 0) {}
            while (c.compare(a[--j], pivot) > 0) {}
            if (i >= j) break;
            swap(a, i, j);
        }
        swap(a, i, right - 1);
        return i;
    }

    private static <T> void insertionSort(T[] a, int left, int right, Comparator<? super T> c) {
        for (int i = left + 1; i <= right; i++) {
            T v = a[i];
            int j = i - 1;
            while (j >= left && c.compare(a[j], v) > 0) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = v;
        }
    }

    private static <T> void heapSort(T[] a, int left, int right, Comparator<? super T> c) {
        int n = right - left + 1;
        for (int i = (n >>> 1) - 1; i >= 0; i--) {
            siftDown(a, i, n, left, c);
        }
        for (int end = n - 1; end > 0; end--) {
            swap(a, left, left + end);
            siftDown(a, 0, end, left, c);
        }
    }

    private static <T> void siftDown(T[] a, int root, int size, int offset, Comparator<? super T> c) {
        T value = a[offset + root];
        int half = size >>> 1;
        while (root < half) {
            int child = (root << 1) + 1;
            int childIndex = offset + child;
            int rightIndex = childIndex + 1;
            int bestChild = childIndex;
            if (rightIndex < offset + size && c.compare(a[childIndex], a[rightIndex]) < 0) {
                bestChild = rightIndex;
            }
            if (c.compare(value, a[bestChild]) >= 0) break;
            a[offset + root] = a[bestChild];
            root = bestChild - offset;
        }
        a[offset + root] = value;
    }

    private static <T> void swap(T[] a, int i, int j) {
        T t = a[i];
        a[i] = a[j];
        a[j] = t;
    }

    private static int floorLog2(int n) {
        int r = 0;
        while (n > 1) {
            n >>>= 1;
            r++;
        }
        return r;
    }

    // Simple helper for self-checks during demo
    static boolean isSorted(int[] a) {
        for (int i = 1; i < a.length; i++) if (a[i-1] > a[i]) return false;
        return true;
    }

    static <T> boolean isSorted(T[] a, Comparator<? super T> c) {
        for (int i = 1; i < a.length; i++) if (c.compare(a[i-1], a[i]) > 0) return false;
        return true;
    }
}
