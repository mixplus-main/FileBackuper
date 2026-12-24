package com.mixplus.backuper.backup;

import com.mixplus.backuper.Main;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.util.concurrent.atomic.AtomicLong;

public class VerifyBackup {
    private final Path source;
    private final Path backup;

    public VerifyBackup(
            Path source,
            Path backup
    ) {
        this.source = source;
        this.backup = backup;

    }


    public void execute() throws IOException {
        AtomicLong checkedFile = new AtomicLong(0);
        AtomicLong passedFile = new AtomicLong(0);
        AtomicLong missingFile = new AtomicLong(0);
        AtomicLong mismatchFile = new AtomicLong(0);
        AtomicLong extraFile = new AtomicLong(0);

        Files.walkFileTree(source, new SimpleFileVisitor<>() {

            @Override
            public @NotNull FileVisitResult visitFile(
                    @NotNull Path file,
                    @NotNull BasicFileAttributes attrs
            ) throws IOException {

                Path relative = source.relativize(file);
                Path backupFile = backup.resolve(relative);

                if (!Files.exists(backupFile)) {
                    //Miss
                    missingFile.incrementAndGet();
                    System.out.println("[MISS] " + backupFile);

                } else if (
                        MessageDigest.isEqual(
                                Main.calculateHash(file),
                                Main.calculateHash(backupFile)
                        )
                ) {
                    // Passed
                    passedFile.incrementAndGet();
                    System.out.println("[PASSED] " + backupFile);

                } else {
                    // MISMATCH
                    mismatchFile.incrementAndGet();
                    System.out.println("[MISMATCH] " + backupFile);

                }

                checkedFile.incrementAndGet();

                return FileVisitResult.CONTINUE;
            }


        });

        Files.walkFileTree(backup, new SimpleFileVisitor<>() {

            @Override
            public @NotNull FileVisitResult visitFile(
                    @NotNull Path file,
                    @NotNull BasicFileAttributes attrs
            ) throws IOException {

                Path relative = backup.relativize(file);
                Path sourceFile = source.resolve(relative);

                if (!Files.exists(sourceFile)) {
                    extraFile.incrementAndGet();
                    System.out.println("[EXTRA] " + sourceFile);
                }

                return FileVisitResult.CONTINUE;
            }

        });

        System.out.println();
        System.out.println("Verification completed.");
        System.out.println("Files checked: " + checkedFile.get());
        System.out.println("Passed: " + passedFile.get());
        System.out.println("Missing: " + missingFile.get());
        System.out.println("Mismatch: " + mismatchFile.get());
        System.out.println("Extra: " + extraFile.get());
    }
}
