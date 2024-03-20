package com.artem.artemecgdevice.helper.serialcommunication.usb;


import static com.artem.artemecgdevice.helper.serialcommunication.constant.ArtemDeviceInfo.ECG_STM32_ProductId;
import static com.artem.artemecgdevice.helper.serialcommunication.constant.ArtemDeviceInfo.ECG_STM32_VendorId;

import com.artem.artemecgdevice.helper.serialcommunication.usb.driver.CdcAcmSerialDriver;
import com.artem.artemecgdevice.helper.serialcommunication.usb.driver.FtdiSerialDriver;
import com.artem.artemecgdevice.helper.serialcommunication.usb.driver.ProbeTable;
import com.artem.artemecgdevice.helper.serialcommunication.usb.driver.UsbSerialProber;

/**
 * add devices here, that are not known to DefaultProber
 *
 * if the App should auto start for these devices, also
 * add IDs to app/src/main/res/xml/usb_device_filter.xml
 */
public class CustomProber {

    public static UsbSerialProber getCustomProber() {
        ProbeTable customTable = new ProbeTable();
        customTable.addProduct(ECG_STM32_VendorId, ECG_STM32_ProductId, CdcAcmSerialDriver.class); // e.g. device with custom VID+PID
        return new UsbSerialProber(customTable);
    }

}
