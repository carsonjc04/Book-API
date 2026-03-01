package com.example.bookapi.controller;

import com.example.bookapi.model.Book;
import com.example.bookapi.payload.PageResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@RestController
@Validated
@RequestMapping("/api/books")
public class BookController {

    private final Map<Long, Book> books = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(0);

    @GetMapping
    public List<Book> getAllBooks() {
        return new ArrayList<>(books.values());
    }

    @GetMapping("/{id}")
    public Book getBookById(@PathVariable Long id) {
        Book book = books.get(id);
        if (book == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }
        return book;
    }

    @PostMapping
    public ResponseEntity<Book> createBook(@Valid @RequestBody Book book) {
        long newId = idCounter.incrementAndGet();
        book.setId(newId);
        books.put(newId, book);
        return ResponseEntity.status(HttpStatus.CREATED).body(book);
    }

    @PutMapping("/{id}")
    public Book updateBook(@PathVariable Long id, @Valid @RequestBody Book updatedBook) {
        Book existingBook = books.get(id);
        if (existingBook == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }

        updatedBook.setId(id);
        books.put(id, updatedBook);
        return updatedBook;
    }

    @PatchMapping("/{id}")
    public Book partialUpdateBook(@PathVariable Long id, @RequestBody Map<String, Object> updates) {
        Book existingBook = books.get(id);
        if (existingBook == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }

        for (Map.Entry<String, Object> entry : updates.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            switch (key) {
                case "title" -> existingBook.setTitle(asString(value, "title"));
                case "author" -> existingBook.setAuthor(asString(value, "author"));
                case "genre" -> existingBook.setGenre(asString(value, "genre"));
                case "publishedYear" -> existingBook.setPublishedYear(asInteger(value, "publishedYear"));
                case "id" -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "id cannot be updated");
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown field: " + key);
            }
        }

        books.put(id, existingBook);
        return existingBook;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        Book removed = books.remove(id);
        if (removed == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found");
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/page")
    public PageResponse<Book> getBooksWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        validatePagination(page, size);
        List<Book> allBooks = new ArrayList<>(books.values());
        return buildPage(allBooks, page, size);
    }

    @GetMapping("/search")
    public PageResponse<Book> searchBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) Integer minYear,
            @RequestParam(required = false) Integer maxYear,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        validatePagination(page, size);

        List<Book> result = new ArrayList<>(books.values());

        // Required order: filter first.
        result = result.stream()
                .filter(book -> containsIgnoreCase(book.getTitle(), title))
                .filter(book -> containsIgnoreCase(book.getAuthor(), author))
                .filter(book -> containsIgnoreCase(book.getGenre(), genre))
                .filter(book -> minYear == null || (book.getPublishedYear() != null && book.getPublishedYear() >= minYear))
                .filter(book -> maxYear == null || (book.getPublishedYear() != null && book.getPublishedYear() <= maxYear))
                .collect(Collectors.toList());

        // Then sort.
        Comparator<Book> comparator = comparatorFor(sortBy);
        if ("desc".equalsIgnoreCase(sortDir)) {
            comparator = comparator.reversed();
        } else if (!"asc".equalsIgnoreCase(sortDir)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sortDir must be asc or desc");
        }
        result.sort(comparator);

        // Finally paginate.
        return buildPage(result, page, size);
    }

    private Comparator<Book> comparatorFor(String sortBy) {
        return switch (sortBy.toLowerCase(Locale.ROOT)) {
            case "id" -> Comparator.comparing(Book::getId, Comparator.nullsLast(Long::compareTo));
            case "title" -> Comparator.comparing(Book::getTitle, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "author" -> Comparator.comparing(Book::getAuthor, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "genre" -> Comparator.comparing(Book::getGenre, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "publishedyear" -> Comparator.comparing(Book::getPublishedYear, Comparator.nullsLast(Integer::compareTo));
            default -> throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "sortBy must be one of: id, title, author, genre, publishedYear"
            );
        };
    }

    private void validatePagination(int page, int size) {
        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "page must be >= 0");
        }
        if (size <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "size must be > 0");
        }
    }

    private PageResponse<Book> buildPage(List<Book> data, int page, int size) {
        int totalElements = data.size();
        int totalPages = totalElements == 0 ? 0 : (int) Math.ceil((double) totalElements / size);

        int fromIndex = page * size;
        if (fromIndex >= totalElements) {
            return new PageResponse<>(List.of(), page, size, totalElements, totalPages);
        }

        int toIndex = Math.min(fromIndex + size, totalElements);
        List<Book> content = data.subList(fromIndex, toIndex);
        return new PageResponse<>(content, page, size, totalElements, totalPages);
    }

    private boolean containsIgnoreCase(String source, String query) {
        if (query == null || query.isBlank()) {
            return true;
        }
        if (source == null) {
            return false;
        }
        return source.toLowerCase(Locale.ROOT).contains(query.toLowerCase(Locale.ROOT));
    }

    private String asString(Object value, String fieldName) {
        if (!(value instanceof String strValue)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must be a string");
        }
        if (strValue.isBlank() && ("title".equals(fieldName) || "author".equals(fieldName))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " cannot be blank");
        }
        return strValue;
    }

    private Integer asInteger(Object value, String fieldName) {
        Integer numberValue;
        if (value instanceof Integer intValue) {
            numberValue = intValue;
        } else if (value instanceof Number number) {
            numberValue = number.intValue();
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must be a number");
        }

        if (numberValue < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, fieldName + " must be positive");
        }
        return numberValue;
    }
}
