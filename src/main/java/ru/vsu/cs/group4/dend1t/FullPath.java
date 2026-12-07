package ru.vsu.cs.group4.dend1t;

import java.io.File;

public class FullPath {
    private File directory;

    public FullPath(String path) {
        this.directory = new File(path);
    }

    public FullPath(File directory) {
        this.directory = directory;
    }

    public FullPath(File parentDir, String name) {
        this.directory = new File(parentDir, name);
    }

    public FullPath add(String name) {
        return new FullPath(new File(this.directory, name));
    }

    public File getDirectory() {
        return directory;
    }

    public boolean createDirectory() {
        if (!directory.exists()) {
            return directory.mkdirs();
        }
        return true;
    }

    public boolean exists() {
        return directory.exists();
    }

    public String getPath() {
        return directory.getPath();
    }

    @Override
    public String toString() {
        return directory.getPath();
    }
}