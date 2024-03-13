package com.artem.aretmecgsample;

import android.os.Environment;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;

/**
 * Created by a on 5/13/2016.
 */
public class FileStorageHelper {


    FileOutputStream fOut;
    OutputStreamWriter outWriter;
    private File dir;
    File file;
    private String path = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS) + File.separator + "ARTEM_ECG_RAW_DATA/";

    public FileStorageHelper()  {



    }

    public void createFile() {

        try {
            dir = new File(path);
            if (!dir.exists()) {
                dir.mkdirs();
            } else {
            }
            file = new File(getPath(), "MultiPara_Raw_Data" + ".txt");
            if (!file.exists()) {
                try {
                    file.createNewFile();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }

        } catch (Exception e) {


        }
    }

    public String getPath() {
        return path;
    }

    public boolean _saveRawData(String rawEcgData) {

        try {
            fOut = new FileOutputStream(file, true);
            outWriter = new OutputStreamWriter(fOut);
            outWriter.append(rawEcgData);
            outWriter.close();
            fOut.close();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

}
