package com.artem.artemecgdevice;

import static com.artem.artemecgdevice.helper.usbmanager.UsbService.MESSAGE_FROM_SERIAL_PORT_ARTEM_ECG;
import static com.artem.artemecgdevice.helper.usbmanager.UsbService.MESSAGE_FROM_SERIAL_PORT_ARTEM_MULTIPARA;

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
import com.artem.artemecgdevice.helper.usbmanager.ArtemUsbDeviceStatus;
import com.artem.artemecgdevice.helper.usbmanager.ArtemUsbDeviceUpdates;
import com.artem.artemecgdevice.helper.usbmanager.ConnectionStatus;
import com.artem.artemecgdevice.helper.usbmanager.DeviceType;
import com.artem.artemecgdevice.helper.usbmanager.MultiParaCommand;
import com.artem.artemecgdevice.helper.usbmanager.UsbService;
import com.artem.artemecgdevice.helper.visualiser.ArtemECGVisualiser;
import com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserUpdates;


/***
 *Created By Ankit
 **/

public class ArtemUsbEcgDeviceHelper extends ArtemEcgHelper {
    private static ArtemUsbEcgDeviceHelper _helperInstance = null;
    private final _UsbDeviceHandler _mHandler;
    private final Context mContext;
    private final DeviceType deviceType;
    private ArtemUsbDeviceUpdates artemUsbDeviceUpdates;
    private UsbService _usbService;
    private ServiceConnection _usbConnection;
    private boolean _isSerialPortConnected;

    private ArtemUsbEcgDeviceHelper(Context context, DeviceType deviceType) {
        super();
        this.mContext = context;
        this.deviceType = deviceType;
        _setServiceConnection();
        _mHandler = new _UsbDeviceHandler(this);
        _startUsbService();
    }

    public static synchronized ArtemUsbEcgDeviceHelper initialize(Context activity, DeviceType deviceType) {
        if (_helperInstance == null) {
            _helperInstance = new ArtemUsbEcgDeviceHelper(activity, deviceType);
        }
        return _helperInstance;
    }

    public static synchronized ArtemUsbEcgDeviceHelper getInstance() {
        return _helperInstance;
    }

    private void _setServiceConnection() {
        _usbConnection = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName arg0, IBinder arg1) {
                _usbService = ((UsbService.UsbBinder) arg1).getService();
                _usbService.setHandler(_mHandler);
                _usbService.checkForPortConnection();
            }

            @Override
            public void onServiceDisconnected(ComponentName arg0) {
                _usbService = null;
            }
        };
    }


    public void setArtemEcgUpdatesCallback(ArtemEcgUpdates artemEcgUpdates) {
        super.setArtemEcgUpdatesCallback(artemEcgUpdates);
    }

    public void setArtemMultiParaUpdatesCallback(ArtemMultiParaUpdates artemMultiParaUpdates) {
        super.setArtemMultiParaUpdatesCallback(artemMultiParaUpdates);
    }

    public void setArtemUsbDeviceUpdatesCallback(ArtemUsbDeviceUpdates artemUsbDeviceUpdates) {
        this.artemUsbDeviceUpdates = artemUsbDeviceUpdates;
    }

    public void setArtemVisualiserUpdatesCallback(ArtemVisualiserUpdates artemVisualiserUpdates) {
        super.setArtemVisualiserUpdatesCallback(artemVisualiserUpdates);
    }


    private void _startUsbService() {
        if (!UsbService.SERVICE_CONNECTED) {
            Intent startService = new Intent(mContext, UsbService.class);
            mContext.startService(startService);
        }
        Intent bindingIntent = new Intent(mContext, UsbService.class);
        mContext.bindService(bindingIntent, _usbConnection, Context.BIND_AUTO_CREATE);
    }

    public void startDevice() {
        if (_usbService != null) {
            _usbService.serialPortOpen(mContext, this.deviceType);
        } else {
            _startUsbService();
        }
    }

    public DeviceType getDeviceType() {
        return this.deviceType;
    }

    public void sendMultiParaCommand(MultiParaCommand command) {
        _usbService.write(command.getBytes());
    }

    public void stopDevice() {
        if (_usbService != null) {
            _usbService.serialPortClose();
        }
    }

    public void startGeneratingEcgGraphWithVisualiser() {
        super.startGeneratingEcgGraphWithVisualiser();
    }

    public void startGeneratingEcgGraph() {
        super.startGeneratingEcgGraph();
    }

    public void startMeasurementCalculation() {
        super.startMeasurementCalculation();
    }

    public void reset() {
        super.reset();
    }

    public ConnectionStatus getUsbConnectionStatus() {
        return this._usbService.isDeviceConnected();
    }

    public void setArtemEcgVisualiser(ArtemECGVisualiser visualiser, ArtemVisualiserUpdates artemVisualiserUpdates, ArtemEcgUpdates artemEcgUpdates,ArtemUsbDeviceUpdates artemUsbDeviceUpdates) {
        this.artemUsbDeviceUpdates = artemUsbDeviceUpdates;
        super.setArtemEcgUpdatesCallback(artemEcgUpdates);
        super.setArtemVisualiserUpdatesCallback(artemVisualiserUpdates);
        super.setArtemEcgVisualiser(visualiser);
    }

    public void startGeneratingEcgStrip(String rawEcgData, String dataSeparator) {
        super.startGeneratingEcgStrip(rawEcgData, dataSeparator, mContext);
    }

    public boolean isSerialPortConnected() {
        return _isSerialPortConnected;
    }

    private class _UsbDeviceHandler extends Handler {
        private final ArtemEcgHelper artemEcgHelper;

        public _UsbDeviceHandler(ArtemEcgHelper artemEcgHelper) {
            this.artemEcgHelper = artemEcgHelper;
        }

        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {

                case UsbService.MESSAGE_USB_ATTACHED:
                    if (artemUsbDeviceUpdates != null) {
                        artemUsbDeviceUpdates.onUsbStatusChangeEvent(ArtemUsbDeviceStatus.ACTION_USB_DEVICE_ATTACHED);
                    }
                    break;
                case UsbService.MESSAGE_USB_DETACHED:
                    if (artemUsbDeviceUpdates != null) {
                        artemUsbDeviceUpdates.onUsbStatusChangeEvent(ArtemUsbDeviceStatus.ACTION_USB_DEVICE_DETACHED);
                    }
                    artemEcgHelper.reset();
                    break;
                case MESSAGE_FROM_SERIAL_PORT_ARTEM_ECG:
                    artemEcgHelper.addRawCdcEcgDataToSamples((byte[]) msg.obj);
                    break;
                case MESSAGE_FROM_SERIAL_PORT_ARTEM_MULTIPARA:
                    artemEcgHelper.addRawMultiParaDataToSamples((byte[]) msg.obj);
                    break;
                case UsbService.MESSAGE_FROM_SERIAL_PORT_FTDI:
                    artemEcgHelper.addRawFtdiEcgDataToSamples((byte[]) msg.obj);
                    break;
                case UsbService.SERIAL_PORT_CONNECTED:
                    if (artemUsbDeviceUpdates != null) {
                        artemUsbDeviceUpdates.onUsbStatusChangeEvent(ArtemUsbDeviceStatus.SERIAL_PORT_CONNECTED);
                    }
                    artemEcgHelper.startRunnableThreadsForPlotting();
                    _isSerialPortConnected = true;
                    break;
                case UsbService.SERIAL_PORT_CLOSED:
                    if (artemUsbDeviceUpdates != null) {
                        artemUsbDeviceUpdates.onUsbStatusChangeEvent(ArtemUsbDeviceStatus.SERIAL_PORT_CLOSED);
                    }
                    artemEcgHelper.stopRunnableThreadsForPlotting();
                    _isSerialPortConnected = false;
                    break;
            }
        }
    }
}

