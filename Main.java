package lib;

import lib.store.TaskStore;

import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;

public class Main {
    private static final Path STATE = Path.of(System.getProperty("user.home"),
            ".local", "share", "ttrack", "state.bin");

    public static void main(String[] args) {
        var store = new TaskStore(STATE);
        var tm = store.load();

        if (args.length == 0) { printHelp(); return; }
        String cmd = args[0];

        try {
            switch (cmd) {
                case "new"   -> { var name = requireName(args); tm.newTask(name); store.save(tm); println("Created", name); }
                case "start" -> { var name = requireName(args); tm.start(name);  store.save(tm); println("Started", name); }
                case "stop"  -> { var name = requireName(args); tm.stop(name);   store.save(tm); println("Stopped", name); }
                case "total" -> {
                    var name = requireName(args);
                    System.out.println(name + " total: " + fmt(tm.total(name)));
                }
                case "list"  -> {
                    for (var s : tm.listSummaries()) {
                        System.out.println((s.running() ? "*" : " ") + " " + s.name() + " (" + fmt(s.total()) + ")");
                    }
                }
                case "help", "-h", "--help" -> printHelp();
                default -> { System.err.println("Unknown command: " + cmd); printHelp(); System.exit(1); }
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(2);
        }
    }

    private static String requireName(String[] args) {
        if (args.length < 2) throw new IllegalArgumentException("Task name required");
        return String.join(" ", Arrays.copyOfRange(args, 1, args.length));
    }

    private static void println(String verb, String name) {
        System.out.println(verb + ": " + name);
    }

    private static String fmt(Duration d) {
        long s = d.getSeconds();
        long h = s / 3600, m = (s % 3600) / 60, sec = s % 60;
        return String.format("%02dh:%02dm:%02ds", h, m, sec);
    }

    private static void printHelp() {
        System.out.println("""
            Usage: ttrack <command> [task name]

              new "<name>"     Create a task
              start "<name>"   Start timing
              stop "<name>"    Stop timing
              total "<name>"   Show total time
              list             List all tasks (* means running)
            """);
    }
}