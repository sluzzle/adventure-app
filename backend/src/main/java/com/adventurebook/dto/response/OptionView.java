package com.adventurebook.dto.response;

public class OptionView {

    private int index;
    private String description;

    public OptionView(int index, String description) {
        this.index = index;
        this.description = description;
    }

    public int getIndex() {
        return index;
    }

    public String getDescription() {
        return description;
    }
}
