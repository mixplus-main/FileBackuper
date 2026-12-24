package com.mixplus.backuper.backup;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;

public class RestoreBackup {
    private final Path backup;
    private final Path destination;

    public RestoreBackup(
            Path backup,
            Path destination
    ) {
        this.backup = backup;
        this.destination = destination;

    }


    public void execute(PrintWriter out) throws IOException {
        Files.walkFileTree(backup, new SimpleFileVisitor<>() {

            @Override
            public @NotNull FileVisitResult visitFile(
                    @NotNull Path file,
                    @NotNull BasicFileAttributes attrs
            ) throws IOException {
                Path relative = backup.relativize(file);
                Path target = destination.resolve(relative);

                Files.createDirectories(target.getParent());
                Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);

                out.println("[RESTORE] " + relative);

                return FileVisitResult.CONTINUE;
            }

            @Override
            public @NotNull FileVisitResult preVisitDirectory(
                    @NotNull Path dir,
                    @NotNull BasicFileAttributes attrs
            ) throws IOException {
                Path relative = backup.relativize(dir);
                Files.createDirectories(destination.resolve(relative));

                return FileVisitResult.CONTINUE;
            }

        });

        out.println("Restore completed.");


    }
}
