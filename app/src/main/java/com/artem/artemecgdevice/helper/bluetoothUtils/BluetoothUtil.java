package com.artem.artemecgdevice.helper.bluetoothUtils;


import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.util.Log;

import com.artem.artemecgdevice.helper.enumeration.DeviceType;

/***
 * Created By Narendra Vaniya
 **/
public class BluetoothUtil {

    @SuppressLint("MissingPermission")
    public static void startScan(BluetoothAdapter bluetoothAdapter, DeviceType deviceType, DeviceScanListener listener) {
        Log.d("Log : ","startScan");
        for (BluetoothDevice device : bluetoothAdapter.getBondedDevices()) {
            if (device.getType() != BluetoothDevice.DEVICE_TYPE_LE) {

                switch (deviceType) {
                    case MULTIPARA:
                        //ARTEMVITAL
                        //ESP
                        if (device.getName().contains("ESP")) {
                            Log.d("Log : ","Device Found");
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
