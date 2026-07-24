package com.adventurebook.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Book {

    private String id;
    private String title;
    private String author;
    private Difficulty difficulty;
    private Set<String> categories = new LinkedHashSet<>();
    private List<Section> sections = new ArrayList<>();

    private boolean valid = true;
    private List<String> validationErrors = new ArrayList<>();

    @JsonIgnore
    private Map<String, Section> sectionIndex;

    public Book() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public Set<String> getCategories() {
        return categories;
    }

    public void setCategories(Set<String> categories) {
        this.categories = categories == null ? new LinkedHashSet<>() : categories;
    }

    public List<Section> getSections() {
        return sections == null ? Collections.emptyList() : sections;
    }

    public void setSections(List<Section> sections) {
        this.sections = sections == null ? new ArrayList<>() : sections;
        this.sectionIndex = null;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public List<String> getValidationErrors() {
        return validationErrors;
    }

    public void setValidationErrors(List<String> validationErrors) {
        this.validationErrors = validationErrors == null ? new ArrayList<>() : validationErrors;
    }

    public Section findSection(String sectionId) {
        if (sectionIndex == null) {
            Map<String, Section> index = new HashMap<>();
            for (Section s : getSections()) {
                if (s.getId() != null) {
                    index.put(s.getId(), s);
                }
            }
            this.sectionIndex = index;
        }
        return sectionIndex.get(sectionId);
    }

    public Section findBeginSection() {
        for (Section s : getSections()) {
            if (s.getType() == SectionType.BEGIN) {
                return s;
            }
        }
        return null;
    }
}
