package hospital.util;

import java.util.Comparator;

/** My own implementation of insertion sort (not taken from algs4). */
public class InsertionSort {
    public static <T> void sort(T[] a, Comparator<T> comparator) {
        for (int i = 1; i < a.length; i++) {
            T current = a[i];
            int j = i - 1;
            // shift bigger elements one step to the right
            while (j >= 0 && comparator.compare(a[j], current) > 0) {
                a[j + 1] = a[j];
                j--;
            }
            a[j + 1] = current;
        }
    }
}
