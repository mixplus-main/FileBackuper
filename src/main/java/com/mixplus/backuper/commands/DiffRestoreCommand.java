package com.mixplus.backuper.commands;

import com.mixplus.backuper.backup.DiffRestoreBackup;
import picocli.CommandLine;

import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.concurrent.Callable;

@CommandLine.Command(
        name = "diffrestore",
        aliases = {"drestore"},
        description = "Restore backup with diff backups",
        mixinStandardHelpOptions = true
)
public class DiffRestoreCommand implements Callable<Integer> {

    @CommandLine.Spec
    private CommandLine.Model.CommandSpec spec;

    @CommandLine.Parameters(index = "0", paramLabel = "<backup>")
    private Path backup;

    @CommandLine.Parameters(index = "1", paramLabel = "<destination>")
    private Path destination;

    @CommandLine.Parameters(
            index = "2",
            paramLabel = "<diff...>",
            arity = "1..*"
    )
    private Path[] diffs;


    @Override
    public Integer call() throws Exception {
        PrintWriter out = spec.commandLine().getOut();
        new DiffRestoreBackup(backup, destination, diffs).execute(out);
        return 0;
    }
}
