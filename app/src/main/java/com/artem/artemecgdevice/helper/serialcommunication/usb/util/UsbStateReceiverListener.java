package com.artem.artemecgdevice.helper.serialcommunication.usb.util;

import android.content.Intent;

public interface UsbStateReceiverListener {
     void usbAttached(Intent intent);
     void usbDetached();
     void usbPermissionGrant(Intent intent);
}
