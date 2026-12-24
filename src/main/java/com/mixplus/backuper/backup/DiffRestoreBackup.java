package com.mixplus.backuper.backup;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

public class DiffRestoreBackup {
    private final Path backup;
    private final Path destination;
    private final Path[] diffs;

    public DiffRestoreBackup(
            Path backup,
            Path destination,
            Path[] diffs
    ) {
        this.backup = backup;
        this.destination = destination;
        this.diffs = diffs;
    }

    public void execute(PrintWriter out) throws IOException {
        RestoreBackup restoreBackup = new RestoreBackup(
                backup,
                destination
        );

        restoreBackup.execute(out);

        for (Path diff : diffs) {
            Path logFile = diff.resolve("diff.log");

            if (!Files.exists(logFile)) {
                out.println("[SKIP] " + diff);
                continue;
            }

            List<String> lines = Files.readAllLines(logFile);

            for (String line : lines) {
                String[] parts = line.split(" ", 2);

                if (parts.length < 2) {
                    out.println("[SKIP] Invalid log entry: " + line);
                    continue;
                }

                Path relative = Path.of(parts[1]);
                Path diffFile = diff.resolve(relative);
                Path destinationFile = destination.resolve(relative);

                if (relative.isAbsolute()
                        || relative.normalize().startsWith("..")) {
                    out.println("[SKIP] Invalid path: " + relative);
                    continue;
                }

                switch (parts[0]) {

                    case "[NEW]", "[CHANGE]" -> {
                        Files.createDirectories(destinationFile.getParent());
                        Files.copy(diffFile, destinationFile, StandardCopyOption.REPLACE_EXISTING);
                        out.println(parts[0] + " " + relative);
                    }

                    case "[DELETE]" -> {
                        Files.deleteIfExists(destinationFile);
                        out.println("[DELETE] " + relative);
                    }

                    default -> out.println("[SKIP] Unknown operation: " + parts[0]);
                }

            }
        }
    }
}
