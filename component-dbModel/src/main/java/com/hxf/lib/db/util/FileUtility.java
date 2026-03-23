package com.hxf.lib.db.util;

import java.io.File;

public final class FileUtility {

    public static String getFileExtension(final File file) {
        final String ext;
        if (file != null) {
            final String scriptFileName = file.getName();
            ext = scriptFileName.lastIndexOf('.') == -1
                    ? ""
                    : scriptFileName.substring(scriptFileName.lastIndexOf('.') + 1,
                    scriptFileName.length());
        } else {
            ext = "";
        }
        return ext;
    }

    private FileUtility() { // Prevent instantiation
    }
}
