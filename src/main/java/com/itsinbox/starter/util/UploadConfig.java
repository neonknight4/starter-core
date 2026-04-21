package com.itsinbox.starter.util;

import java.io.File;

public class UploadConfig {

    private static final String ENV_KEY = "STARTER_UPLOAD_DIR";
    private static final String PROP_KEY = "starter.upload.dir";

    public static String getUploadDir() {
        String val = System.getenv(ENV_KEY);
        if (val != null && !val.isBlank()) return val;

        val = System.getProperty(PROP_KEY);
        if (val != null && !val.isBlank()) return val;

        return System.getProperty("user.home")
                + File.separator + "starter-core-uploads"
                + File.separator + "avatars";
    }
}
