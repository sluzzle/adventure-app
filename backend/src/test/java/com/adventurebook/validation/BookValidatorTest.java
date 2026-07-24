package com.adventurebook.validation;

import com.adventurebook.model.Book;
import com.adventurebook.model.Difficulty;
import com.adventurebook.model.Option;
import com.adventurebook.model.Section;
import com.adventurebook.model.SectionType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookValidatorTest {

    private final BookValidator validator = new BookValidator();

    private Section section(String id, SectionType type, Option... options) {
        Section s = new Section();
        s.setId(id);
        s.setText("text-" + id);
        s.setType(type);
        s.setOptions(new ArrayList<>(Arrays.asList(options)));
        return s;
    }

    private Option option(String description, String gotoId) {
        return new Option(description, gotoId, null);
    }

    private Book book(Section... sections) {
        Book book = new Book();
        book.setTitle("Test Book");
        book.setAuthor("Test Author");
        book.setDifficulty(Difficulty.EASY);
        book.setSections(new ArrayList<>(Arrays.asList(sections)));
        return book;
    }

    @Test
    void validBookHasNoErrors() {
        Book book = book(
                section("1", SectionType.BEGIN, option("go", "2")),
                section("2", SectionType.END)
        );
        List<String> errors = validator.validate(book);
        assertTrue(errors.isEmpty(), "expected no errors but got: " + errors);
    }

    @Test
    void bookWithNoBeginIsInvalid() {
        Book book = book(
                section("1", SectionType.NODE, option("go", "2")),
                section("2", SectionType.END)
        );
        List<String> errors = validator.validate(book);
        assertTrue(errors.stream().anyMatch(e -> e.contains("no BEGIN")));
    }

    @Test
    void bookWithMultipleBeginsIsInvalid() {
        Book book = book(
                section("1", SectionType.BEGIN, option("go", "3")),
                section("2", SectionType.BEGIN, option("go", "3")),
                section("3", SectionType.END)
        );
        List<String> errors = validator.validate(book);
        assertTrue(errors.stream().anyMatch(e -> e.contains("BEGIN sections")));
    }

    @Test
    void bookWithNoEndIsInvalid() {
        Book book = book(
                section("1", SectionType.BEGIN, option("go", "2")),
                section("2", SectionType.NODE, option("loop", "1"))
        );
        List<String> errors = validator.validate(book);
        assertTrue(errors.stream().anyMatch(e -> e.contains("no END")));
    }

    @Test
    void bookWithInvalidGotoIdIsInvalid() {
        Book book = book(
                section("1", SectionType.BEGIN, option("go", "999")),
                section("2", SectionType.END)
        );
        List<String> errors = validator.validate(book);
        assertTrue(errors.stream().anyMatch(e -> e.contains("unknown section id '999'")));
    }

    @Test
    void nonEndingSectionWithNoOptionsIsInvalid() {
        Book book = book(
                section("1", SectionType.BEGIN, option("go", "2")),
                section("2", SectionType.END),
                section("3", SectionType.NODE)
        );
        List<String> errors = validator.validate(book);
        assertTrue(errors.stream().anyMatch(e -> e.contains("'3'") && e.contains("no options")));
    }

    @Test
    void duplicateSectionIdsAreFlagged() {
        Book book = book(
                section("1", SectionType.BEGIN, option("go", "2")),
                section("2", SectionType.END),
                section("2", SectionType.END)
        );
        List<String> errors = validator.validate(book);
        assertTrue(errors.stream().anyMatch(e -> e.contains("Duplicate section id")));
    }

    @Test
    void samplePirateAndCavernShapeIsInvalidDueToUnreachableNodeWithoutOptions() {
        Book book = book(
                section("1", SectionType.BEGIN, option("go", "2")),
                section("2", SectionType.END),
                section("666", SectionType.NODE)
        );
        List<String> errors = validator.validate(book);
        assertEquals(1, errors.size());
        assertTrue(errors.get(0).contains("666"));
    }
}
