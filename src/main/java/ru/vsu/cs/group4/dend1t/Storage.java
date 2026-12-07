package ru.vsu.cs.group4.dend1t;

import java.io.File;

public class Storage<T> {
    private final Integer id;
    private String name;
    private String description;
    private T depot = null;
    private T reservedFor = null;
    private boolean reserved = false;
    private boolean lastStorage = true;

    private Storage<T> parent;
    private Storage<T> firstChild;
    private Storage<T> nextSibling;
    private Storage<T> prevSibling;
    private Storage<T> lastChild;
    private int childAmount;

    private File baseDir = new File("storage");
    private FullPath fullPath;

    public Storage(String baseDirPath, Integer id, String name, String description) {
        this.baseDir = new File(baseDirPath);
        this.id = id;
        this.name = name;
        this.description = description;
        this.fullPath = generateFullPath();
        FileManager.saveStorageInfo(this);
    }

    public Storage(Integer id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.fullPath = generateFullPath();
    }

    public Storage(Integer id, String name, boolean reserved) {
        this.id = id;
        this.name = name;
        this.reserved = reserved;
        this.lastStorage = true;
        this.fullPath = generateFullPath();
    }

    public Storage<T> findById(Integer targetId) {
        if (this.id.equals(targetId)) {
            return this;
        }
        Storage<T> current = firstChild;
        while (current != null) {
            Storage<T> found = current.findById(targetId);
            if (found != null) {
                return found;
            }
            current = current.nextSibling;
        }
        return null;
    }

    public void addChildLast(Storage<T> child) {
        addChildAt(childAmount, child);
    }

    public void addChildFirst(Storage<T> child) {
        addChildAt(0, child);
    }

    public void addChildAt(int index, Storage<T> child) {
        if (index < 0 || index > childAmount) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + childAmount);
        }

        Storage<T> existing = this.firstChild;
        while (existing != null) {
            if (existing.name != null && existing.name.equals(child.name)) {
                System.out.println("Папка с таким названием уже существует");
                return;
            }
            existing = existing.nextSibling;
        }

        child.parent = this;
        child.updateSubtreePaths();
        this.lastStorage = false;
        FileManager.saveStorageInfo(this);

        if (childAmount == 0) {
            child.prevSibling = null;
            child.nextSibling = null;
            this.firstChild = child;
            this.lastChild = child;
        } else if (index == 0) {
            child.prevSibling = null;
            child.nextSibling = this.firstChild;
            this.firstChild.prevSibling = child;
            this.firstChild = child;
        } else if (index == childAmount) {
            child.prevSibling = this.lastChild;
            child.nextSibling = null;
            this.lastChild.nextSibling = child;
            this.lastChild = child;
        } else {
            Storage<T> current = getChildAt(index);
            Storage<T> prev = current.prevSibling;

            child.prevSibling = prev;
            child.nextSibling = current;

            prev.nextSibling = child;
            current.prevSibling = child;
        }

        childAmount++;
    }

    public Storage<T> removeChildAt(int index) {
        if (index < 0 || index >= childAmount) {
            return null;
        }

        Storage<T> toRemove = getChildAt(index);

        if (childAmount == 1) {
            this.firstChild = null;
            this.lastChild = null;
        } else if (index == 0) {
            this.firstChild = toRemove.nextSibling;
            this.firstChild.prevSibling = null;
        } else if (index == childAmount - 1) {
            this.lastChild = toRemove.prevSibling;
            this.lastChild.nextSibling = null;
        } else {
            toRemove.prevSibling.nextSibling = toRemove.nextSibling;
            toRemove.nextSibling.prevSibling = toRemove.prevSibling;
        }

        toRemove.parent = null;
        toRemove.prevSibling = null;
        toRemove.nextSibling = null;
        childAmount--;

        if (childAmount == 0) {
            this.lastStorage = true;
        }

        FileManager.saveStorageInfo(this);
        return toRemove;
    }

    public Storage<T> getChildAt(int index) {
        if (index < 0 || index >= childAmount) {
            return null;
        }

        Storage<T> current;
        if (index < childAmount / 2) {
            current = this.firstChild;
            for (int i = 0; i < index; i++) {
                current = current.nextSibling;
            }
        } else {
            current = this.lastChild;
            for (int i = childAmount - 1; i > index; i--) {
                current = current.prevSibling;
            }
        }
        return current;
    }

    public MyArrayList<Storage<T>> getChildren() {
        MyArrayList<Storage<T>> list = new MyArrayList<>();
        Storage<T> current = firstChild;
        while (current != null) {
            list.add(current);
            current = current.nextSibling;
        }
        return list;
    }

    public FullPath generateFullPath() {
        if (parent == null) {
            return new FullPath(baseDir, name);
        }
        return parent.generateFullPath().add(name);
    }

    public void updateSubtreePaths() {
        this.fullPath = generateFullPath();
        FileManager.saveStorageInfo(this);
        Storage<T> current = firstChild;
        while (current != null) {
            current.updateSubtreePaths();
            current = current.nextSibling;
        }
    }

    public void place(T thing) {
        if (this.reserved || this.depot != null) {
            System.out.println("Хранилище уже занято");
            return;
        }

        this.reservedFor = thing;
        this.depot = thing;
        this.reserved = true;
        FileManager.saveStorageInfo(this);
        FileManager.saveItem(this, thing);
    }

    public T take() {
        T item = this.depot;
        this.depot = null;
        return item;
    }

    public T pop() {
        T item = this.depot;
        T target = item != null ? item : this.reservedFor;
        FileManager.deleteItem(this, target);

        this.depot = null;
        this.reservedFor = null;
        this.reserved = false;
        FileManager.saveStorageInfo(this);
        return item;
    }

    public boolean isEmpty() {
        return this.depot == null;
    }

    public T getReservedFor() {
        return reservedFor;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public T getDepot() {
        return depot;
    }

    public boolean isReserved() {
        return reserved;
    }

    public boolean isLastStorage() {
        return lastStorage;
    }

    public Storage<T> getParent() {
        return parent;
    }

    public int getChildAmount() {
        return childAmount;
    }

    public FullPath getFullPath() {
        return fullPath;
    }
}