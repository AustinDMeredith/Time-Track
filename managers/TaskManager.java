package lib.managers;

import lib.models.Task;

import java.io.Serial;
import java.time.*;
import java.util.*;
import java.io.Serializable;

public class TaskManager implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final List<Task> tasks = new ArrayList<>();

    // public List<Task> getAllTasks() {return List.copyOf(tasks);}

    public void newTask(String name) {
        Task task = new Task(name);
        tasks.add(task);
    }

    public Task mustFind(String name) {
        for (var task : tasks) {
            if (Objects.equals(task.getName(), name)) {
                return task;
            } else {
                new NoSuchElementException("Task not found: " + name);
            }
        }
        return null;
    }

    public void start(String name) {mustFind(name).start();}
    public void stop(String name)  {mustFind(name).stop();}

    public Duration total(String name) {
        var t = mustFind(name);
        var d = t.getTotalDuration();
        return d == null ? Duration.ZERO : d;
    }

    public List<TaskSummary> listSummaries() {
        List<TaskSummary> out = new ArrayList<>();
        for (Task t : tasks) {
            Duration d = t.getTotalDuration();
            out.add(new TaskSummary(
                t.getName(),
                d == null ? Duration.ZERO : d,
                t.isRunning()
            ));
        }
        return List.copyOf(out);
    }

    public record TaskSummary(String name, Duration total, boolean running) {}
}