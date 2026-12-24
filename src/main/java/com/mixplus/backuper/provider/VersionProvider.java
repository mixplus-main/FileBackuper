package com.mixplus.backuper.provider;

import com.mixplus.backuper.Main;
import picocli.CommandLine;

public class VersionProvider implements CommandLine.IVersionProvider {

    @Override
    public String[] getVersion() {
        String version = Main.class.getPackage().getImplementationVersion();

        if (version == null) {
            version = "Dev";
        }

        return new String[]{"FileBackuper " + version};
    }

}
