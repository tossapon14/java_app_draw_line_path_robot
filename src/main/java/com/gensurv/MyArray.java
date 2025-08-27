package com.gensurv;

import java.awt.Point;
import java.util.Arrays;

public class MyArray {
    static public String[] arrayAddString(String arr[], String value) {
        int size = arr.length;
        String[] newArray = Arrays.copyOf(arr, size + 1);
        newArray[size] = value;
        return newArray;
    }

    static public int[] arrayAdd(int arr[], int value) {
        int size = arr.length;
        int[] newArray = Arrays.copyOf(arr, size + 1);
        newArray[size] = value;
        return newArray;
    }

    static public PointDouble[] arrayAdd(PointDouble arr[], PointDouble value) {
        if (value == null)
            return arr;
        int size = arr.length;
        PointDouble[] newArray = Arrays.copyOf(arr, size + 1);
        newArray[size] = value;
        return newArray;
    }

    static public PointDouble[] ArrowAdd(PointDouble arr[], PointDouble head, PointDouble tail, PointDouble newHead1,
            PointDouble newHead2) {
        if (head == null || tail == null)
            return arr;
        int size = arr.length;
        PointDouble[] newArray = Arrays.copyOf(arr, size + 4);
        newArray[size] = head;
        newArray[size + 1] = tail;
        newArray[size + 2] = newHead1;
        newArray[size + 3] = newHead2;
        return newArray;
    }

    static public PointDouble[] removeAt(PointDouble arr[], int removeAt) throws Exception {
        int arrLength = arr.length;
        PointDouble[] arr_new = new PointDouble[arrLength - 1];
        if (arrLength <= removeAt) {
            throw new Exception("Array remove Error. Remove at index out of bounds "+String.valueOf(removeAt));
        } else {
            for (int i = 0, k = 0; i < arrLength; i++) {
                if (i != removeAt) {
                    arr_new[k] = arr[i];
                    k++;
                }
            }
            return arr_new;
        }

    }

    static public Point[] ArrowAdd(Point arr[], Point head, Point tail, Point newHead1,
            Point newHead2) {
        if (head == null || tail == null)
            return arr;
        int size = arr.length;
        Point[] newArray = Arrays.copyOf(arr, size + 4);
        newArray[size] = head;
        newArray[size + 1] = tail;
        newArray[size + 2] = newHead1;
        newArray[size + 3] = newHead2;
        return newArray;
    }

    static public PointDouble[] arrayPop(PointDouble arr[]) {
        int i;

        // create a new array of size n+1
        if (arr.length == 0)
            return arr;
        PointDouble newarr[] = new PointDouble[arr.length - 1];
        for (i = 0; i < arr.length - 1; i++)
            newarr[i] = arr[i];

        return newarr;
    }

    static public PointDouble[] reverse(PointDouble a[], int n) {
        PointDouble[] b = new PointDouble[n];
        for (int i = 0, j = n; i < n; i++, j--) {
            b[j - 1] = a[i];
        }
        return b;

    }
}
