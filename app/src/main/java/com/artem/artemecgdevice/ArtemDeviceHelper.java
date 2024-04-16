package com.artem.artemecgdevice;

import android.content.Context;

import com.artem.artemecgdevice.helper.enumeration.DeviceType;


public class ArtemDeviceHelper {
    private static ArtemDeviceHelper _helperInstance = null;
    private final Context mContext;
    private ArtemUsbDeviceHelper _ecgUsbHelper, _multiParaUsbHelper;
    private ArtemBluetoothDeviceHelper _ecgBluetoothHelper, _multiParaBluetoothHelper;

    private ArtemDeviceHelper(Context context) {
        super();
        this.mContext = context;
    }

    public static synchronized ArtemDeviceHelper initialize(Context activity) {
        if (_helperInstance == null) {
            _helperInstance = new ArtemDeviceHelper(activity);
        }
        return _helperInstance;
    }

    public static synchronized ArtemDeviceHelper getInstance() {
        return _helperInstance;
    }

    public synchronized ArtemUsbDeviceHelper getEcgUsb() {
        if (_ecgUsbHelper == null) {
            _ecgUsbHelper = new ArtemUsbDeviceHelper(mContext, DeviceType.ECG);
        }
        return _ecgUsbHelper;
    }



    public synchronized ArtemUsbDeviceHelper getMultiParaUsb() {
        if (_multiParaUsbHelper == null) {
            _multiParaUsbHelper = new ArtemUsbDeviceHelper(mContext, DeviceType.MULTIPARA);
        }
        return _multiParaUsbHelper;
    }

    public synchronized ArtemBluetoothDeviceHelper getEcgBluetooth() {
        if (_ecgBluetoothHelper == null) {
            _ecgBluetoothHelper = new ArtemBluetoothDeviceHelper(mContext, DeviceType.ECG);
        }
        return _ecgBluetoothHelper;
    }

    public synchronized ArtemBluetoothDeviceHelper getMultiParaBluetooth() {
        if (_multiParaBluetoothHelper == null) {
            _multiParaBluetoothHelper = new ArtemBluetoothDeviceHelper(mContext, DeviceType.MULTIPARA);
        }
        return _multiParaBluetoothHelper;
    }
    public String getLibraryVersion(){
        return BuildConfig.LIBRARY_VERSION;
    }
}
