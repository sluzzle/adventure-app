package com.adventurebook.dto.response;

import com.adventurebook.model.Book;
import com.adventurebook.model.Difficulty;

import java.util.ArrayList;
import java.util.List;

public class BookSummaryDto {

    private String id;
    private String title;
    private String author;
    private Difficulty difficulty;
    private List<String> categories;
    private int sectionCount;
    private boolean valid;

    public static BookSummaryDto from(Book book) {
        BookSummaryDto dto = new BookSummaryDto();
        dto.id = book.getId();
        dto.title = book.getTitle();
        dto.author = book.getAuthor();
        dto.difficulty = book.getDifficulty();
        dto.categories = new ArrayList<>(book.getCategories());
        dto.sectionCount = book.getSections().size();
        dto.valid = book.isValid();
        return dto;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public List<String> getCategories() {
        return categories;
    }

    public int getSectionCount() {
        return sectionCount;
    }

    public boolean isValid() {
        return valid;
    }
}
