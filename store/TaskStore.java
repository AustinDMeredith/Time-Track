package lib.store;

import lib.managers.TaskManager;

import java.io.*;
import java.nio.file.*;

public final class TaskStore {
    private final Path file;
    public TaskStore(Path file) { this.file = file; }

    public TaskManager load() {
        try {
            if (!Files.exists(file)) return new TaskManager();
            try (var in = new ObjectInputStream(Files.newInputStream(file))) {
                return (TaskManager) in.readObject();
            }
        } catch (Exception e) {
            System.err.println("Warning: could not load state (" + e.getMessage() + "), starting fresh");
            return new TaskManager();
        }
    }

    public void save(TaskManager tm) {
        try {
            Files.createDirectories(file.getParent());
            try (var out = new ObjectOutputStream(Files.newOutputStream(file))) {
                out.writeObject(tm);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not save state: " + e.getMessage(), e);
        }
    }
}