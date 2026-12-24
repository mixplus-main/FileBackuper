package com.mixplus.backuper.commands;

import com.mixplus.backuper.backup.VerifyBackup;
import picocli.CommandLine;

import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.concurrent.Callable;

@CommandLine.Command(
        name = "verify",
        aliases = {"check"},
        description = "Verify backup",
        mixinStandardHelpOptions = true
)
public class VerifyBackupCommand implements Callable<Integer> {

    @CommandLine.Spec
    private CommandLine.Model.CommandSpec spec;

    @CommandLine.Parameters(index = "0", paramLabel = "<source>")
    private Path source;

    @CommandLine.Parameters(index = "1", paramLabel = "<backup>")
    private Path backup;


    @Override
    public Integer call() throws Exception {
        PrintWriter out = spec.commandLine().getOut();
        new VerifyBackup(source, backup).execute(out);
        return 0;
    }
}
