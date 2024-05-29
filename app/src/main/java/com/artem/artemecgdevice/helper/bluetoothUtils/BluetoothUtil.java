package com.artem.artemecgdevice.helper.bluetoothUtils;


import android.annotation.SuppressLint;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.util.Log;

import com.artem.artemecgdevice.helper.enumeration.DeviceType;

import java.util.ArrayList;

/***
 * Created By Narendra Vaniya
 **/
public class BluetoothUtil {

    @SuppressLint("MissingPermission")
    public static void startScan(BluetoothAdapter bluetoothAdapter, DeviceType deviceType, DeviceScanListener listener) {
        Log.d("Log : ", "startScan");


        ArrayList<ModelBluetooth> list = new ArrayList<ModelBluetooth>();
        for (BluetoothDevice device : bluetoothAdapter.getBondedDevices()) {
            if (device.getType() != BluetoothDevice.DEVICE_TYPE_LE) {

                list.add(new ModelBluetooth(device.getName(),device.getAddress()));
//                switch (deviceType) {
//                    case MULTIPARA:
//                        //ARTEMVITAL
//                        //ESP
//                        if (device.getName().contains("ESP")) {
//                            Log.d("Log : ","Device Found");
//                            listener.onDeviceFound(device);
//                        }
//                        break;
//                    case ECG:
//                        if (device.getName().contains("EP_")) {
//                            listener.onDeviceFound(device);
//                        }
//                        break;
//                }
            }

        }
        listener.onScanFinish();
        listener.onDeviceList(list);


    }


    public interface PermissionGrantedCallback {
        void call();
    }

}
