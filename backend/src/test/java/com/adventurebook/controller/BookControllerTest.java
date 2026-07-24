package com.adventurebook.controller;

import com.adventurebook.dto.response.BookDetailDto;
import com.adventurebook.dto.response.BookSummaryDto;
import com.adventurebook.dto.request.CreateBookRequest;
import com.adventurebook.exception.BookNotFoundException;
import com.adventurebook.model.Difficulty;
import com.adventurebook.model.Section;
import com.adventurebook.model.SectionType;
import com.adventurebook.service.BookService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.jackson.autoconfigure.JacksonAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
@ImportAutoConfiguration(JacksonAutoConfiguration.class)
class BookControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BookService bookService;

    private BookSummaryDto summary(String id, String title) {
        return BookSummaryDto.from(sampleBook(id, title));
    }

    private com.adventurebook.model.Book sampleBook(String id, String title) {
        com.adventurebook.model.Book book = new com.adventurebook.model.Book();
        book.setId(id);
        book.setTitle(title);
        book.setAuthor("Some Author");
        book.setDifficulty(Difficulty.EASY);
        book.setSections(new ArrayList<>());
        book.setValid(true);
        return book;
    }

    @Test
    void listBooksReturns200WithBooks() throws Exception {
        when(bookService.listBooks(isNull(), isNull(), isNull(), isNull()))
                .thenReturn(List.of(summary("1", "The Crystal Caverns")));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("1"))
                .andExpect(jsonPath("$[0].title").value("The Crystal Caverns"));
    }

    @Test
    void listBooksPassesSearchAndFilterParamsThrough() throws Exception {
        when(bookService.listBooks(eq("crystal"), eq("Fantasy"), eq(Difficulty.EASY), eq("Evelyn")))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/books")
                        .param("search", "crystal")
                        .param("category", "Fantasy")
                        .param("difficulty", "EASY")
                        .param("author", "Evelyn"))
                .andExpect(status().isOk());

        verify(bookService).listBooks("crystal", "Fantasy", Difficulty.EASY, "Evelyn");
    }

    @Test
    void getBookReturns200WhenFound() throws Exception {
        when(bookService.getBookDetail("1")).thenReturn(BookDetailDto.from(sampleBook("1", "The Crystal Caverns")));

        mockMvc.perform(get("/api/books/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("The Crystal Caverns"));
    }

    @Test
    void getBookReturns404WhenMissing() throws Exception {
        when(bookService.getBookDetail("missing")).thenThrow(new BookNotFoundException("missing"));

        mockMvc.perform(get("/api/books/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void addCategoryReturns200WithValidBody() throws Exception {
        when(bookService.addCategory(eq("1"), eq("Underground")))
                .thenReturn(BookDetailDto.from(sampleBook("1", "The Crystal Caverns")));

        mockMvc.perform(post("/api/books/1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"category\":\"Underground\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void addCategoryReturns400WhenCategoryBlank() throws Exception {
        mockMvc.perform(post("/api/books/1/categories")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"category\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }

    @Test
    void removeCategoryReturns200() throws Exception {
        when(bookService.removeCategory(eq("1"), eq("Underground")))
                .thenReturn(BookDetailDto.from(sampleBook("1", "The Crystal Caverns")));

        mockMvc.perform(delete("/api/books/1/categories/Underground"))
                .andExpect(status().isOk());
    }

    @Test
    void addBookReturns201WithValidBody() throws Exception {
        Section begin = new Section();
        begin.setId("1");
        begin.setType(SectionType.BEGIN);
        begin.setOptions(new ArrayList<>());

        CreateBookRequest request = new CreateBookRequest();
        request.setTitle("A New Quest");
        request.setAuthor("Someone");
        request.setDifficulty(Difficulty.EASY);
        request.setSections(List.of(begin));

        when(bookService.addBook(any(CreateBookRequest.class)))
                .thenReturn(BookDetailDto.from(sampleBook("a-new-quest-abc123", "A New Quest")));

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("A New Quest"));
    }

    @Test
    void addBookReturns400WhenTitleMissing() throws Exception {
        CreateBookRequest request = new CreateBookRequest();
        request.setAuthor("Someone");
        request.setDifficulty(Difficulty.EASY);
        Section begin = new Section();
        begin.setId("1");
        begin.setType(SectionType.BEGIN);
        request.setSections(List.of(begin));

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"));
    }
}
