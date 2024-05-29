package com.artem.artemecgdevice;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.IBinder;
import android.telephony.SignalThresholdInfo;
import android.util.Log;

import com.artem.artemecgdevice.helper.bluetoothUtils.BluetoothConnectionCallBack;
import com.artem.artemecgdevice.helper.bluetoothUtils.BluetoothConnectionError;
import com.artem.artemecgdevice.helper.bluetoothUtils.BluetoothUtil;
import com.artem.artemecgdevice.helper.bluetoothUtils.DeviceScanListener;
import com.artem.artemecgdevice.helper.bluetoothUtils.EcgBluetoothConstant;
import com.artem.artemecgdevice.helper.bluetoothUtils.ModelBluetooth;
import com.artem.artemecgdevice.helper.ecg.ArtemEcgHelper;
import com.artem.artemecgdevice.helper.ecg.ArtemEcgUpdates;
import com.artem.artemecgdevice.helper.ecg.ArtemMultiParaUpdates;
import com.artem.artemecgdevice.helper.enumeration.ConnectionStatus;
import com.artem.artemecgdevice.helper.enumeration.DeviceType;
import com.artem.artemecgdevice.helper.enumeration.EcgCommand;
import com.artem.artemecgdevice.helper.enumeration.MultiParaCommand;
import com.artem.artemecgdevice.helper.serialcommunication.SerialListener;
import com.artem.artemecgdevice.helper.serialcommunication.SerialListenerBluetooth;
import com.artem.artemecgdevice.helper.serialcommunication.bluetooth.SerialSocketBluetooth;
import com.artem.artemecgdevice.helper.serialcommunication.services.SerialServiceBluetooth;
import com.artem.artemecgdevice.helper.visualiser.ArtemECGVisualiser;
import com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserUpdates;
import org.json.JSONException;
import org.json.JSONObject;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Set;


/***
 *Created By Ankit
 **/

public class ArtemBluetoothDeviceHelper extends ArtemEcgHelper implements ServiceConnection, SerialListenerBluetooth {

    private final Context mContext;
    private final DeviceType deviceType;
    private BluetoothConnectionCallBack bluetoothCallBack;
    private SerialServiceBluetooth _serialService;
    private Connected connected = Connected.False;
    private BluetoothAdapter bluetoothAdapter;
    private  boolean isConnectionFromList = false;

    ArtemBluetoothDeviceHelper(Context context, DeviceType deviceType) {
        super();
        this.bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        this.mContext = context;
        this.deviceType = deviceType;
        _startService();
    }

    public void setArtemEcgUpdatesCallback(ArtemEcgUpdates artemEcgUpdates) {
        super.setArtemEcgUpdatesCallback(artemEcgUpdates);
    }

    public void setArtemMultiParaUpdatesCallback(ArtemMultiParaUpdates artemMultiParaUpdates) {
        super.setArtemMultiParaUpdatesCallback(artemMultiParaUpdates);
    }

    public void setArtemBluetoothDeviceUpdatesCallback(BluetoothConnectionCallBack bluetoothCallBack) {
        this.bluetoothCallBack = bluetoothCallBack;
    }

    public void setArtemVisualiserUpdatesCallback(ArtemVisualiserUpdates artemVisualiserUpdates) {
        super.setArtemVisualiserUpdatesCallback(artemVisualiserUpdates);
    }

    private void _startService() {
        if (!SerialServiceBluetooth.SERVICE_CONNECTED) {
            mContext.startService(new Intent(mContext, SerialServiceBluetooth.class));
        }
        mContext.bindService(new Intent(mContext, SerialServiceBluetooth.class), this, Context.BIND_AUTO_CREATE);
    }

    public void connectionEstablish(String address) {
        if (_serialService != null) {
            try {
                BluetoothAdapter bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
                BluetoothDevice device = bluetoothAdapter.getRemoteDevice(address);
                connected = Connected.Pending;
                SerialSocketBluetooth socket = new SerialSocketBluetooth(mContext, device);
                this._serialService.connectBluetoothSocket(socket);
            } catch (Exception e) {
                onSerialConnectError(String.valueOf(e));
            }
        }
    }


    public void disconnectDevice() {
        disconnect();
    }

    public void connectDevice() {

        if (!isBluetoothEnabled()) {
            this.bluetoothCallBack.onConnectionFail(BluetoothConnectionError.bluetoothIsNotEnable);
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (isBluetoothPermissionGranted()) {
                    this.bluetoothCallBack.onConnectionFail(BluetoothConnectionError.permissionNotGranted);
                    return;
                }

            }
            _startScanning();

        }
    }

    private void _startScanning() {
        BluetoothUtil.startScan(this.bluetoothAdapter, this.deviceType, new DeviceScanListener() {
            @Override
            public void onScanStart() {
            }

            @Override
            public void onDeviceFound(BluetoothDevice device) {
               // connectionEstablish(device.getAddress());
            }

            @Override
            public void onDeviceList(ArrayList<ModelBluetooth> deviceList) {
                passListToListener(deviceList);
            }

            @Override
            public void onScanFinish() {
            }
        });
    }

    private void passListToListener(ArrayList<ModelBluetooth>  deviceList) {
        this.bluetoothCallBack.onDeviceList(deviceList);
    }

    public DeviceType getDeviceType() {
        return this.deviceType;
    }

    public void sendMultiParaCommand(MultiParaCommand command) {
        this._serialService.writeToBluetooth(command.getBytes());
    }

    public void sendEcgCommand(EcgCommand command) {
        switch (command) {
            case startECG:
                EcgBluetoothConstant.startCommand = true;
                this._serialService.writeToBluetooth(command.getBytes());
                break;
            case stopECG:
                EcgBluetoothConstant.stopCommand = true;
                this._serialService.writeToBluetooth(command.getBytes());
                break;

            case pairECG:
                EcgBluetoothConstant.pairCommand = true;
                this._serialService.writeToBluetooth(command.getBytes());
                break;
        }
    }


    private void disconnect() {
        connected = Connected.False;
        this._serialService.disConnectBluetooth();
        stopRunnableThreadsForPlotting();
    }

    public void startCollectingDataWithVisualiser() {
        super.startCollectingDataWithVisualiser();
    }

    public void startCollectingData() {
        super.startCollectingData();
    }

    public void reset() {
        super.reset();
    }

    public void setArtemEcgVisualiser(ArtemECGVisualiser visualiser, ArtemVisualiserUpdates artemVisualiserUpdates, ArtemEcgUpdates artemEcgUpdates, BluetoothConnectionCallBack bluetoothConnectionCallBack) {
        super.setArtemEcgUpdatesCallback(artemEcgUpdates);
        super.setArtemVisualiserUpdatesCallback(artemVisualiserUpdates);
        super.setArtemEcgVisualiser(visualiser);
        setArtemBluetoothDeviceUpdatesCallback(bluetoothConnectionCallBack);
    }

    public void startGeneratingEcgStrip(String rawEcgData, String dataSeparator) {
        super.startGeneratingEcgStrip(rawEcgData, dataSeparator, mContext);
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder binder) {
        this._serialService = ((SerialServiceBluetooth.SerialBinder) binder).getService();
        this._serialService.setListener(this);
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {

    }


    @Override
    public void onSerialConnectError(String error) {
        this.bluetoothCallBack.onConnectionFail(BluetoothConnectionError.other);
        disconnect();
    }

    @Override
    public void onSerialDisconnect() {
        this.bluetoothCallBack.onConnectionLost();

    }


    @Override
    public void onSerialConnect() {
        connected = Connected.True;

        switch (this.deviceType) {
            case MULTIPARA:
                startRunnableThreadsForPlotting();
                this.bluetoothCallBack.onConnectionSuccessFul();

                break;
            case ECG:
                if (_serialService.isBluetoothPaired()) {
                    this.bluetoothCallBack.onConnectionSuccessFul();
                }
                break;
        }

    }

    @Override
    public void onSerialRead(byte[] data) {
        switch (this.deviceType) {
            case MULTIPARA:
                _bluetoothMultiParaRawDataConversion(data);
                break;
            case ECG:
                _bluetoothECGRawDataManipulation(data);
                break;
        }
    }

    private void _bluetoothECGRawDataManipulation(byte[] rawBytes) {
        if (rawBytes.length == EcgBluetoothConstant.sampleLength330) {
            _bluetoothEcgRawDataConversion(rawBytes);
        } else if (rawBytes.length == EcgBluetoothConstant.sampleLength660) {
            _bluetoothEcgRawDataConversion(rawBytes);
        } else if (rawBytes.length < EcgBluetoothConstant.sampleLength100) {
            _identifyingDeviceMessageCommandPassAcknowledgement(rawBytes);
        }
    }

    private void _identifyingDeviceMessageCommandPassAcknowledgement(byte[] rawBytes) {
        String deviceMessage = new String(rawBytes);
        Log.d("device msg : ", deviceMessage);
        if (deviceMessage.contains(EcgBluetoothConstant.isDeviceRequestForPairing)) {
            sendEcgCommand(EcgCommand.pairECG);
        } else if (rawBytes.length == EcgBluetoothConstant.sampleLength24) {
            _identifyingCommandPassAcknowledgement(deviceMessage);
        }
    }

    private void _identifyingCommandPassAcknowledgement(String deviceMessage) {
        if (EcgBluetoothConstant.pairCommand) {
            _passCallBackConnectionSuccessFul(deviceMessage);
        } else if (EcgBluetoothConstant.startCommand) {
            _passCallBackStartSuccessFul(deviceMessage);
        } else if (EcgBluetoothConstant.stopCommand) {
            _passCallBackStopSuccessFul(deviceMessage);
        }
    }

    private void _passCallBackStopSuccessFul(String msg) {
        try {
            JSONObject jsonObject = new JSONObject(msg);
            if (jsonObject.get("Status").equals("Accepted!")) {
                Log.d("call :: ", "onDeviceStop Accepted");
                EcgBluetoothConstant.stopCommand = false;
                this.bluetoothCallBack.onStopCaptureECG();
                return;
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

    }

    private void _passCallBackStartSuccessFul(String msg) {
        try {
            JSONObject jsonObject = new JSONObject(msg);
            if (jsonObject.get("Status").equals("Accepted!")) {
                startRunnableThreadsForPlotting();
                EcgBluetoothConstant.startCommand = false;
                this.bluetoothCallBack.onStartCaptureECG();
                return;
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void _passCallBackConnectionSuccessFul(String msg) {
        try {
            if (new JSONObject(msg).get("Status").equals(EcgBluetoothConstant.commandAccepted)) {
                EcgBluetoothConstant.pairCommand = false;
                _serialService.setBluetoothPaired(true);
                this.bluetoothCallBack.onConnectionSuccessFul();
                return;
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onSerialRead(ArrayDeque<byte[]> datas) {

    }


    @Override
    public void onSerialIoError(String error) {
        this.bluetoothCallBack.onConnectionLost();
        disconnect();
    }


    public boolean isBluetoothPermissionGranted() {
        return this.mContext.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED;
    }

    public boolean isBluetoothEnabled() {
        return this.bluetoothAdapter.isEnabled();
    }

    public ConnectionStatus getConnectionStatus() {
        if (connected == Connected.True) {
            return ConnectionStatus.CONNECTED;
        } else if (connected == Connected.False) {
            return ConnectionStatus.DISCONNECTED;
        } else if (connected == Connected.Pending) {
            return ConnectionStatus.DISCONNECTED;
        }
        return ConnectionStatus.DISCONNECTED;
    }

    private enum Connected {False, Pending, True}
}

