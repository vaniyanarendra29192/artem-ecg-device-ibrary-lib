package com.artem.artemecgdevice.usbhandshake;

public class ArtemDevicePairing {
    UsbSerialDriver deviceDriver;
    PairStatus pairStatus;

    public ArtemDevicePairing(UsbSerialDriver deviceDriver, PairStatus pairStatus) {
        this.deviceDriver = deviceDriver;
        this.pairStatus = pairStatus;
    }

    public UsbSerialDriver getDeviceDriver() {
        return deviceDriver;
    }

    public PairStatus getPairStatus() {
        return pairStatus;
    }

}
