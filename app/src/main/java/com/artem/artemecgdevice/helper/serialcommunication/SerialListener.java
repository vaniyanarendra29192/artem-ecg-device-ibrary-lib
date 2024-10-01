package com.artem.artemecgdevice.helper.serialcommunication;

import java.util.ArrayDeque;

/***
 * Created By Narendra Vaniya
 **/
public interface SerialListener {
    void onSerialConnect      ();
    void onSerialConnectError (String error);
    void onSerialDisconnect ();
    void onSerialRead         (byte[] data);                // socket -> service
}