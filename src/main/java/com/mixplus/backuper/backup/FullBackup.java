package com.mixplus.backuper.backup;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;

public class FullBackup {

    private final Path source;
    private final Path destination;

    public FullBackup(Path source, Path destination) {
        this.source = source;
        this.destination = destination;

    }


    public void execute(PrintWriter out) throws IOException {
        Files.walkFileTree(source, new SimpleFileVisitor<>() {

            @Override
            public @NotNull FileVisitResult visitFile(
                    @NotNull Path file,
                    @NotNull BasicFileAttributes attrs
            ) throws IOException {
                Path relative = source.relativize(file);
                Path target = destination.resolve(relative);

                Files.createDirectories(target.getParent());
                Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);
                out.println("[BACKUP] " + relative);

                return FileVisitResult.CONTINUE;
            }

            @Override
            public @NotNull FileVisitResult preVisitDirectory(
                    @NotNull Path dir,
                    @NotNull BasicFileAttributes attrs
            ) throws IOException {

                Path relative = source.relativize(dir);
                Path target = destination.resolve(relative);

                Files.createDirectories(target);

                return FileVisitResult.CONTINUE;
            }


        });

        out.println("Full backup completed.");
    }

}
