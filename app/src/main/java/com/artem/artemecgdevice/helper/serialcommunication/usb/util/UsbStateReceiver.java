package com.artem.artemecgdevice.helper.serialcommunication.usb.util;

import static com.artem.artemecgdevice.helper.serialcommunication.constant.UsbStateConstant.ACTION_USB_ATTACHED;
import static com.artem.artemecgdevice.helper.serialcommunication.constant.UsbStateConstant.ACTION_USB_DETACHED;
import static com.artem.artemecgdevice.helper.serialcommunication.constant.UsbStateConstant.ACTION_USB_PERMISSION;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import java.util.HashSet;
import java.util.Set;

public class UsbStateReceiver extends BroadcastReceiver {

    protected Set<UsbStateReceiverListener> listeners;
    private String _broadCastAction = "";

    public UsbStateReceiver() {
        listeners = new HashSet<UsbStateReceiverListener>();
    }

    @Override
    public void onReceive(Context context, Intent intent) {

        if (intent.getAction().equals(ACTION_USB_PERMISSION)) {
            _broadCastAction = "usbGranted";
        } else if (intent.getAction().equals(ACTION_USB_ATTACHED)) {
            _broadCastAction = "usbAttached";
        } else if (intent.getAction().equals(ACTION_USB_DETACHED)) {
            _broadCastAction = "usbDetached";
        }
        notifyStateToAll(intent);
    }

    public void addListener(UsbStateReceiverListener listener) {
        listeners.add(listener);
    }

    public void removeListener(UsbStateReceiverListener listener) {
        listeners.remove(listener);
    }

    private void notifyState(UsbStateReceiverListener listener, Intent intent) {

        if (_broadCastAction.equals("usbGranted")) {
            listener.usbPermissionGrant(intent);
        } else if (_broadCastAction.equals("usbAttached")) {
            listener.usbAttached(intent);
        } else if (_broadCastAction.equals("usbDetached")) {
            listener.usbDetached();
        }
    }

    private void notifyStateToAll(Intent intent) {
        for (UsbStateReceiverListener listener : listeners)
            notifyState(listener, intent);
    }
}
