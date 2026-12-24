package com.mixplus.backuper.commands;

import com.mixplus.backuper.backup.RestoreBackup;
import picocli.CommandLine;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.concurrent.Callable;

@CommandLine.Command(
        name = "restore",
        description = "Restore backup",
        mixinStandardHelpOptions = true
)
public class RestoreBackupCommand implements Callable<Integer> {

    @CommandLine.Spec
    private CommandLine.Model.CommandSpec spec;

    @CommandLine.Parameters(index = "0", paramLabel = "<source>")
    private Path source;

    @CommandLine.Parameters(index = "1", paramLabel = "<destination>")
    private Path destination;

    @Override
    public Integer call() throws IOException {
        PrintWriter out = spec.commandLine().getOut();
        new RestoreBackup(source, destination).execute(out);
        return 0;
    }
}
