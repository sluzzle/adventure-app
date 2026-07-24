package com.adventurebook.dto.response;

import com.adventurebook.model.Section;
import com.adventurebook.model.SectionType;

import java.util.ArrayList;
import java.util.List;

public class SectionView {

    private String id;
    private String text;
    private SectionType type;
    private List<OptionView> options;

    public static SectionView from(Section section) {
        SectionView view = new SectionView();
        view.id = section.getId();
        view.text = section.getText();
        view.type = section.getType();
        List<OptionView> options = new ArrayList<>();
        for (int i = 0; i < section.getOptions().size(); i++) {
            options.add(new OptionView(i, section.getOptions().get(i).getDescription()));
        }
        view.options = options;
        return view;
    }

    public String getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public SectionType getType() {
        return type;
    }

    public List<OptionView> getOptions() {
        return options;
    }
}
