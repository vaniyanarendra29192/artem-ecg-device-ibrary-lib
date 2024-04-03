package com.artem.artemecgdevice.helper.ecg;

import com.artem.artemecgdevice.helper.enumeration.ArtemUsbDeviceStatus;


public interface ArtemUsbDeviceUpdates {
    void onUsbStatusChangeEvent(ArtemUsbDeviceStatus status);
}
