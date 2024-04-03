package com.artem.artemecgdevice.usbhandshake;

import android.hardware.usb.UsbDevice;
import android.util.Pair;

import com.artem.artemecgdevice.helper.serialcommunication.constant.ArtemDeviceInfo;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.LinkedHashMap;
import java.util.Map;

public class PairingDevice {
    private final Map<Pair<Integer, Integer>, Class<? extends UsbSerialDriver>> artemDeviceTable = new LinkedHashMap<>();

    public PairingDevice() {
        addArtemDevice(ArtemDeviceInfo.ECG_STM32_VendorId, ArtemDeviceInfo.ECG_STM32_ProductId, CdcAcmSerialDriver.class); // e.g. device with custom VID+PID
        addArtemDevice(ArtemDeviceInfo.ECG_FTDI_VendorId, ArtemDeviceInfo.ECG_FTDI_ProductId, FtdiSerialDriver.class); // e.g. device with custom VID+PID
    }

    public void addArtemDevice(int vendorId, int productId, Class<? extends UsbSerialDriver> driverClass) {
        artemDeviceTable.put(Pair.create(vendorId, productId), driverClass);

    }

    public ArtemDevicePairing parringArtemDevice(final UsbDevice usbDevice) {
        final Class<? extends UsbSerialDriver> driverClass = findDriver(usbDevice);
        if (driverClass != null) {
            final UsbSerialDriver driver;
            try {
                final Constructor<? extends UsbSerialDriver> ctor = driverClass.getConstructor(UsbDevice.class);
                driver = ctor.newInstance(usbDevice);
            } catch (NoSuchMethodException | IllegalArgumentException | InstantiationException |
                     IllegalAccessException | InvocationTargetException e) {
                throw new RuntimeException(e);

            }
            return new ArtemDevicePairing(driver, PairStatus.SUCCESS);
        }
        return new ArtemDevicePairing(null, PairStatus.FAIL);
    }

    /**
     * Returns the driver for the given USB device, or {@code null} if no match.
     *
     * @param usbDevice the USB device to be probed
     * @return the driver class matching this pair, or {@code null}
     */
    public Class<? extends UsbSerialDriver> findDriver(final UsbDevice usbDevice) {
        final Pair<Integer, Integer> pair = Pair.create(usbDevice.getVendorId(), usbDevice.getProductId());
        Class<? extends UsbSerialDriver> driverClass = artemDeviceTable.get(pair);
        if (driverClass != null) {
            return driverClass;
        } else {
            return null;
        }
    }
}
