package com.artem.artemecgdevice.helper.serialcommunication.services;


import android.app.Service;
import android.content.Intent;
import android.os.Binder;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;

import com.artem.artemecgdevice.helper.serialcommunication.SerialListenerBluetooth;
import com.artem.artemecgdevice.helper.serialcommunication.bluetooth.SerialSocketBluetooth;
import com.artem.artemecgdevice.helper.enumeration.ConnectionStatus;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.LinkedList;
import java.util.Queue;

/***
 * Created By Narendra Vaniya
 * create notification and queue serial data while activity is not in the foreground
 * use listener chain: SerialSocket -> SerialService -> UI fragment
 */
public class SerialServiceBluetooth extends Service implements SerialListenerBluetooth {


    public static boolean SERVICE_CONNECTED = false;
    private final Handler mainLooper;
    private final Queue<QueueItem> queue1, queue2;
    public IBinder binder;
    private SerialSocketBluetooth socketBluetooth;
    private SerialListenerBluetooth listener;
    private boolean connected;
    private boolean isBluetoothPaired = false;

    public SerialServiceBluetooth() {
        mainLooper = new Handler(Looper.getMainLooper());
        binder = new SerialBinder();
        queue1 = new LinkedList<>();
        queue2 = new LinkedList<>();
    }

    public IBinder getBinder() {
        return binder;
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        SerialServiceBluetooth.SERVICE_CONNECTED = false;
        disConnectBluetooth();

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
        Log.d("Log : ","Connection Establishing... 4 ");
        socket.connect(this);
        Log.d("Log : ","Connection Establishing... 5 ");
        this.socketBluetooth = socket;
        connected = true;
    }


    public void disConnectBluetooth() {
        connected = false; // ignore data,errors while disconnecting
        if (socketBluetooth != null) {
            socketBluetooth.disconnect();
            socketBluetooth = null;
        }
    }


    public void writeToBluetooth(byte[] data) {
        try {
            socketBluetooth.write(data);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }


    public void setListener(SerialListenerBluetooth listener) {
        this.listener = listener;
    }


    public void detach() {
        if (connected) {
            listener = null;
        }
    }


    /**
     * SerialListenerBluetooth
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
                            disConnectBluetooth();
                        }
                    });
                } else {
                    queue2.add(new QueueItem(QueueType.ConnectError, null, error));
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
                            disConnectBluetooth();
                        }
                    });
                } else {
                    queue2.add(new QueueItem(QueueType.IoError, null, e));
                    disConnectBluetooth();
                }
            }
        }
    }


    @Override
    public void onCreate() {
        SerialServiceBluetooth.SERVICE_CONNECTED = true;
    }


    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return Service.START_NOT_STICKY;
    }


    public ConnectionStatus isDeviceConnected() {
        if (this.connected) {
            return ConnectionStatus.CONNECTED;

        } else {
            return ConnectionStatus.DISCONNECTED;
        }
    }


    public boolean isBluetoothPaired() {
        return isBluetoothPaired;
    }

    public void setBluetoothPaired(boolean isPaired) {
        this.isBluetoothPaired = isPaired;
    }


    private enum QueueType {Connect, ConnectError, Read, IoError}

    public class SerialBinder extends Binder {
        public SerialServiceBluetooth getService() {
            return SerialServiceBluetooth.this;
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

