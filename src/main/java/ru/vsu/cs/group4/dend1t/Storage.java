//Вспомогательные файлы

package ru.vsu.cs.group4.dend1t;

import java.io.IOException;
import java.io.File;

public class Storage<T> {
    private File baseDir = new File("storage");
    private Cell root;

    public Storage() {
    }

    public Storage(String baseDirPath) {
        this.baseDir = new File(baseDirPath);
    }

    public File getBaseDir() {
        return baseDir;
    }

    public Cell getRoot() {
        return root;
    }

    public void setRoot(Cell root) {
        this.root = root;
        if (this.root != null) {
            this.root.parent = null;
            this.root.updateSubtreePaths();
        }
    }

    public Cell findById(Integer id) {
        return findByIdRecursive(root, id);
    }

    private Cell findByIdRecursive(Cell current, Integer id) {
        if (current == null) {
            return null;
        }
        if (current.getCellId().equals(id)) {
            return current;
        }
        Cell child = current.firstChild;
        while (child != null) {
            Cell found = findByIdRecursive(child, id);
            if (found != null) {
                return found;
            }
            child = child.nextSibling;
        }
        return null;
    }

    public class Cell {
        private final Integer cellId;
        private String name;
        private String description;
        public T depot = null;
        private T reservedFor = null;
        private boolean reserved = false;
        private boolean lastCell = true;

        private Cell parent;
        private Cell firstChild;
        private Cell nextSibling;
        private Cell prevSibling;
        private Cell lastChild;
        private int childAmount;

        private FullPath fullPath;

        public Cell(Integer cellId, String name, String description) {
            this.cellId = cellId;
            this.name = name;
            this.description = description;
            this.fullPath = generateFullPath();
        }

        public Cell(Integer cellId, String name, boolean reserved) {
            this.cellId = cellId;
            this.name = name;
            this.reserved = reserved;
            this.lastCell = true;
            this.fullPath = generateFullPath();
        }

        public void addChildLast(Cell child) {
            addChildAt(childAmount, child);
        }

        public void addChildFirst(Cell child) {
            addChildAt(0, child);
        }

        public void addChildAt(int index, Cell child) {
            if (index < 0 || index > childAmount) {
                System.out.println("Индекс за границами размера. Index: " + index + ", Size: " + childAmount);
            }

            Cell existing = this.firstChild;
            while (existing != null) {
                if (existing.name != null && existing.name.equals(child.name)) {
                    System.out.println("Папка с таким названием уже существует");
                    return;
                }
                existing = existing.nextSibling;
            }

            child.parent = this;
            child.updateSubtreePaths();
            this.lastCell = false;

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
                Cell current = getChildAt(index);
                Cell prev = current.prevSibling;

                child.prevSibling = prev;
                child.nextSibling = current;

                prev.nextSibling = child;
                current.prevSibling = child;
            }

            childAmount++;
        }

        public Cell removeChildAt(int index) {
            if (index < 0 || index >= childAmount) {
                return null;
            }

            Cell toRemove = getChildAt(index);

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
                this.lastCell = true;
            }

            return toRemove;
        }

        public Cell getChildAt(int index) {
            if (index < 0 || index >= childAmount) {
                return null;
            }

            Cell current;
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

        public MyArrayList<Cell> getChildren() {
            MyArrayList<Cell> list = new MyArrayList<>();
            Cell current = firstChild;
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

        private void updateSubtreePaths() {
            this.fullPath = generateFullPath();
            this.fullPath.createDirectory();
            Cell current = firstChild;
            while (current != null) {
                current.updateSubtreePaths();
                current = current.nextSibling;
            }
        }

        public void place(T thing) {
            if (this.reserved || this.depot != null) {
                System.out.println("Ячейка уже занята");
                return;
            }

            this.reservedFor = thing;
            this.depot = thing;
            this.reserved = true;
            this.fullPath.createDirectory();

            String fileName = "data.json";
            if (thing instanceof Book) {
                Book book = (Book) thing;
                fileName = book.getTitle() + ":" + book.getAuthor() + ".json";
            }

            File jsonFile = new File(this.fullPath.getDirectory(), fileName);
            try {
                jsonFile.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        public T take() {
            T item = this.depot;
            this.depot = null;
            return item;
        }

        public T pop() {
            T item = this.depot;
            T target = item != null ? item : this.reservedFor;

            if (target != null && this.fullPath != null) {
                String fileName = "data.json";
                if (target instanceof Book) {
                    Book book = (Book) target;
                    fileName = book.getTitle() + ":" + book.getAuthor() + ".json";
                }
                File jsonFile = new File(this.fullPath.getDirectory(), fileName);
                jsonFile.delete();
            }

            this.depot = null;
            this.reservedFor = null;
            this.reserved = false;
            return item;
        }

        public boolean isEmpty() {
            return this.depot == null && this.reserved;
        }

        public T getReservedFor() {
            return reservedFor;
        }

        public Integer getCellId() {
            return cellId;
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

        public boolean isLastCell() {
            return lastCell;
        }

        public Cell getParent() {
            return parent;
        }

        public int getChildAmount() {
            return childAmount;
        }

        public FullPath getFullPath() {
            return fullPath;
        }
    }
}