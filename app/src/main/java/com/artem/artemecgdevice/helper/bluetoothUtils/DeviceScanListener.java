package com.artem.artemecgdevice.helper.bluetoothUtils;

import android.bluetooth.BluetoothDevice;

public interface DeviceScanListener {
    void onScanStart();
    void onDeviceFound(BluetoothDevice device);
    void onScanFinish();
}
