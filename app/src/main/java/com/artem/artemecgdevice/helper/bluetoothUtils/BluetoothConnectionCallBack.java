package com.artem.artemecgdevice.helper.bluetoothUtils;

public interface BluetoothConnectionCallBack {
    void onConnectionSuccessFul();
    void onConnectionFail(BluetoothConnectionError error);
    void onConnectionLost();
    void onStartCaptureECG();
    void onStopCaptureECG();
}
