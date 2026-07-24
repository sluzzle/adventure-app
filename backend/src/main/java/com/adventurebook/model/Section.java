package com.adventurebook.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Section {

    private String id;
    private String text;
    private SectionType type;
    private List<Option> options;

    public Section() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public SectionType getType() {
        return type;
    }

    public void setType(SectionType type) {
        this.type = type;
    }

    public List<Option> getOptions() {
        return options == null ? Collections.emptyList() : options;
    }

    public void setOptions(List<Option> options) {
        this.options = options == null ? new ArrayList<>() : options;
    }
}
