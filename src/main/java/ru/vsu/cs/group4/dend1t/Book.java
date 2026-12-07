package ru.vsu.cs.group4.dend1t;

public class Book {
    private String title;
    private String author;
    private String[]  tags;

    public Book(String title, String author, String[] tags){
        this.title = title;
        this.author = author;
        this.tags = tags;
    }
    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }
}
