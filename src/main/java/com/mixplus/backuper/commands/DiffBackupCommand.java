package com.mixplus.backuper.commands;

import com.mixplus.backuper.backup.DiffBackup;
import picocli.CommandLine;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.concurrent.Callable;

@CommandLine.Command(
        name = "diff",
        description = "Diff backup",
        mixinStandardHelpOptions = true
)
public class DiffBackupCommand implements Callable<Integer> {

    @CommandLine.Spec
    private CommandLine.Model.CommandSpec spec;

    @CommandLine.Parameters(index = "0", paramLabel = "<source>")
    private Path source;

    @CommandLine.Parameters(index = "1", paramLabel = "<destination>")
    private Path destination;

    @CommandLine.Parameters(index = "2", paramLabel = "<base>")
    private Path base;


    @Override
    public Integer call() throws IOException {
        PrintWriter out = spec.commandLine().getOut();
        new DiffBackup(source, destination, base).execute(out);
        return 0;
    }
}
