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
import com.artem.artemecgdevice.helper.usbmanager.ArtemUsbDeviceStatus;
import com.artem.artemecgdevice.helper.usbmanager.ArtemUsbDeviceUpdates;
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
    private ArtemUsbDeviceUpdates artemUsbDeviceUpdates;
    private UsbService _usbService;
    private ServiceConnection _usbConnection;

    private ArtemUsbEcgDeviceHelper(Context context) {
        super();
        this.mContext = context;
        _setServiceConnection();
        _mHandler = new _UsbDeviceHandler(this);
        _startUsbService();
    }

    public static synchronized ArtemUsbEcgDeviceHelper initialize(Context activity) {
        if (_helperInstance == null) {
            _helperInstance = new ArtemUsbEcgDeviceHelper(activity);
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
            _usbService.serialPortOpen(mContext);
        } else {
            _startUsbService();
        }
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
        stopDevice();
        super.startMeasurementCalculation();
    }

    public void reset() {
        super.reset();
    }


    public void setArtemEcgVisualiser(ArtemECGVisualiser visualiser) {
        super.setArtemEcgVisualiser(visualiser);
    }

    public void startGeneratingEcgStrip(String rawEcgData,String dataSeparator) {
        super.startGeneratingEcgStrip(rawEcgData,dataSeparator,mContext);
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
                    reset();
                    break;
                case UsbService.MESSAGE_FROM_SERIAL_PORT:
                    artemEcgHelper.addRawCdcEcgDataToSamples((byte[]) msg.obj);
                    break;
                case UsbService.MESSAGE_FROM_SERIAL_PORT_FTDI:
                    artemEcgHelper.addRawFtdiEcgDataToSamples((byte[]) msg.obj);
                    break;
                case UsbService.SERIAL_PORT_CONNECTED:
                    if (artemUsbDeviceUpdates != null) {
                        artemUsbDeviceUpdates.onUsbStatusChangeEvent(ArtemUsbDeviceStatus.SERIAL_PORT_CONNECTED);
                    }
                    artemEcgHelper.startRunnableThreadsForPlotting();
                    break;
                case UsbService.SERIAL_PORT_CLOSED:
                    if (artemUsbDeviceUpdates != null) {
                        artemUsbDeviceUpdates.onUsbStatusChangeEvent(ArtemUsbDeviceStatus.SERIAL_PORT_CLOSED);
                    }
                    artemEcgHelper.stopRunnableThreadsForPlotting();
                    break;
            }
        }
    }
}

