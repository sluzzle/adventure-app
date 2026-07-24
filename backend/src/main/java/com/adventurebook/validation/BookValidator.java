package com.adventurebook.validation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Component;

import com.adventurebook.model.Book;
import com.adventurebook.model.Option;
import com.adventurebook.model.Section;
import com.adventurebook.model.SectionType;

@Component
public class BookValidator {

    public List<String> validate(Book book) {
        List<String> errors = new ArrayList<>();

        if (book.getSections() == null || book.getSections().isEmpty()) {
            errors.add("Book has no sections.");
            return errors;
        }

        List<Section> sections = book.getSections();
        Set<String> knownIds = validateSectionIds(sections, errors);
        validateBeginAndEnd(sections, errors);
        validateOptionsAndReferences(sections, knownIds, errors);

        return errors;
    }

    private Set<String> validateSectionIds(List<Section> sections, List<String> errors) {
        Map<String, Integer> idCounts = new HashMap<>();
        for (Section section : sections) {
            if (section.getId() == null || section.getId().trim().isEmpty()) {
                errors.add("A section is missing its id.");
                continue;
            }
            idCounts.merge(section.getId(), 1, Integer::sum);
        }
        idCounts.forEach((id, count) -> {
            if (count > 1) {
                errors.add("Duplicate section id '" + id + "' is used " + count + " times.");
            }
        });
        return idCounts.keySet();
    }

    private void validateBeginAndEnd(List<Section> sections, List<String> errors) {
        long beginCount = sections.stream().filter(s -> s.getType() == SectionType.BEGIN).count();
        if (beginCount == 0) {
            errors.add("Book has no BEGIN section.");
        } else if (beginCount > 1) {
            errors.add("Book has " + beginCount + " BEGIN sections; only one is allowed.");
        }

        long endCount = sections.stream().filter(s -> s.getType() == SectionType.END).count();
        if (endCount == 0) {
            errors.add("Book has no END section.");
        }
    }

    private void validateOptionsAndReferences(List<Section> sections, Set<String> knownIds, List<String> errors) {
        for (Section section : sections) {
            if (section.getType() != SectionType.END && section.getOptions().isEmpty()) {
                errors.add("Section '" + section.getId() + "' (" + section.getType() + ") has no options.");
            }

            for (Option o : section.getOptions()) {
                if (o.getGotoId() == null || !knownIds.contains(o.getGotoId())) {
                    errors.add("Section '" + section.getId() + "' has an option (\"" + o.getDescription()
                            + "\") pointing to unknown section id '" + o.getGotoId() + "'.");
                }
            }
        }
    }
}
