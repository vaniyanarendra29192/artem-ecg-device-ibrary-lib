package com.artem.artemecgdevice.helper.serialcommunication;


import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbManager;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;

import com.artem.artemecgdevice.helper.enumeration.ConnectionStatus;
import com.artem.artemecgdevice.helper.enumeration.DeviceType;
import com.artem.artemecgdevice.helper.serialcommunication.bluetooth.SerialSocketBluetooth;
import com.artem.artemecgdevice.helper.serialcommunication.usb.CustomProber;
import com.artem.artemecgdevice.helper.serialcommunication.usb.SerialSocketUsb;
import com.artem.artemecgdevice.helper.serialcommunication.usb.driver.CdcAcmSerialDriver;
import com.artem.artemecgdevice.helper.serialcommunication.usb.driver.ProbeTable;
import com.artem.artemecgdevice.helper.serialcommunication.usb.driver.UsbSerialDriver;
import com.artem.artemecgdevice.helper.serialcommunication.usb.driver.UsbSerialPort;
import com.artem.artemecgdevice.helper.serialcommunication.usb.driver.UsbSerialProber;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;

/***
 * Created By Narendra Vaniya
 * create notification and queue serial data while activity is not in the foreground
 * use listener chain: SerialSocket -> SerialService -> UI fragment
 */
public class SerialService extends Service implements SerialListener {


    public static final int MESSAGE_USB_ATTACHED = 213;
    public static final int MESSAGE_USB_DETACHED = 214;
    public static final int SERIAL_PORT_CONNECTED = 200;
    public static final String ACTION_USB_ATTACHED = "android.hardware.usb.action.USB_DEVICE_ATTACHED";
    public static final String ACTION_USB_DETACHED = "android.hardware.usb.action.USB_DEVICE_DETACHED";
    public static final String ACTION_NO_USB = "com.artem.artemecgdevice.NO_USB";
    public static final String ACTION_USB_DISCONNECTED = "com.artem.artemecgdevice.USB_DISCONNECTED";
    public static final String ACTION_USB_PERMISSION_GRANTED = "com.artem.artemecgdevice.USB_PERMISSION_GRANTED";
    public static final String ACTION_USB_PERMISSION_NOT_GRANTED = "com.artem.artemecgdevice.USB_PERMISSION_NOT_GRANTED";
    public static final int SERIAL_PORT_CLOSED = 10;
    private static final String ACTION_USB_PERMISSION = "com.artem.artemecgdevice.USB_PERMISSION";
    private final Handler mainLooper;
    private final Queue<QueueItem> queue1, queue2;
    public IBinder binder;
    public UsbDevice device;
    boolean usbPermissionGranted = false;
    public static boolean SERVICE_CONNECTED = false;
    UsbSerialDriver driver;
    private SerialSocketBluetooth socketBluetooth;
    private SerialSocketUsb socketUsb;
    private SerialListener listener;
    private boolean connected;
    /**
     * Custom Changes For USB Communication
     */
    private Handler mHandler;
    private UsbManager usbManager;
    private int deviceId, portNum;
    private boolean serialPortConnected;
    public final BroadcastReceiver usbReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent arg1) {

            if (arg1.getAction().equals(ACTION_USB_PERMISSION)) {
                if (usbManager.openDevice(device) != null) {
                    usbPermissionGranted = true;
                    arg1.setAction(ACTION_USB_PERMISSION_GRANTED);
                    context.sendBroadcast(arg1);
                    if (mHandler != null) {
                        mHandler.obtainMessage(MESSAGE_USB_ATTACHED, context).sendToTarget();
                    }
                } else {
                    arg1.setAction(ACTION_USB_PERMISSION_NOT_GRANTED);
                    context.sendBroadcast(arg1);
                }
            } else if (arg1.getAction().equals(ACTION_USB_ATTACHED)) {
                checkForPortConnection();
            } else if (arg1.getAction().equals(ACTION_USB_DETACHED)) {
                // Usb device was disconnected. send an intent to the Main Activity
                usbPermissionGranted = false;
                Intent intent = new Intent(ACTION_USB_DISCONNECTED);
                context.sendBroadcast(intent);
                if (serialPortConnected) {
                    try {
                        socketUsb.serialPort.close();
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }

                }
                serialPortConnected = false;
                if (mHandler != null) {
                    mHandler.obtainMessage(MESSAGE_USB_DETACHED, context).sendToTarget();
                }
            }
        }
    };
    private UsbDeviceConnection connection;
    private UsbSerialPort usbSerialPort;


    /**
     * Lifecylce
     */
    public SerialService() {
        mainLooper = new Handler(Looper.getMainLooper());
        binder = new SerialBinder();
        queue1 = new LinkedList<>();
        queue2 = new LinkedList<>();
    }

    public IBinder getBinder() {
        return binder;
    }

    public SerialSocketUsb getSocket() {
        return socketUsb;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        SerialService.SERVICE_CONNECTED = false;
        disConnectBluetooth();
        disConnectUsb();
        unregisterReceiver(usbReceiver);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    /**
     * Api
     */
    public void connectBluetoothSocket(SerialSocketBluetooth socket) throws IOException {
        socket.connect(this);
        this.socketBluetooth = socket;
        connected = true;
    }

    public void connectUsbSocket(SerialSocketUsb socket) {
        try {
            socket.connect(this);
            this.socketUsb=socket;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        connected = true;
    }

    public void disConnectBluetooth() {
        connected = false; // ignore data,errors while disconnecting
        cancelNotification();
        if (socketBluetooth != null) {
            socketBluetooth.disconnect();
            socketBluetooth = null;
        }
    }

    public void disConnectUsb() {
        connected = false; // ignore data,errors while disconnecting
        cancelNotification();
        if (socketUsb != null) {
            socketUsb.disconnect();
            socketUsb = null;
        }
    }

    public void writeToBluetooth(byte[] data) {
        if (!connected) {
        }
        try {
            socketBluetooth.write(data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void writeToUSB(byte[] data) {
        if (!connected) {
            //    Toast.makeText(getApplicationContext(),"Bluetooth Connection Error",Toast.LENGTH_LONG).show();
            //   return;
        }
        try {
            socketUsb.write(data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void attach(SerialListener listener) {
        if (Looper.getMainLooper().getThread() != Thread.currentThread())
            throw new IllegalArgumentException("not in main thread");
        cancelNotification();
        // use synchronized() to prevent new items in queue2
        // new items will not be added to queue1 because mainLooper.post and attach() run in main thread
        synchronized (this) {
            this.listener = listener;
        }
        for (QueueItem item : queue1) {
            switch (item.type) {
                case Connect:
                    listener.onSerialConnect();
                    break;
                case ConnectError:
                    listener.onSerialConnectError(String.valueOf(item.e));
                    break;
                case Read:
                    listener.onSerialRead(item.data);
                    break;
                case IoError:
                    listener.onSerialIoError(String.valueOf(item.e));
                    break;
            }
        }
        for (QueueItem item : queue2) {
            switch (item.type) {
                case Connect:
                    listener.onSerialConnect();
                    break;
                case ConnectError:
                    listener.onSerialConnectError(String.valueOf(item.e));
                    break;
                case Read:
                    listener.onSerialRead(item.data);
                    break;
                case IoError:
                    listener.onSerialIoError(String.valueOf(item.e));
                    break;
            }
        }
        queue1.clear();
        queue2.clear();
    }

    public void detach() {
        if (connected)
            createNotification();
        // items already in event queue (posted before detach() to mainLooper) will end up in queue1
        // items occurring later, will be moved directly to queue2
        // detach() and mainLooper.post run in the main thread, so all items are caught
        listener = null;
    }

    private void createNotification() {

    }

    private void cancelNotification() {
        stopForeground(true);
    }

    /**
     * SerialListener
     */
    public void onSerialConnect() {
        if (connected) {
            synchronized (this) {
                if (listener != null) {
                    mainLooper.post(() -> {
                        if (listener != null) {
                            listener.onSerialConnect();
                        } else {
                            queue1.add(new QueueItem(QueueType.Connect, null, null));
                        }
                    });
                } else {
                    queue2.add(new QueueItem(QueueType.Connect, null, null));
                }
            }
        }
    }

    @Override
    public void onSerialConnectError(String error) {
        if (connected) {
            synchronized (this) {
                if (listener != null) {
                    mainLooper.post(() -> {
                        if (listener != null) {
                            listener.onSerialConnectError(error);
                        } else {
                            queue1.add(new QueueItem(QueueType.ConnectError, null, error));
                            cancelNotification();
                            disConnectBluetooth();
                        }
                    });
                } else {
                    queue2.add(new QueueItem(QueueType.ConnectError, null, error));
                    cancelNotification();
                    disConnectBluetooth();
                }
            }
        }
    }

    @Override
    public void onSerialDisconnect() {

        listener.onSerialDisconnect();
    }

    public void onSerialRead(byte[] data) {
        if (connected) {
            synchronized (this) {
                if (listener != null) {
                    mainLooper.post(() -> {
                        if (listener != null) {
                            listener.onSerialRead(data);
                        } else {
                            queue1.add(new QueueItem(QueueType.Read, data, null));
                        }
                    });
                } else {
                    queue2.add(new QueueItem(QueueType.Read, data, null));
                }
            }
        }
    }

    @Override
    public void onSerialRead(ArrayDeque<byte[]> datas) {

    }

    public void onSerialIoError(String e) {
        if (connected) {
            synchronized (this) {
                if (listener != null) {
                    mainLooper.post(() -> {
                        if (listener != null) {
                            listener.onSerialIoError(String.valueOf(e));
                        } else {
                            queue1.add(new QueueItem(QueueType.IoError, null, e));
                            cancelNotification();
                            disConnectBluetooth();
                        }
                    });
                } else {
                    queue2.add(new QueueItem(QueueType.IoError, null, e));
                    cancelNotification();
                    disConnectBluetooth();
                }
            }
        }
    }

    public UsbDeviceConnection getUsbDeviceConnection() {
        return connection;

    }


    public int getPortNumber() {
        return portNum;

    }

    public UsbSerialDriver getDrivers() {
        return driver;

    }

    @Override
    public void onCreate() {
        setFilter();
        usbManager = (UsbManager) getSystemService(Context.USB_SERVICE);
        SerialService.SERVICE_CONNECTED = true;
        findSerialPortDevice();
    }

    private void setFilter() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(ACTION_USB_PERMISSION);
        filter.addAction(ACTION_USB_DETACHED);
        filter.addAction(ACTION_USB_ATTACHED);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(usbReceiver, filter, Context.RECEIVER_EXPORTED);
        } else {
            registerReceiver(usbReceiver, filter);
        }
    }

    public void findSerialPortDevice() {
        HashMap<String, UsbDevice> availableDrivers = usbManager.getDeviceList();
        if (availableDrivers.isEmpty()) {
            return;
        }
        for (UsbDevice device : usbManager.getDeviceList().values()) {
            this.device = device;
            this.portNum = 0;
            driver = UsbSerialProber.getDefaultProber().probeDevice(device);
            requestUserPermission();

        }
    }



    private void requestUserPermission() {
        PendingIntent mPendingIntent = PendingIntent.getBroadcast(this, 0, new Intent(ACTION_USB_PERMISSION), PendingIntent.FLAG_IMMUTABLE);
        usbManager.requestPermission(device, mPendingIntent);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return Service.START_NOT_STICKY;
    }

    public void checkForPortConnection() {
        if (!serialPortConnected) {
            findSerialPortDevice(); // A USB device has been attached. Try to open it as a Serial port
        }
    }
    public UsbSerialPort getUsbSerialPort() {
        return usbSerialPort;

    }

    public void serialPortOpen(Context context, DeviceType artemDevice) {
        if (usbPermissionGranted) {
            Intent intent = new Intent(ACTION_USB_PERMISSION_GRANTED);
            context.sendBroadcast(intent);
            connection = usbManager.openDevice(device);

            try {
                usbSerialPort = this.getDrivers().getPorts().get(this.getPortNumber());
                usbSerialPort.open(getUsbDeviceConnection());
                usbSerialPort.setParameters(500000, UsbSerialPort.DATABITS_8, UsbSerialPort.STOPBITS_1, UsbSerialPort.PARITY_NONE);

            } catch (IOException e) {
                throw new RuntimeException(e);
            }




        } else {
            requestPermission();
        }
    }

    public void requestPermission() {
        requestUserPermission();
    }

    public void setHandler(Handler mHandler) {
        this.mHandler = mHandler;
    }

    public ConnectionStatus isDeviceConnected() {
        if (usbPermissionGranted) {
            return ConnectionStatus.CONNECTED;

        } else {
            return ConnectionStatus.DISCONNECTED;
        }
    }

    public void serialPortClose() {
        if (usbPermissionGranted) {
            try {
                socketUsb.serialPort.close();
                getSocket().disconnect();
                SerialService.SERVICE_CONNECTED = false;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (mHandler != null)
                mHandler.obtainMessage(SERIAL_PORT_CLOSED).sendToTarget();
        }
    }

    private enum QueueType {Connect, ConnectError, Read, IoError}

    public class SerialBinder extends Binder {
        public SerialService getService() {
            return SerialService.this;
        }
    }

    private class QueueItem {
        QueueType type;
        byte[] data;
        String e;

        QueueItem(QueueType type, byte[] data, String e) {
            this.type = type;
            this.data = data;
            this.e = e;
        }
    }


}

