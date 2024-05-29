package com.artem.artemecgdevice.helper.bluetoothUtils;

import android.bluetooth.BluetoothDevice;

import java.util.ArrayList;
import java.util.Set;

public interface DeviceScanListener {
    void onScanStart();
    void onDeviceFound(BluetoothDevice device);
    void onDeviceList(ArrayList<ModelBluetooth> deviceList);
    void onScanFinish();

}
