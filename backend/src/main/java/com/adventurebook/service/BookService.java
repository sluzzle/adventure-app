package com.adventurebook.service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.adventurebook.dto.request.CreateBookRequest;
import com.adventurebook.dto.response.BookDetailDto;
import com.adventurebook.dto.response.BookSummaryDto;
import com.adventurebook.exception.BookNotFoundException;
import com.adventurebook.model.Book;
import com.adventurebook.model.Difficulty;
import com.adventurebook.repository.BookRepository;

@Service
public class BookService {

    private static final Logger log = LoggerFactory.getLogger(BookService.class);

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<BookSummaryDto> listBooks(String search, String category, Difficulty difficulty, String author) {
        String searchTerm = normalize(search);
        String authorFilter = normalize(author);
        String categoryFilter = normalize(category);

        List<BookSummaryDto> matchingBooks = new ArrayList<>();
        for (Book book : bookRepository.findAll()) {
            if (!matchesSearchTerm(book, searchTerm)) {
                continue;
            }
            if (authorFilter != null && !containsIgnoreCase(book.getAuthor(), authorFilter)) {
                continue;
            }
            if (categoryFilter != null && !hasCategory(book, categoryFilter)) {
                continue;
            }
            if (difficulty != null && !difficulty.equals(book.getDifficulty())) {
                continue;
            }
            matchingBooks.add(BookSummaryDto.from(book));
        }
        return matchingBooks;
    }

    private boolean matchesSearchTerm(Book book, String searchTerm) {
        if (searchTerm == null) {
            return true;
        }
        return containsIgnoreCase(book.getTitle(), searchTerm) || containsIgnoreCase(book.getAuthor(), searchTerm);
    }

    private boolean hasCategory(Book book, String categoryFilter) {
        for (String category : book.getCategories()) {
            if (category.toLowerCase(Locale.ROOT).equals(categoryFilter)) {
                return true;
            }
        }
        return false;
    }

    public BookDetailDto getBookDetail(String bookId) {
        return BookDetailDto.from(getBookOrThrow(bookId));
    }

    public Book getBookOrThrow(String bookId) {
        Book book = bookRepository.findById(bookId);
        if (book == null) {
            throw new BookNotFoundException(bookId);
        }
        return book;
    }

    public BookDetailDto addCategory(String bookId, String category) {
        Book book = getBookOrThrow(bookId);
        String trimmedCategory = category.trim();
        book.getCategories().add(trimmedCategory);
        log.info("Added category '{}' to book '{}'", trimmedCategory, bookId);
        return BookDetailDto.from(book);
    }

    public BookDetailDto removeCategory(String bookId, String category) {
        Book book = getBookOrThrow(bookId);
        book.getCategories().removeIf(existingCategory -> existingCategory.equalsIgnoreCase(category));
        log.info("Removed category '{}' from book '{}'", category, bookId);
        return BookDetailDto.from(book);
    }

    public BookDetailDto addBook(CreateBookRequest request) {
        Book newBook = new Book();
        newBook.setTitle(request.getTitle());
        newBook.setAuthor(request.getAuthor());
        newBook.setDifficulty(request.getDifficulty());
        newBook.setCategories(new LinkedHashSet<>(request.getCategories()));
        newBook.setSections(request.getSections());

        String newBookId = generateSlug(request.getTitle()) + "-" + UUID.randomUUID().toString().substring(0, 8);
        Book savedBook = bookRepository.addBook(newBook, newBookId);
        log.info("Added book '{}' (id={}) - valid={}", savedBook.getTitle(), newBookId, savedBook.isValid());
        return BookDetailDto.from(savedBook);
    }

    private String generateSlug(String title) {
        if (title == null || title.trim().isEmpty()) {
            return "book";
        }
        return title.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    private String normalize(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim().toLowerCase(Locale.ROOT);
    }

    private boolean containsIgnoreCase(String text, String searchTerm) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(searchTerm);
    }
}
