package ru.vsu.cs.group4.dend1t;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class FileManager {

    public static <T> void saveStorageInfo(Storage<T> storage) {
        if (storage.getFullPath() == null) {
            return;
        }
        storage.getFullPath().createDirectory();
        File infoFile = new File(storage.getFullPath().getDirectory(), "storage.json");
        String desc = storage.getDescription() == null ? "" : storage.getDescription();
        String json = "{\n"
                + "  \"id\": " + storage.getId() + ",\n"
                + "  \"name\": \"" + storage.getName() + "\",\n"
                + "  \"description\": \"" + desc + "\",\n"
                + "  \"reserved\": " + storage.isReserved() + ",\n"
                + "  \"lastStorage\": " + storage.isLastStorage() + ",\n"
                + "  \"fullPath\": \"" + storage.getFullPath().getPath() + "\"\n"
                + "}";
        writeToFile(infoFile, json);
    }

    public static <T> void saveItem(Storage<T> storage, T thing) {
        if (storage.getFullPath() == null || thing == null) {
            return;
        }
        storage.getFullPath().createDirectory();
        String fileName = getItemFileName(thing);
        String content = String.valueOf(thing);
        if (thing instanceof Book) {
            content = ((Book) thing).toJson();
        }
        File jsonFile = new File(storage.getFullPath().getDirectory(), fileName);
        writeToFile(jsonFile, content);
    }

    public static <T> void deleteItem(Storage<T> storage, T target) {
        if (target == null || storage.getFullPath() == null) {
            return;
        }
        String fileName = getItemFileName(target);
        File jsonFile = new File(storage.getFullPath().getDirectory(), fileName);
        jsonFile.delete();
    }

    public static <T> void editBookTitle(Storage<T> storage, String newTitle) {
        T target = storage.getDepot() != null ? storage.getDepot() : storage.getReservedFor();
        if (target instanceof Book) {
            deleteItem(storage, target);
            ((Book) target).setTitle(newTitle);
            saveItem(storage, target);
        }
    }

    public static <T> void editBookAuthor(Storage<T> storage, String newAuthor) {
        T target = storage.getDepot() != null ? storage.getDepot() : storage.getReservedFor();
        if (target instanceof Book) {
            deleteItem(storage, target);
            ((Book) target).setAuthor(newAuthor);
            saveItem(storage, target);
        }
    }

    public static <T> void editBookTags(Storage<T> storage, String[] newTags) {
        T target = storage.getDepot() != null ? storage.getDepot() : storage.getReservedFor();
        if (target instanceof Book) {
            ((Book) target).setTags(newTags);
            saveItem(storage, target);
        }
    }

    private static <T> String getItemFileName(T item) {
        if (item instanceof Book) {
            Book book = (Book) item;
            return book.getTitle() + ":" + book.getAuthor() + ".json";
        }
        return "UNKNOWN";
    }

    private static void writeToFile(File file, String content) {
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(content);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}