package com.artem.aretmecgsample;


import android.app.Application;

import com.artem.artemecgdevice.ArtemBluetoothDeviceHelper;
import com.artem.artemecgdevice.ArtemDeviceHelper;
import com.artem.artemecgdevice.helper.usbmanager.DeviceType;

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
