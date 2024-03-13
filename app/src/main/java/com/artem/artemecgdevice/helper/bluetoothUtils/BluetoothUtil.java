package com.artem.artemecgdevice.helper.bluetoothUtils;


import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import com.artem.artemecgdevice.helper.usbmanager.DeviceType;

/***
 * Created By Narendra Vaniya
 **/
public class BluetoothUtil {

    @SuppressLint("MissingPermission")
    public static void startScan(BluetoothAdapter bluetoothAdapter, DeviceType deviceType, DeviceScanListener listener) {

        for (BluetoothDevice device : bluetoothAdapter.getBondedDevices()) {
            if (device.getType() != BluetoothDevice.DEVICE_TYPE_LE) {

                switch (deviceType) {
                    case MULTIPARA:
                        if (device.getName().contains("ESP")) {
                            listener.onDeviceFound(device);
                        }
                        break;
                    case ECG:
                        if (device.getName().contains("EP_")) {
                            listener.onDeviceFound(device);
                        }
                        break;
                }
            }

        }
        listener.onScanFinish();


    }


    public interface PermissionGrantedCallback {
        void call();
    }

}
