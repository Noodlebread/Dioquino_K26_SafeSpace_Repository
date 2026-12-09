package safespace.Data;

import java.util.Iterator;
import java.util.NoSuchElementException;



public class CustomDynamicArray<E> implements Iterable<E> {
    
    private Object[] data;
    private int size;
    private int capacity;

    private static final int DEFAULT_CAPACITY = 20;

    public CustomDynamicArray() {
        
        this.capacity = DEFAULT_CAPACITY;
        this.size = 0;
        this.data = new Object[DEFAULT_CAPACITY];
    }


    
    @SuppressWarnings("unchecked")
    public E get(int index) {
        checkBounds(index);
        return (E) data[index];
    }


    
    
    public void add(E element) {
        if (size == capacity) {
            resize(capacity * 2);
        }
        data[size] = element;
        size++;
    }

    
    
    
    @SuppressWarnings("unchecked")
    public E remove(int index) {
        checkBounds(index);
        E removedElement = (E) data[index];

        for (int i = index; i < size - 1; i++) {
            data[i] = data[i + 1];
        }
        data[size - 1] = null;
        size--;

        if (size > 0 && size == capacity / 4 && capacity / 2 >= DEFAULT_CAPACITY) {
            resize(capacity / 2);
        }

        return removedElement;
    }

    
    
    
    private void resize(int newCapacity) {
        Object[] newArray = new Object[newCapacity];
        for (int i = 0; i < size; i++) {
            newArray[i] = data[i];
        }
        this.data = newArray;
        this.capacity = newCapacity;
    }

    
    public int getSize() {
        return size;
    }


    
    public int getCapacity() {
        return capacity;
    }


    
    private void checkBounds(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }


    
    @Override
    public Iterator<E> iterator() {
        return new Iterator<>() {
            private int currentIndex = 0;

            @Override
            public boolean hasNext() {
                return currentIndex < size;
            }

            @SuppressWarnings("unchecked")
            @Override
            public E next() {
                if (!hasNext()) throw new NoSuchElementException();
                return (E) data[currentIndex++];
            }
        };
    }
}