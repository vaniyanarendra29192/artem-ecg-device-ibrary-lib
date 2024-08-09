package com.artem.artemecgdevice.helper.serialcommunication.services;

import static com.artem.artemecgdevice.helper.serialcommunication.constant.UsbStateConstant.ACTION_USB_ATTACHED;
import static com.artem.artemecgdevice.helper.serialcommunication.constant.UsbStateConstant.ACTION_USB_DETACHED;
import static com.artem.artemecgdevice.helper.serialcommunication.constant.UsbStateConstant.ACTION_USB_PERMISSION;

import android.app.PendingIntent;
import android.app.Service;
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

import androidx.annotation.Nullable;

import com.artem.artemecgdevice.helper.enumeration.ConnectionStatus;
import com.artem.artemecgdevice.helper.enumeration.SerialPortConnection;
import com.artem.artemecgdevice.helper.serialcommunication.SerialListener;
import com.artem.artemecgdevice.helper.serialcommunication.constant.ArtemDeviceConstant;
import com.artem.artemecgdevice.helper.serialcommunication.usb.SerialSocketUsb;
import com.artem.artemecgdevice.helper.serialcommunication.usb.util.UsbStateReceiver;
import com.artem.artemecgdevice.helper.serialcommunication.usb.util.UsbStateReceiverListener;
import com.artem.artemecgdevice.usbhandshake.ArtemDevicePairing;
import com.artem.artemecgdevice.usbhandshake.PairStatus;
import com.artem.artemecgdevice.usbhandshake.PairingDevice;
import com.artem.artemecgdevice.usbhandshake.UsbSerialDriver;
import com.artem.artemecgdevice.usbhandshake.UsbSerialPort;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;

/***
 * Created By Narendra Vaniya
 * create notification and queue serial data while activity is not in the foreground
 * use listener chain: SerialSocket -> SerialService -> UI fragment
 */
public class SerialServiceUSB extends Service implements SerialListener, UsbStateReceiverListener {


    public static final int MESSAGE_USB_ATTACHED = 213;
    public static final int MESSAGE_USB_DETACHED = 214;
    public static final int SERIAL_PORT_CLOSED = 10;
    public static final int SERIAL_PORT_CONNECTED = 200;
    public static final int SERIAL_PORT_UNKNOWN = 404;
    public static final int SERIAL_PORT_PAIRING = 29192;
    public static final String ACTION_USB_DISCONNECTED = "com.artem.artemecgdevice.USB_DISCONNECTED";
    public static final String ACTION_USB_PERMISSION_GRANTED = "com.artem.artemecgdevice.USB_PERMISSION_GRANTED";
    public static final String ACTION_USB_PERMISSION_NOT_GRANTED = "com.artem.artemecgdevice.USB_PERMISSION_NOT_GRANTED";
    public static boolean SERVICE_CONNECTED = false;
    private final Handler mainLooper;
    private final Queue<QueueItem> queue1, queue2;
    public IBinder binder;
    public UsbDevice device;
    public UsbStateReceiver usbStateReceiver;
    boolean usbPermissionGranted = false;
    private UsbSerialDriver driver;
    private SerialSocketUsb socketUsb;
    private boolean connected;
    private SerialListener listener;
    /**
     * Custom Changes For USB Communication
     */
    private Handler mHandler;
    private UsbManager usbManager;
    private int portNum;
    private boolean serialPortConnected;
    private UsbDeviceConnection connection;
    private UsbSerialPort usbSerialPort;


    public SerialServiceUSB() {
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
        SerialServiceUSB.SERVICE_CONNECTED = false;
        disconnect();
        usbStateReceiver.removeListener(this);
        unregisterReceiver(usbStateReceiver);
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }


    public void connectUsbSocket(SerialSocketUsb socket) {
        try {
            socket.connect(this);
            this.socketUsb = socket;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        connected = true;
    }


    public void disconnect() {
        connected = false; // ignore data,errors while disconnecting
        if (socketUsb != null) {
            socketUsb.disconnect();
            socketUsb = null;
        }
    }


    public void writeToUSB(byte[] data) {
        if (!connected) {
            return;
        }
        try {
            socketUsb.write(data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void setListener(SerialListener listener) {
        this.listener = listener;
    }


    public void detach() {
        if (connected) listener = null;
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
                        }
                    });
                } else {
                    queue2.add(new QueueItem(QueueType.ConnectError, null, error));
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
                        }
                    });
                } else {
                    queue2.add(new QueueItem(QueueType.IoError, null, e));
                }
            }
        }
    }

    public void setHandler(Handler mHandler) {
        this.mHandler = mHandler;
    }

    public void attach(SerialListener listener) {
        if (Looper.getMainLooper().getThread() != Thread.currentThread())
            throw new IllegalArgumentException("not in main thread");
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
        SerialServiceUSB.SERVICE_CONNECTED = true;
        findSerialPortDevice();

    }

    private void setFilter() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(ACTION_USB_PERMISSION);
        filter.addAction(ACTION_USB_DETACHED);
        filter.addAction(ACTION_USB_ATTACHED);

        usbStateReceiver = new UsbStateReceiver();
        usbStateReceiver.addListener(this);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(usbStateReceiver, filter, RECEIVER_EXPORTED);
        } else {
            registerReceiver(usbStateReceiver, filter, RECEIVER_NOT_EXPORTED);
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
            ArtemDevicePairing artemDeviceDriver = new PairingDevice().parringArtemDevice(device);
            if (artemDeviceDriver.getPairStatus() == PairStatus.SUCCESS) {
                driver = artemDeviceDriver.getDeviceDriver();
                requestUserPermission();
            } else {
                if (mHandler != null) {
                    mHandler.obtainMessage(SERIAL_PORT_UNKNOWN).sendToTarget();
                }
            }

        }
    }

    public void setSerialUsbDriver(ArtemDevicePairing driver) {
        this.driver = driver.getDeviceDriver();
        requestUserPermission();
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

    public SerialPortConnection serialPortOpen(Context context) {
        SerialPortConnection status = null;
        if (usbPermissionGranted) {
            Intent intent = new Intent(ACTION_USB_PERMISSION_GRANTED);
            context.sendBroadcast(intent);
            connection = usbManager.openDevice(device);
            try {
                usbSerialPort = this.getDrivers().getPorts().get(this.getPortNumber());
                if (!usbSerialPort.isOpen()) {
                    usbSerialPort.open(getUsbDeviceConnection());
                    if (device.getManufacturerName().equals(ArtemDeviceConstant.FTDIManufacture)){
                        usbSerialPort.setParameters(ArtemDeviceConstant.FTDIBaudRate, UsbSerialPort.DATABITS_8, UsbSerialPort.STOPBITS_1, UsbSerialPort.PARITY_NONE);
                    }
                    status = SerialPortConnection.OPEN;
                } else {
                    status = SerialPortConnection.ALREADYOPEN;
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            requestPermission();
        }
        return status;
    }

    public void requestPermission() {
        requestUserPermission();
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
                SerialServiceUSB.SERVICE_CONNECTED = false;
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (mHandler != null) mHandler.obtainMessage(SERIAL_PORT_CLOSED).sendToTarget();
        }
    }


    @Override
    public void usbAttached(Intent intent) {
        checkForPortConnection();
    }

    @Override
    public void usbDetached() {
        usbPermissionGranted = false;
        sendBroadcast(new Intent(ACTION_USB_DISCONNECTED));
        if (serialPortConnected) {
            try {
                socketUsb.serialPort.close();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        serialPortConnected = false;
        if (mHandler != null) {
            mHandler.obtainMessage(MESSAGE_USB_DETACHED, this.getApplicationContext()).sendToTarget();
        }


    }

    @Override
    public void usbPermissionGrant(Intent intent) {
        if (usbManager.openDevice(device) != null) {
            usbPermissionGranted = true;
            if (mHandler != null) {
                mHandler.obtainMessage(MESSAGE_USB_ATTACHED, this.getApplicationContext()).sendToTarget();
            }
            intent.setAction(ACTION_USB_PERMISSION_GRANTED);
            sendBroadcast(intent);


        } else {
            intent.setAction(ACTION_USB_PERMISSION_NOT_GRANTED);
            sendBroadcast(intent);
        }

    }


    private enum QueueType {Connect, ConnectError, Read, IoError}

    public class SerialBinder extends Binder {
        public SerialServiceUSB getService() {
            return SerialServiceUSB.this;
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

