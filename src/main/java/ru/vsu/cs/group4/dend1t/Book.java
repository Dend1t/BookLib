package ru.vsu.cs.group4.dend1t;

import java.util.Arrays;

public class Book {
    private String title;
    private String author;
    private String[] tags;

    public Book(String title, String author, String[] tags) {
        this.title = title;
        this.author = author;
        this.tags = tags;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String[] getTags() {
        return tags;
    }

    public void setTags(String[] tags) {
        this.tags = tags;
    }

    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"title\": \"").append(title).append("\",\n");
        sb.append("  \"author\": \"").append(author).append("\",\n");
        sb.append("  \"tags\": [");
        if (tags != null) {
            for (int i = 0; i < tags.length; i++) {
                sb.append("\"").append(tags[i]).append("\"");
                if (i < tags.length - 1) {
                    sb.append(", ");
                }
            }
        }
        sb.append("]\n");
        sb.append("}");
        return sb.toString();
    }

    @Override
    public String toString() {
        return "Book{title='" + title + "', author='" + author + "', tags=" + Arrays.toString(tags) + "}";
    }
}