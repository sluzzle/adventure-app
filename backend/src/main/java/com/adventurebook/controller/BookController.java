package com.adventurebook.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.adventurebook.dto.request.CategoryRequest;
import com.adventurebook.dto.request.CreateBookRequest;
import com.adventurebook.dto.response.BookDetailDto;
import com.adventurebook.dto.response.BookSummaryDto;
import com.adventurebook.model.Difficulty;
import com.adventurebook.service.BookService;

@RestController
@RequestMapping("/api/books")
public class BookController {

    
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<BookSummaryDto> listBooks(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(required = false) String author) {
        return bookService.listBooks(search, category, difficulty, author);
    }

    @GetMapping("/{id}")
    public BookDetailDto getBook(@PathVariable String id) {
        return bookService.getBookDetail(id);
    }

    @PostMapping("/{id}/categories")
    public BookDetailDto addCategory(@PathVariable String id, @Valid @RequestBody CategoryRequest request) {
        return bookService.addCategory(id, request.getCategory());
    }

    @DeleteMapping("/{id}/categories/{category}")
    public BookDetailDto removeCategory(@PathVariable String id, @PathVariable String category) {
        return bookService.removeCategory(id, category);
    }

    @PostMapping
    public ResponseEntity<BookDetailDto> addBook(@Valid @RequestBody CreateBookRequest request) {
        BookDetailDto created = bookService.addBook(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
}
