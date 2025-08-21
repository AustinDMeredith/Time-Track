package lib.models;

import java.io.Serial;
import java.io.Serializable;
import java.time.*;
import java.util.*;

public class Task implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    // variables for tasks
    private final String task_id;
    private final String name;
    private Duration total_duration;

    // varaibles for sessions
    private Instant active_start = null;
    private final List<Session> sessions = new ArrayList<>();

    // java version of struct used for sessions
    public static record Session(Instant start, Instant stop) implements java.io.Serializable {
        public Session {
            Objects.requireNonNull(start);
            Objects.requireNonNull(stop);
        }

        public Duration getSessionDuration() {
            return Duration.between(start, stop);
        }
    }

    // this is the constructor used in implemntation
    public Task(String name) {
        this(UUID.randomUUID().toString(), name);
    }

    // default constructor
    public Task(String task_id, String name) {
        this.task_id = Objects.requireNonNull(task_id);
        this.name = Objects.requireNonNull(name);
    }

    // getters
    public String getTaskId() {return task_id;}
    public String getName() {return name;}
    public Duration getTotalDuration() {return total_duration;}
    public List<Session> getAllSessions() {return List.copyOf(sessions);}
    public boolean isRunning() {return active_start != null;}

    // start script
    public void start() {
        if (active_start != null) throw new IllegalStateException("Already running");
        active_start = Instant.now();
    }

    // stop script
    public void stop() {
        if (active_start == null) throw new IllegalStateException("Not running");
        var start = active_start;
        var stop = Instant.now();
        Session session = new Session(start, stop);
        sessions.add(session);

        // get the session duration
        Duration d = session.getSessionDuration();

        // adding session duration to total duration
        if (total_duration == null) {
            total_duration = d;
        } else {
            total_duration = total_duration.plus(d);
        }

        // reset active session
        active_start = null;
    }
}