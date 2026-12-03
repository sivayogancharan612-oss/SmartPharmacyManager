package com.pharmacy.dsa;

import com.pharmacy.model.ActionRecord;

/**
 * Custom array-based Stack (O(1) push, pop, isEmpty, clear)
 * used as undoStack and redoStack for POS billing cart actions.
 */
public class ActionStack {
    private ActionRecord[] data;
    private int top;

    public ActionStack(int initialCapacity) {
        this.data = new ActionRecord[Math.max(8, initialCapacity)];
        this.top = -1;
    }

    public ActionStack() {
        this(16);
    }

    public void push(ActionRecord record) {
        if (record == null) {
            return;
        }
        if (top + 1 == data.length) {
            ActionRecord[] next = new ActionRecord[data.length * 2];
            for (int i = 0; i <= top; i++) {
                next[i] = data[i];
            }
            data = next;
        }
        data[++top] = record;
    }

    public ActionRecord pop() {
        if (isEmpty()) {
            return null;
        }
        ActionRecord item = data[top];
        data[top--] = null;
        return item;
    }

    public ActionRecord peek() {
        if (isEmpty()) {
            return null;
        }
        return data[top];
    }

    public boolean isEmpty() {
        return top < 0;
    }

    public int size() {
        return top + 1;
    }

    public void clear() {
        for (int i = 0; i <= top; i++) {
            data[i] = null;
        }
        top = -1;
    }
}
