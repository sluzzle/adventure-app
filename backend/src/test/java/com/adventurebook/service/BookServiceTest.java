package com.adventurebook.service;

import com.adventurebook.dto.response.BookDetailDto;
import com.adventurebook.dto.response.BookSummaryDto;
import com.adventurebook.dto.request.CreateBookRequest;
import com.adventurebook.exception.BookNotFoundException;
import com.adventurebook.model.Book;
import com.adventurebook.model.Difficulty;
import com.adventurebook.model.Section;
import com.adventurebook.model.SectionType;
import com.adventurebook.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class BookServiceTest {

    private BookRepository bookRepository;
    private BookService bookService;

    private Book book(String id, String title, String author, Difficulty difficulty, String... categories) {
        Book book = new Book();
        book.setId(id);
        book.setTitle(title);
        book.setAuthor(author);
        book.setDifficulty(difficulty);
        book.setCategories(new LinkedHashSet<>(Arrays.asList(categories)));
        book.setSections(new ArrayList<>());
        book.setValid(true);
        return book;
    }

    @BeforeEach
    void setUp() {
        bookRepository = mock(BookRepository.class);
        bookService = new BookService(bookRepository);
    }

    @Test
    void listBooksReturnsAllWhenNoFilters() {
        when(bookRepository.findAll()).thenReturn(Arrays.asList(
                book("1", "The Crystal Caverns", "Evelyn Stormrider", Difficulty.EASY, "Fantasy"),
                book("2", "Pirates of the Jade Sea", "Marina Blackwood", Difficulty.MEDIUM, "Pirates")
        ));

        List<BookSummaryDto> result = bookService.listBooks(null, null, null, null);

        assertEquals(2, result.size());
    }

    @Test
    void listBooksFiltersBySearchAcrossTitleAndAuthor() {
        when(bookRepository.findAll()).thenReturn(Arrays.asList(
                book("1", "The Crystal Caverns", "Evelyn Stormrider", Difficulty.EASY),
                book("2", "Pirates of the Jade Sea", "Marina Blackwood", Difficulty.MEDIUM)
        ));

        List<BookSummaryDto> byTitle = bookService.listBooks("crystal", null, null, null);
        assertEquals(1, byTitle.size());
        assertEquals("1", byTitle.get(0).getId());

        List<BookSummaryDto> byAuthor = bookService.listBooks("blackwood", null, null, null);
        assertEquals(1, byAuthor.size());
        assertEquals("2", byAuthor.get(0).getId());
    }

    @Test
    void listBooksFiltersByCategoryCaseInsensitively() {
        when(bookRepository.findAll()).thenReturn(Arrays.asList(
                book("1", "The Crystal Caverns", "Evelyn Stormrider", Difficulty.EASY, "Fantasy"),
                book("2", "Pirates of the Jade Sea", "Marina Blackwood", Difficulty.MEDIUM, "Pirates")
        ));

        List<BookSummaryDto> result = bookService.listBooks(null, "fantasy", null, null);

        assertEquals(1, result.size());
        assertEquals("1", result.get(0).getId());
    }

    @Test
    void listBooksFiltersByDifficulty() {
        when(bookRepository.findAll()).thenReturn(Arrays.asList(
                book("1", "The Crystal Caverns", "Evelyn Stormrider", Difficulty.EASY),
                book("2", "Pirates of the Jade Sea", "Marina Blackwood", Difficulty.MEDIUM)
        ));

        List<BookSummaryDto> result = bookService.listBooks(null, null, Difficulty.MEDIUM, null);

        assertEquals(1, result.size());
        assertEquals("2", result.get(0).getId());
    }

    @Test
    void getBookDetailThrowsWhenBookMissing() {
        when(bookRepository.findById("missing")).thenReturn(null);

        assertThrows(BookNotFoundException.class, () -> bookService.getBookDetail("missing"));
    }

    @Test
    void getBookDetailReturnsDtoWhenFound() {
        when(bookRepository.findById("1")).thenReturn(book("1", "The Crystal Caverns", "Evelyn Stormrider", Difficulty.EASY));

        BookDetailDto dto = bookService.getBookDetail("1");

        assertEquals("The Crystal Caverns", dto.getTitle());
    }

    @Test
    void addCategoryAddsToExistingBook() {
        Book book = book("1", "The Crystal Caverns", "Evelyn Stormrider", Difficulty.EASY);
        when(bookRepository.findById("1")).thenReturn(book);

        BookDetailDto dto = bookService.addCategory("1", "Underground");

        assertTrue(dto.getCategories().contains("Underground"));
    }

    @Test
    void addCategoryThrowsWhenBookMissing() {
        when(bookRepository.findById("missing")).thenReturn(null);

        assertThrows(BookNotFoundException.class, () -> bookService.addCategory("missing", "Fantasy"));
    }

    @Test
    void removeCategoryRemovesCaseInsensitively() {
        Book book = book("1", "The Crystal Caverns", "Evelyn Stormrider", Difficulty.EASY, "Fantasy");
        when(bookRepository.findById("1")).thenReturn(book);

        BookDetailDto dto = bookService.removeCategory("1", "FANTASY");

        assertFalse(dto.getCategories().contains("Fantasy"));
    }

    @Test
    void addBookDelegatesToRepositoryWithSlugifiedId() {
        CreateBookRequest request = new CreateBookRequest();
        request.setTitle("A Brand New Quest!");
        request.setAuthor("Someone");
        request.setDifficulty(Difficulty.EASY);
        Section begin = new Section();
        begin.setId("1");
        begin.setType(SectionType.BEGIN);
        begin.setOptions(new ArrayList<>());
        request.setSections(new ArrayList<>(List.of(begin)));

        when(bookRepository.addBook(any(Book.class), anyString())).thenAnswer(invocation -> {
            Book b = invocation.getArgument(0);
            String id = invocation.getArgument(1);
            b.setId(id);
            b.setValid(true);
            return b;
        });

        BookDetailDto dto = bookService.addBook(request);

        assertTrue(dto.getId().startsWith("a-brand-new-quest"));
        assertEquals("A Brand New Quest!", dto.getTitle());
    }
}
