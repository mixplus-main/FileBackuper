package com.mixplus.backuper.provider;

import com.mixplus.backuper.Main;
import picocli.CommandLine;

public class VersionProvider implements CommandLine.IVersionProvider {

    @Override
    public String[] getVersion() {
        return new String[]{
                "FileBackuper " + Main.class.getPackage().getImplementationVersion()
        };
    }

}
