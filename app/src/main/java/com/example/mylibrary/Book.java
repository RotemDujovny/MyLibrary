package com.example.mylibrary;

// ספר אחד, כמו שהוא נשמר במסמך books/current
public class Book {
    private String title;
    private String author;
    // Integer ולא int: אם השדה חסר במסמך, הערך יהיה null
    private Integer pages;
    private Integer pagesRead;

    // Firestore צריך בנאי ריק כדי ליצור אובייקט בטעינה
    public Book() { }

    public Book(String title, String author, Integer pages, Integer pagesRead) {
        this.title = title;
        this.author = author;
        this.pages = pages;
        this.pagesRead = pagesRead;
    }

    // שמות ה-getters קובעים את שמות השדות במסמך
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public Integer getPages() { return pages; }
    public Integer getPagesRead() { return pagesRead; }
}
