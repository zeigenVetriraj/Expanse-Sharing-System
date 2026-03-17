package com.splitpay.service.smartpay;

import java.util.Arrays;

public class MinHeap {
    Usr[] arr;
    int size;
    public MinHeap(int n){
        arr = new Usr[n];
        size = 0;
    }

    public void swap(int i, int j){
        Usr temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }
    public void insert(Usr value){
        arr[size] = value;
        heapifyUp(size);
        size++;
    }
    private void heapifyUp(int child){
        if(child==0) return;
        int parent = (child - 1) / 2;

        if(arr[child].getAmount() < arr[parent].getAmount()){
            swap(child, parent);
            heapifyUp(parent);
        }
    }

    public Usr pop(){
        if(size==0) throw new ArrayIndexOutOfBoundsException("Heap Empty");

        Usr removed = arr[0];

        arr[0] = arr[size - 1];
        arr[size - 1] = null;
        size--;

        heapifyDown(0);

        return removed;
    }
    private void heapifyDown(int i){
        int lc = 2 * i + 1;
        int rc = 2 * i + 2;

        if(lc>=size)return;

        int smallest = lc;

        if (rc < size && arr[rc].getAmount() < arr[lc].getAmount()) {
            smallest = rc;
        }

        if (arr[i].getAmount() > arr[smallest].getAmount()) {
            swap(i, smallest);
            heapifyDown(smallest);
        }
    }

    public String toString(){
        return Arrays.toString(Arrays.copyOf(arr, size));
    }
    public Usr[] getArr(){
        return Arrays.copyOf(arr, size);
    }
    public void getArray(int s){
        System.out.println(Arrays.toString(Arrays.copyOf(arr,s)));
    }
    public boolean isEmpty(){
        return size==0;
    }
}

