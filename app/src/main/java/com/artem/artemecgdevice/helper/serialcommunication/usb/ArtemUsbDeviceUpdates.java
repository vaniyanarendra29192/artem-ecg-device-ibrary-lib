package com.artem.artemecgdevice.helper.serialcommunication.usb;

import com.artem.artemecgdevice.helper.enumeration.ArtemUsbDeviceStatus;

public interface ArtemUsbDeviceUpdates {
    void onUsbStatusChangeEvent(ArtemUsbDeviceStatus status);
}
