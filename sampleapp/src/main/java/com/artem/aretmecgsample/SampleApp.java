package com.artem.aretmecgsample;


import android.app.Application;

import com.artem.artemecgdevice.ArtemDeviceHelper;

/***
 *Created By Ankit
 **/
public class SampleApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ArtemDeviceHelper.initialize(getApplicationContext());
    }
}
