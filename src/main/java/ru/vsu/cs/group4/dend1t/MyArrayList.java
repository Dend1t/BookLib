package ru.vsu.cs.group4.dend1t;

public class MyArrayList<E> {
    private E[] data = (E[]) new Object[10];
    private int size = 0;

    public void add(E element) {
        if (size == data.length) {
            E[] newData = (E[]) new Object[data.length * 2];
            System.arraycopy(data, 0, newData, 0, data.length);
            data = newData;
        }
        data[size++] = element;
    }

    public E get(int index) {
        return data[index];
    }

    public int size() {
        return size;
    }
}