package com.mixplus.backuper.backup;

import com.mixplus.backuper.Main;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.util.concurrent.atomic.AtomicBoolean;

public class DiffBackup {
    private final Path source;
    private final Path destination;
    private final Path base;

    public DiffBackup(
            Path source,
            Path destination,
            Path base
    ) {
        this.source = source;
        this.destination = destination;
        this.base = base;

    }


    public void execute() throws IOException {
        //create Log
        Path logFile = destination.resolve("diff.log");
        Files.createDirectories(destination);

        try (BufferedWriter writer = Files.newBufferedWriter(logFile)) {
            walkFileTree(writer);
        }
    }

    private void walkFileTree(BufferedWriter writer) throws IOException {
        AtomicBoolean changed = new AtomicBoolean(false);

        Files.walkFileTree(source, new SimpleFileVisitor<>() {

            @Override
            public @NotNull FileVisitResult visitFile(
                    @NotNull Path file,
                    @NotNull BasicFileAttributes attrs
            ) throws IOException {

                if (file.getFileName().toString().equals("diff.log")) {
                    return FileVisitResult.CONTINUE;
                }

                Path relative = source.relativize(file);
                Path baseFile = base.resolve(relative);

                //is New?
                if (!Files.exists(baseFile)) {
                    Path target = destination.resolve(relative);

                    Files.createDirectories(target.getParent());
                    Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);

                    Main.write(writer, "[NEW] " + relative);

                    changed.set(true);
                    return FileVisitResult.CONTINUE;
                }


                //is Change?
                if (
                        !MessageDigest.isEqual(
                                Main.calculateHash(file),
                                Main.calculateHash(baseFile)
                        )
                ) {
                    Path target = destination.resolve(relative);

                    Files.createDirectories(target.getParent());
                    Files.copy(file, target, StandardCopyOption.REPLACE_EXISTING);

                    Main.write(writer, "[CHANGE] " + relative);

                    changed.set(true);
                }

                return FileVisitResult.CONTINUE;
            }

        });

        Files.walkFileTree(base, new SimpleFileVisitor<>() {

            @Override
            public @NotNull FileVisitResult visitFile(
                    @NotNull Path file,
                    @NotNull BasicFileAttributes attrs
            ) throws IOException {

                if (file.getFileName().toString().equals("diff.log")) {
                    return FileVisitResult.CONTINUE;
                }

                Path relative = base.relativize(file);
                Path sourceFile = source.resolve(relative);

                if (!Files.exists(sourceFile)) {
                    Main.write(writer, "[DELETE] " + relative);
                    changed.set(true);
                }

                return FileVisitResult.CONTINUE;
            }


        });

        if (changed.get()) {
            System.out.println("Diff Backup completed.");
        } else {
            System.out.println("There were no changes.");
        }
    }
}
