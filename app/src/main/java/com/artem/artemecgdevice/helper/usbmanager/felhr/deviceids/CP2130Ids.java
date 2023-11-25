package com.artem.artemecgdevice.helper.usbmanager.felhr.deviceids;


public class CP2130Ids
{
    private static final long[] cp2130Devices = Helpers.createTable(
            Helpers.createDevice(0x10C4, 0x87a0)
    );

    public static boolean isDeviceSupported(int vendorId, int productId)
    {
        return Helpers.exists(cp2130Devices, vendorId, productId);
    }
}
