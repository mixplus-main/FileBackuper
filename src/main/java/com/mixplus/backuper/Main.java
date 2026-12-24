package com.mixplus.backuper;

import com.mixplus.backuper.backup.*;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Locale;
import java.util.Scanner;

public class Main {


    public static void main(String[] args) {
        if (args.length == 0) {
            Scanner scanner = new Scanner(System.in);

            System.out.print("backuper> ");
            String input = scanner.nextLine();

            args = input.split("\\s+");
        }



        if (args.length == 0) {
            showHelp();
            return;
        }

        String operation = args[0].toUpperCase(Locale.ROOT);

        try {
            switch (args[0].toLowerCase(Locale.ROOT)) {

                case "full" -> {
                    if (args.length != 3) {
                        System.err.println("Usage: backuper full <source> <destination>");
                        return;
                    }

                    FullBackup fullBackup = new FullBackup(
                            Path.of(args[1]),
                            Path.of(args[2])
                    );

                    fullBackup.execute();

                }

                case "diff" -> {
                    if (args.length != 4) {
                        System.err.println("Usage: diff <source> <destination> <base>");
                        return;
                    }

                    DiffBackup diffBackup = new DiffBackup(
                            Path.of(args[1]),
                            Path.of(args[2]),
                            Path.of(args[3])
                    );

                    diffBackup.execute();

                }

                case "restore" -> {
                    if (args.length != 3) {
                        System.err.println("Usage: restore <backup> <destination>");
                        return;
                    }

                    RestoreBackup restoreBackup = new RestoreBackup(
                            Path.of(args[1]),
                            Path.of(args[2])
                    );

                    restoreBackup.execute();

                }

                case "verify", "check" -> {
                    if (args.length != 3) {
                        System.err.println("Usage: verify <source> <backup>");
                        return;
                    }

                    VerifyBackup verifyBackup = new VerifyBackup(
                            Path.of(args[1]),
                            Path.of(args[2])
                    );

                    verifyBackup.execute();
                }

                case "diffrestore", "drestore" -> {
                    if (args.length < 4) {
                        System.err.println("Usage: drestore <backup> <destination> <diff...>");
                        return;
                    }

                    Path[] diffs = Arrays.stream(args, 3, args.length)
                            .map(Path::of)
                            .toArray(Path[]::new);

                    DiffRestoreBackup diffRestoreBackup = new DiffRestoreBackup(
                            Path.of(args[1]),
                            Path.of(args[2]),
                            diffs
                    );

                    diffRestoreBackup.execute();
                }

                default -> showHelp();
            }

        } catch (InvalidPathException e) {
            System.err.println("Operation failed: " + operation);
            System.err.println("Error: Invalid path.");
            System.err.println("Path: " + e.getInput());
            System.err.println("Reason: " + e.getReason());

        } catch (NoSuchFileException e) {
            System.err.println("Operation failed: " + operation);
            System.err.println("Error: Path does not exist.");
            System.err.println("Path: " + e.getFile());

        } catch (AccessDeniedException e) {
            System.err.println("Operation failed: " + operation);
            System.err.println("Error: Permission denied.");
            System.err.println("Path: " + e.getFile());

        } catch (NotDirectoryException e) {
            System.err.println("Operation failed: " + operation);
            System.err.println("Error: Expected a directory.");
            System.err.println("Path: " + e.getFile());

        } catch (IOException e) {
            System.err.println("Operation failed: " + operation);
            System.err.println("Error: I/O error.");
            System.err.println("Details: " + e.getMessage());

        }

    }

    public static void showHelp() {
        System.out.println("""
    FileBackuper - File backup tool

    Usage:
      backuper <command> [arguments]

    Commands:
      full <source> <destination>             Full backup
      diff <source> <destination> <base>      Differential backup
      restore <backup> <destination>          Restore backup
      drestore <backup> <destination> <diff...>
                                              Restore with diff backups
      verify <source> <backup>               Verify backup
      help | check                           Show this help
    """);
    }

    public static void write(BufferedWriter writer, String string) throws IOException {
        System.out.println(string);
        if (writer == null) {
            return;
        }
        writer.write(string);
        writer.newLine();

    }

    public static byte[] calculateHash(Path path) throws IOException {
        MessageDigest digest;

        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }

        try (InputStream input = Files.newInputStream(path)) {
            byte[] buffer = new byte[8192];

            int length;

            while ((length = input.read(buffer)) != -1) {
                digest.update(buffer, 0, length);
            }
        }

        return digest.digest();
    }

}