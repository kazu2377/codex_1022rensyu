package com.example.todo;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Lightweight test harness for TodoService to avoid external dependencies.
 */
public final class TodoServiceTest {

    public static void main(String[] args) {
        List<TestCase> tests = List.of(
                new TestCase("addAndList", TodoServiceTest::testAddAndList),
                new TestCase("rejectBlankDescription", TodoServiceTest::testRejectBlankDescription),
                new TestCase("completeFlow", TodoServiceTest::testCompleteFlow),
                new TestCase("completeNonExisting", TodoServiceTest::testCompleteNonExisting),
                new TestCase("delete", TodoServiceTest::testDelete)
        );

        int failures = 0;
        for (TestCase test : tests) {
            try {
                test.runnable.run();
                System.out.println("[PASS] " + test.name);
            } catch (Throwable t) {
                failures++;
                System.err.println("[FAIL] " + test.name + " -> " + t);
                t.printStackTrace(System.err);
            }
        }
        if (failures > 0) {
            System.err.println(failures + " test(s) failed");
            System.exit(1);
        } else {
            System.out.println("All tests passed");
        }
    }

    private static void testAddAndList() {
        InMemoryRepository repository = new InMemoryRepository();
        TodoService service = new TodoService(repository);
        TodoItem created = service.add("write docs", LocalDate.of(2025, 10, 31));
        assert created.getDescription().equals("write docs");
        assert created.getStatus() == TodoStatus.PENDING;
        assert repository.items.size() == 1;
        assert service.listAll().get(0).getId().equals(created.getId());
    }

    private static void testRejectBlankDescription() {
        TodoService service = new TodoService(new InMemoryRepository());
        boolean thrown = false;
        try {
            service.add("   ", null);
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        if (!thrown) {
            throw new AssertionError("Expected IllegalArgumentException for blank description");
        }
    }

    private static void testCompleteFlow() {
        InMemoryRepository repository = new InMemoryRepository();
        TodoService service = new TodoService(repository);
        TodoItem created = service.add("write tests", null);
        TodoItem completed = service.markCompleted(created.getId());
        assert completed.getStatus() == TodoStatus.COMPLETED;
        TodoItem reopened = service.reopen(created.getId());
        assert reopened.getStatus() == TodoStatus.PENDING;
    }

    private static void testCompleteNonExisting() {
        TodoService service = new TodoService(new InMemoryRepository());
        boolean thrown = false;
        try {
            service.markCompleted("missing-id");
        } catch (TodoNotFoundException e) {
            thrown = true;
        }
        if (!thrown) {
            throw new AssertionError("Expected TodoNotFoundException for missing id");
        }
    }

    private static void testDelete() {
        InMemoryRepository repository = new InMemoryRepository();
        TodoService service = new TodoService(repository);
        TodoItem created = service.add("cleanup", null);
        service.delete(created.getId());
        if (!repository.items.isEmpty()) {
            throw new AssertionError("Item should have been removed");
        }
        boolean thrown = false;
        try {
            service.delete(created.getId());
        } catch (TodoNotFoundException e) {
            thrown = true;
        }
        if (!thrown) {
            throw new AssertionError("Deleting twice should throw");
        }
    }

    private record TestCase(String name, Runnable runnable) {
    }

    private static final class InMemoryRepository implements TodoRepository {
        final List<TodoItem> items = new ArrayList<>();

        @Override
        public List<TodoItem> findAll() {
            return List.copyOf(items);
        }

        @Override
        public Optional<TodoItem> findById(String id) {
            return items.stream().filter(todo -> todo.getId().equals(id)).findFirst();
        }

        @Override
        public void saveAll(List<TodoItem> items) {
            this.items.clear();
            this.items.addAll(items);
        }
    }
}
