package com.artem.aretmecgsample;

import android.os.Environment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;

public class FileStorageHelper {


    File dir;
    String path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + "ARTEM_MULTIPARA_RAW_DATA/";

    public void createDirectory() {

        try {
            dir = new File(path);
            if (!dir.exists()) {
                dir.mkdirs();
            } else {
            }

        } catch (Exception e) {


        }
    }

    public String getPath() {
        return path;
    }


}
