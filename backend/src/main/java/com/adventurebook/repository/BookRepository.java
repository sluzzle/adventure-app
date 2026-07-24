package com.adventurebook.repository;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import jakarta.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Repository;

import com.adventurebook.model.Book;
import com.adventurebook.validation.BookValidator;
import tools.jackson.databind.ObjectMapper;

@Repository
public class BookRepository {

    private static final Logger log = LoggerFactory.getLogger(BookRepository.class);

    private final ObjectMapper objectMapper;
    private final BookValidator bookValidator;

    @Value("${adventure-book.books-location}")
    private String booksLocation;

    private final Map<String, Book> booksById = Collections.synchronizedMap(new LinkedHashMap<>());

    public BookRepository(ObjectMapper objectMapper, BookValidator bookValidator) {
        this.objectMapper = objectMapper;
        this.bookValidator = bookValidator;
    }

    @PostConstruct
    public void loadBooksFromClasspath() {
        PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        Resource[] resources;
        try {
            resources = resolver.getResources(booksLocation);
        } catch (IOException e) {
            log.error("Could not scan {} for book files: {}", booksLocation, e.getMessage());
            return;
        }

        for (Resource resource : resources) {
            String fileName = resource.getFilename();
            String bookId = toBookId(fileName);
            try (InputStream in = resource.getInputStream()) {
                Book book = objectMapper.readValue(in, Book.class);
                book.setId(bookId);
                applyValidation(book);
                addInternal(book);
                log.info("Loaded book '{}' (id={}) - valid={}", book.getTitle(), bookId, book.isValid());
            } catch (Exception e) {
                Book invalidStub = new Book();
                invalidStub.setId(bookId);
                invalidStub.setTitle(fileName == null ? bookId : fileName);
                invalidStub.setValid(false);
                invalidStub.setValidationErrors(
                        Collections.singletonList("Could not parse book file: " + e.getMessage()));
                addInternal(invalidStub);
                log.warn("Failed to load book from {}: {}", fileName, e.getMessage());
            }
        }
    }

    private void applyValidation(Book book) {
        List<String> errors = bookValidator.validate(book);
        book.setValidationErrors(errors);
        book.setValid(errors.isEmpty());
    }

    private void addInternal(Book book) {
        booksById.put(book.getId(), book);
    }

    private String toBookId(String fileName) {
        if (fileName == null) {
            return "book-" + System.nanoTime();
        }
        return fileName.replaceAll("(?i)\\.json$", "");
    }

    public List<Book> findAll() {
        synchronized (booksById) {
            return new ArrayList<>(booksById.values());
        }
    }

    public Book findById(String id) {
        return booksById.get(id);
    }

    public boolean existsById(String id) {
        return booksById.containsKey(id);
    }

    public Book addBook(Book book, String id) {
        book.setId(id);
        applyValidation(book);
        addInternal(book);
        return book;
    }
}
