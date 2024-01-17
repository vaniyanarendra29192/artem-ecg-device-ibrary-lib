package com.artem.aretmecgsample;



import android.app.Application;

import com.artem.artemecgdevice.ArtemUsbEcgDeviceHelper;
import com.artem.artemecgdevice.helper.usbmanager.DeviceType;

/***
 *Created By Ankit
 **/
public class SampleApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ArtemUsbEcgDeviceHelper.initialize(getApplicationContext(), DeviceType.MULTIPARA);
    }
}
