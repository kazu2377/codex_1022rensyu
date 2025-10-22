package com.example.todo;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Command line entry point for the todo application.
 */
public final class TodoCli {
    private static final Path DEFAULT_DATA_FILE =
            Paths.get(System.getProperty("user.dir", "."), "data", "todos.db");

    public static void main(String[] args) {
        int exitCode = new TodoCli().run(args);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    int run(String[] args) {
        CliConfig config;
        try {
            config = parseGlobalOptions(args);
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            printUsage();
            return 1;
        }

        if (config.commandArgs.isEmpty()) {
            printUsage();
            return 1;
        }

        String command = config.commandArgs.get(0);
        List<String> commandArgs = config.commandArgs.subList(1, config.commandArgs.size());

        TodoRepository repository = new FileTodoRepository(config.storagePath);
        TodoService service = new TodoService(repository);

        try {
            switch (command) {
                case "list" -> handleList(service);
                case "add" -> handleAdd(service, commandArgs);
                case "complete" -> handleComplete(service, commandArgs);
                case "reopen" -> handleReopen(service, commandArgs);
                case "delete" -> handleDelete(service, commandArgs);
                case "help" -> printUsage();
                default -> {
                    System.err.println("Unknown command: " + command);
                    printUsage();
                    return 1;
                }
            }
            return 0;
        } catch (IllegalArgumentException | TodoNotFoundException | IllegalStateException e) {
            System.err.println("Error: " + e.getMessage());
            return 2;
        } catch (TodoStorageException e) {
            System.err.println("Error accessing storage: " + e.getMessage());
            return 3;
        }
    }

    private void handleList(TodoService service) {
        List<TodoItem> items = service.listAll();
        if (items.isEmpty()) {
            System.out.println("(no todos)");
            return;
        }
        for (TodoItem item : items) {
            String statusMarker = item.getStatus() == TodoStatus.COMPLETED ? "[x]" : "[ ]";
            StringBuilder line = new StringBuilder(statusMarker)
                    .append(' ')
                    .append(item.getDescription())
                    .append(" (id=")
                    .append(item.getId())
                    .append(')');
            if (item.getDueDate() != null) {
                line.append(" due=").append(item.getDueDate());
            }
            System.out.println(line);
        }
    }

    private void handleAdd(TodoService service, List<String> args) {
        if (args.isEmpty()) {
            throw new IllegalArgumentException("add requires a description");
        }
        ParsedAddCommand parsed = parseAddArgs(args);
        TodoItem item = service.add(parsed.description, parsed.dueDate.orElse(null));
        System.out.println("Created todo " + item.getId());
    }

    private ParsedAddCommand parseAddArgs(List<String> args) {
        List<String> descriptionParts = new ArrayList<>();
        LocalDate dueDate = null;
        for (int i = 0; i < args.size(); i++) {
            String arg = args.get(i);
            if ("--due".equals(arg)) {
                if (dueDate != null) {
                    throw new IllegalArgumentException("--due specified multiple times");
                }
                if (i + 1 >= args.size()) {
                    throw new IllegalArgumentException("--due requires a date value (YYYY-MM-DD)");
                }
                String dueValue = args.get(++i);
                try {
                    dueDate = LocalDate.parse(dueValue);
                } catch (Exception e) {
                    throw new IllegalArgumentException("Invalid due date: " + dueValue);
                }
            } else {
                descriptionParts.add(arg);
            }
        }
        if (descriptionParts.isEmpty()) {
            throw new IllegalArgumentException("Task description must not be empty");
        }
        String description = String.join(" ", descriptionParts);
        return new ParsedAddCommand(description, Optional.ofNullable(dueDate));
    }

    private void handleComplete(TodoService service, List<String> args) {
        String id = requireSingleIdArg("complete", args);
        TodoItem updated = service.markCompleted(id);
        System.out.println("Marked as completed: " + updated.getId());
    }

    private void handleReopen(TodoService service, List<String> args) {
        String id = requireSingleIdArg("reopen", args);
        TodoItem updated = service.reopen(id);
        System.out.println("Reopened: " + updated.getId());
    }

    private void handleDelete(TodoService service, List<String> args) {
        String id = requireSingleIdArg("delete", args);
        service.delete(id);
        System.out.println("Deleted: " + id);
    }

    private String requireSingleIdArg(String command, List<String> args) {
        if (args.size() != 1) {
            throw new IllegalArgumentException(command + " requires exactly one id argument");
        }
        String id = args.get(0).trim();
        if (id.isEmpty()) {
            throw new IllegalArgumentException("id must not be blank");
        }
        return id;
    }

    private CliConfig parseGlobalOptions(String[] args) {
        Path storagePath = DEFAULT_DATA_FILE;
        List<String> commandArgs = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            String arg = args[i];
            if ("--data-file".equals(arg)) {
                if (i + 1 >= args.length) {
                    throw new IllegalArgumentException("--data-file requires a path");
                }
                storagePath = Paths.get(args[++i]);
            } else if (arg.startsWith("--")) {
                throw new IllegalArgumentException("Unknown option: " + arg);
            } else {
                // first non-option indicates command and rest
                for (int j = i; j < args.length; j++) {
                    commandArgs.add(args[j]);
                }
                break;
            }
        }
        if (commandArgs.isEmpty()) {
            // no command captured, maybe only command without options
            // iterate again to capture plain command
            for (int i = 0; i < args.length; i++) {
                String arg = args[i];
                if ("--data-file".equals(arg)) {
                    // skip the value which was already validated above
                    i++;
                    continue;
                }
                if (!arg.startsWith("--")) {
                    commandArgs.add(arg);
                }
            }
        }
        return new CliConfig(storagePath, commandArgs);
    }

    private void printUsage() {
        System.out.println("Usage: todo [--data-file PATH] <command> [options]\n" +
                "Commands:\n" +
                "  list\n" +
                "  add <description...> [--due YYYY-MM-DD]\n" +
                "  complete <id>\n" +
                "  reopen <id>\n" +
                "  delete <id>\n" +
                "  help\n" +
                "\nDefault data file: " + DEFAULT_DATA_FILE);
    }

    private record CliConfig(Path storagePath, List<String> commandArgs) {}

    private record ParsedAddCommand(String description, Optional<LocalDate> dueDate) {}
}
