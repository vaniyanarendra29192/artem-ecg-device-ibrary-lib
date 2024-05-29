package com.artem.artemecgdevice.helper.bluetoothUtils;

public class ModelBluetooth {
    String bluetoothName,bluetoothAddress;

    public ModelBluetooth(String bluetoothName, String bluetoothAddress) {
        this.bluetoothName = bluetoothName;
        this.bluetoothAddress = bluetoothAddress;
    }

    public String getBluetoothName() {
        return bluetoothName;
    }

    public void setBluetoothName(String bluetoothName) {
        this.bluetoothName = bluetoothName;
    }

    public String getBluetoothAddress() {
        return bluetoothAddress;
    }

    public void setBluetoothAddress(String bluetoothAddress) {
        this.bluetoothAddress = bluetoothAddress;
    }
}
