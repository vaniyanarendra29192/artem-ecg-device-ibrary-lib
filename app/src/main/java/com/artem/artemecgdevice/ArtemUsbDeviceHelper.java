package com.artem.artemecgdevice;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;

import com.artem.artemecgdevice.helper.ecg.ArtemEcgHelper;
import com.artem.artemecgdevice.helper.ecg.ArtemEcgUpdates;
import com.artem.artemecgdevice.helper.ecg.ArtemMultiParaUpdates;
import com.artem.artemecgdevice.helper.ecg.ArtemUsbDeviceUpdates;
import com.artem.artemecgdevice.helper.enumeration.ArtemUsbDeviceStatus;
import com.artem.artemecgdevice.helper.enumeration.ConnectionStatus;
import com.artem.artemecgdevice.helper.enumeration.DeviceType;
import com.artem.artemecgdevice.helper.enumeration.MultiParaCommand;
import com.artem.artemecgdevice.helper.enumeration.SerialPortConnection;
import com.artem.artemecgdevice.helper.serialcommunication.SerialListener;
import com.artem.artemecgdevice.helper.serialcommunication.services.SerialServiceUSB;
import com.artem.artemecgdevice.helper.serialcommunication.usb.SerialSocketUsb;
import com.artem.artemecgdevice.helper.visualiser.ArtemECGVisualiser;
import com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserUpdates;

import java.util.ArrayDeque;

/***
 *Created By Ankit
 **/
public class ArtemUsbDeviceHelper extends ArtemEcgHelper implements ServiceConnection, SerialListener {

    private final UsbDeviceHandler _mHandler;
    private final Context mContext;
    private final DeviceType deviceType;
    private ArtemUsbDeviceUpdates artemUsbDeviceUpdates;
    private SerialServiceUSB _serialService;
    private boolean _isSerialPortConnected;


    ArtemUsbDeviceHelper(Context context, DeviceType deviceType) {
        super();
        this.mContext = context;
        this.deviceType = deviceType;
        _mHandler = new UsbDeviceHandler(this, this.deviceType);
        _startUsbService();

    }

    public void startDevice() {
        if (_serialService != null) {
            SerialPortConnection serialPortStatus = _serialService.serialPortOpen(mContext);
            if (serialPortStatus == SerialPortConnection.OPEN) {
                SerialSocketUsb socket = new SerialSocketUsb(this.mContext, this._serialService.getUsbDeviceConnection(), this._serialService.getUsbSerialPort());
                this._serialService.connectUsbSocket(socket);
                onSerialConnect();
            } else if (serialPortStatus == SerialPortConnection.ALREADYOPEN) {
                onSerialConnect();
            }
        } else {
            _startUsbService();
        }
    }

    public void stopDevice() {
        if (_serialService != null) {
            _serialService.serialPortClose();
        }
    }

    public ConnectionStatus getUsbConnectionStatus() {
        return this._serialService.isDeviceConnected();
    }

    public void setArtemEcgVisualiser(ArtemECGVisualiser visualiser, ArtemVisualiserUpdates artemVisualiserUpdates, ArtemEcgUpdates artemEcgUpdates, ArtemUsbDeviceUpdates artemUsbDeviceUpdates) {
        setArtemUsbDeviceUpdatesCallback(artemUsbDeviceUpdates);
        super.setArtemEcgUpdatesCallback(artemEcgUpdates);
        super.setArtemVisualiserUpdatesCallback(artemVisualiserUpdates);
        super.setArtemEcgVisualiser(visualiser);
    }


    public void setArtemUsbDeviceUpdatesCallback(ArtemUsbDeviceUpdates artemUsbDeviceUpdates) {
        this.artemUsbDeviceUpdates = artemUsbDeviceUpdates;
    }

    public boolean isSerialPortConnected() {
        return _isSerialPortConnected;
    }

    private void _startUsbService() {
        if (!SerialServiceUSB.SERVICE_CONNECTED) {
            mContext.startService(new Intent(mContext, SerialServiceUSB.class));
        }
        mContext.bindService(new Intent(mContext, SerialServiceUSB.class), this, Context.BIND_AUTO_CREATE);
    }

    public void setArtemEcgUpdatesCallback(ArtemEcgUpdates artemEcgUpdates) {
        super.setArtemEcgUpdatesCallback(artemEcgUpdates);
    }

    public void setArtemMultiParaUpdatesCallback(ArtemMultiParaUpdates artemMultiParaUpdates) {
        super.setArtemMultiParaUpdatesCallback(artemMultiParaUpdates);
    }

    public void setArtemVisualiserUpdatesCallback(ArtemVisualiserUpdates artemVisualiserUpdates) {
        super.setArtemVisualiserUpdatesCallback(artemVisualiserUpdates);
    }

    public DeviceType getDeviceType() {
        return this.deviceType;
    }

    public void sendMultiParaCommand(MultiParaCommand command) {
        this._serialService.writeToUSB(command.getBytes());
    }

    private void disconnect() {
        this._serialService.disconnect();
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


    public void startGeneratingEcgStrip(String rawEcgData, String dataSeparator) {
        super.startGeneratingEcgStrip(rawEcgData, dataSeparator, mContext);
    }

    @Override
    public void onServiceConnected(ComponentName name, IBinder binder) {
        this._serialService = ((SerialServiceUSB.SerialBinder) binder).getService();
        this._serialService.attach(this);
        this._serialService.setHandler(_mHandler);
        this._serialService.checkForPortConnection();
    }

    @Override
    public void onServiceDisconnected(ComponentName name) {
        this._serialService = null;
    }

    @Override
    public void onSerialConnectError(String error) {
        disconnect();
    }

    @Override
    public void onSerialDisconnect() {
    }

    @Override
    public void onSerialConnect() {
        switch (this.deviceType) {
            case MULTIPARA:
                if (artemUsbDeviceUpdates != null) {
                    artemUsbDeviceUpdates.onUsbStatusChangeEvent(ArtemUsbDeviceStatus.SERIAL_PORT_CONNECTED);
                }
                startRunnableThreadsForPlotting();
                _isSerialPortConnected = true;
                break;
            case ECG:
                if (artemUsbDeviceUpdates != null) {
                    artemUsbDeviceUpdates.onUsbStatusChangeEvent(ArtemUsbDeviceStatus.SERIAL_PORT_CONNECTED);
                }
                startRunnableThreadsForPlotting();
                _isSerialPortConnected = true;
                break;
        }
    }

    @Override
    public void onSerialRead(byte[] data) {
        switch (this.deviceType) {
            case MULTIPARA:
                usbMultiParaRawDataConversion(data);
                break;
            case ECG:
                usbEcgRawDataConversion(data);
                break;
        }
    }

    @Override
    public void onSerialRead(ArrayDeque<byte[]> datas) {
    }

    @Override
    public void onSerialIoError(String error) {
        disconnect();
    }

    private enum Connected {False, Pending, True}

    private class UsbDeviceHandler extends Handler {
        private final ArtemEcgHelper artemEcgHelper;
        private final DeviceType deviceType;

        public UsbDeviceHandler(ArtemEcgHelper artemEcgHelper, DeviceType deviceType) {
            this.artemEcgHelper = artemEcgHelper;
            this.deviceType = deviceType;
        }

        private void identifyDevicePassCallBack() {
            switch (this.deviceType) {
                case MULTIPARA:
                    startDevice();
                    break;
                case ECG:
                    if (artemUsbDeviceUpdates != null) {
                        artemUsbDeviceUpdates.onUsbStatusChangeEvent(ArtemUsbDeviceStatus.ACTION_USB_DEVICE_ATTACHED);
                    }
                    break;
            }
        }

        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {

                case SerialServiceUSB.MESSAGE_USB_ATTACHED:
                    identifyDevicePassCallBack();
                    break;
                case SerialServiceUSB.MESSAGE_USB_DETACHED:
                    if (artemUsbDeviceUpdates != null) {
                        artemUsbDeviceUpdates.onUsbStatusChangeEvent(ArtemUsbDeviceStatus.ACTION_USB_DEVICE_DETACHED);
                    }
                    artemEcgHelper.reset();
                    break;
                case SerialServiceUSB.SERIAL_PORT_CONNECTED:
                    if (artemUsbDeviceUpdates != null) {
                        artemUsbDeviceUpdates.onUsbStatusChangeEvent(ArtemUsbDeviceStatus.SERIAL_PORT_CONNECTED);
                    }
                    artemEcgHelper.startRunnableThreadsForPlotting();
                    _isSerialPortConnected = true;
                    break;
                case SerialServiceUSB.SERIAL_PORT_CLOSED:
                    if (artemUsbDeviceUpdates != null) {
                        artemUsbDeviceUpdates.onUsbStatusChangeEvent(ArtemUsbDeviceStatus.SERIAL_PORT_CLOSED);
                    }
                    artemEcgHelper.stopRunnableThreadsForPlotting();
                    _isSerialPortConnected = false;
                    break;

                case SerialServiceUSB.SERIAL_PORT_UNKNOWN:
                    if (artemUsbDeviceUpdates != null) {
                        artemUsbDeviceUpdates.onUsbStatusChangeEvent(ArtemUsbDeviceStatus.SERIAL_PORT_UNKNOWN);
                    }
                    break;

            }
        }
    }


}

