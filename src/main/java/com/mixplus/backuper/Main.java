package com.mixplus.backuper;

import com.mixplus.backuper.commands.*;
import com.mixplus.backuper.provider.VersionProvider;
import picocli.CommandLine;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.nio.file.*;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Scanner;

@CommandLine.Command(
        name = "backuper",
        description = "File backup tool",
        mixinStandardHelpOptions = true,
        subcommands = {
                FullBackupCommand.class,
                DiffBackupCommand.class,
                RestoreBackupCommand.class,
                DiffRestoreCommand.class,
                VerifyBackupCommand.class
        },
        versionProvider = VersionProvider.class
)
public class Main implements Runnable {


    public static void main(String[] args) {
        if (args.length == 0) {
            Scanner scanner = new Scanner(System.in);

            System.out.print("backuper> ");

            if (!scanner.hasNextLine()) {
                new CommandLine(new Main()).usage(System.out);
                return;
            }

            String input = scanner.nextLine().trim();

            if (input.isEmpty()) {
                new CommandLine(new Main()).usage(System.out);
                return;
            }

            args = input.split("\\s+");
        }

        CommandLine commandLine = new CommandLine(new Main());
        commandLine.setExecutionExceptionHandler((ex, cmd, parseResult) -> {
            PrintWriter err = cmd.getErr();

            try {
                throw ex;
            } catch (InvalidPathException e) {
                err.println("Operation failed: " + cmd.getCommandName());
                err.println("Error: Invalid path.");
                err.println("Path: " + e.getInput());
                err.println("Reason: " + e.getReason());

            } catch (NoSuchFileException e) {
                err.println("Operation failed: " + cmd.getCommandName());
                err.println("Error: Path does not exist.");
                err.println("Path: " + e.getFile());

            } catch (AccessDeniedException e) {
                err.println("Operation failed: " + cmd.getCommandName());
                err.println("Error: Permission denied.");
                err.println("Path: " + e.getFile());

            } catch (NotDirectoryException e) {
                err.println("Operation failed: " + cmd.getCommandName());
                err.println("Error: Expected a directory.");
                err.println("Path: " + e.getFile());

            } catch (IOException e) {
                err.println("Operation failed: " + cmd.getCommandName());
                err.println("Error: I/O error.");
                err.println("Details: " + e.getMessage());

            } catch (Exception e) {
                err.println("Operation failed: " + cmd.getCommandName());
                err.println("Error: Unexpected error.");
                err.println("Details: " + e.getMessage());
            }

            return 1;
        });

        int exitCode = commandLine.execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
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