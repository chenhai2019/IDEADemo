package com.cbh.com;

import java.util.Arrays;
import java.util.Random;

public class SortDemo {
    public static void main(String[] args) {
        demoInt();
        demoGeneric();
        System.out.println("All demos passed.");
    }

    private static void demoInt() {
        int n = 1000;
        int[] data = new int[n];
        Random r = new Random(42);
        for (int i = 0; i < n; i++) data[i] = r.nextInt(1000000) - 500000;

        int[] copy = Arrays.copyOf(data, data.length);
        IntroSort.sort(data);
        Arrays.sort(copy);
        if (!Arrays.equals(data, copy) || !IntroSort.isSorted(data)) {
            throw new AssertionError("Introsort (int[]) failed");
        }
        System.out.println("int[] sort ok, first=" + data[0] + ", last=" + data[data.length - 1]);
    }

    private static void demoGeneric() {
        int n = 1000;
        Integer[] data = new Integer[n];
        Random r = new Random(7);
        for (int i = 0; i < n; i++) data[i] = r.nextInt(1000000) - 500000;

        Integer[] copy = Arrays.copyOf(data, data.length);
        IntroSort.sort(data);
        Arrays.sort(copy);
        if (!Arrays.equals(data, copy) || !IntroSort.isSorted(data, Integer::compareTo)) {
            throw new AssertionError("Introsort (T[]) failed");
        }
        System.out.println("Integer[] sort ok, first=" + data[0] + ", last=" + data[data.length - 1]);
    }
}
