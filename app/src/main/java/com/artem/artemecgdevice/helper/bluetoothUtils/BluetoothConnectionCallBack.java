package com.artem.artemecgdevice.helper.bluetoothUtils;

import android.bluetooth.BluetoothDevice;

import java.util.ArrayList;
import java.util.Set;

public interface BluetoothConnectionCallBack {
    void onConnectionSuccessFul();
    void onConnectionFail(BluetoothConnectionError error);
    void onConnectionLost();
    void onStartCaptureECG();
    void onStopCaptureECG();
    void onDeviceList(ArrayList<ModelBluetooth> deviceList);
}
