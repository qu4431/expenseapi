package org.example.expenseapi.controller;

import org.example.expenseapi.model.Category;
import org.example.expenseapi.model.Record;
import org.example.expenseapi.model.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@RestController
public class ExpenseController {

    private final Map<Long, User> users = new ConcurrentHashMap<>();
    private final Map<Long, Category> categories = new ConcurrentHashMap<>();
    private final Map<Long, Record> records = new ConcurrentHashMap<>();

    private final AtomicLong userSeq = new AtomicLong(1);
    private final AtomicLong categorySeq = new AtomicLong(1);
    private final AtomicLong recordSeq = new AtomicLong(1);

    @GetMapping("/users")
    public Collection<User> getUsers() {
        return users.values();
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<User> getUser(@PathVariable Long userId) {
        User user = users.get(userId);
        return user != null ? ResponseEntity.ok(user) : ResponseEntity.notFound().build();
    }

    @PostMapping("/user")
    public ResponseEntity<?> createUser(@RequestBody User body) {
        if (body.name() == null || body.name().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "invalid_request",
                    "message", "Field 'name' is required"
            ));
        }
        User created = new User(userSeq.getAndIncrement(), body.name().trim());
        users.put(created.id(), created);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long userId) {
        return users.remove(userId) != null
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/category")
    public Collection<Category> getCategories() {
        return categories.values();
    }

    @PostMapping("/category")
    public ResponseEntity<?> createCategory(@RequestBody Category body) {
        if (body.name() == null || body.name().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "invalid_request",
                    "message", "Field 'name' is required"
            ));
        }
        Category created = new Category(categorySeq.getAndIncrement(), body.name().trim());
        categories.put(created.id(), created);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @DeleteMapping("/category/{categoryId}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long categoryId) {
        return categories.remove(categoryId) != null
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @PostMapping("/record")
    public ResponseEntity<?> createRecord(@RequestBody Record body) {
        if (body.userId() == null || body.categoryId() == null || body.amount() == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "invalid_request",
                    "message", "Fields 'user_id', 'category_id', and 'amount' are required"
            ));
        }
        if (!users.containsKey(body.userId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "error", "not_found",
                    "message", "User not found"
            ));
        }
        if (!categories.containsKey(body.categoryId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
                    "error", "not_found",
                    "message", "Category not found"
            ));
        }

        Instant timestamp = body.createdAt() != null ? body.createdAt() : Instant.now();
        Record created = new Record(
                recordSeq.getAndIncrement(),
                body.userId(),
                body.categoryId(),
                timestamp,
                body.amount()
        );
        records.put(created.id(), created);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/record/{recordId}")
    public ResponseEntity<Record> getRecord(@PathVariable Long recordId) {
        Record record = records.get(recordId);
        return record != null ? ResponseEntity.ok(record) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/record/{recordId}")
    public ResponseEntity<Void> deleteRecord(@PathVariable Long recordId) {
        return records.remove(recordId) != null
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @GetMapping("/record")
    public ResponseEntity<?> getRecords(
            @RequestParam(name = "user_id", required = false) Long userId,
            @RequestParam(name = "category_id", required = false) Long categoryId
    ) {
        if (userId == null && categoryId == null) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "invalid_request",
                    "message", "At least one query parameter ('user_id' or 'category_id') is required for filtration"
            ));
        }

        List<Record> filtered = records.values().stream()
                .filter(r -> userId == null || r.userId().equals(userId))
                .filter(r -> categoryId == null || r.categoryId().equals(categoryId))
                .toList();

        return ResponseEntity.ok(filtered);
    }
}