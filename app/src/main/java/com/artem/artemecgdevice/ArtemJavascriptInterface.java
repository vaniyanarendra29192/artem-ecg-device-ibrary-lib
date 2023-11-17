package com.artem.artemecgdevice;

import android.webkit.JavascriptInterface;

/***
 *Created By Ankit
 **/
public class ArtemJavascriptInterface {


    ArtemJavascriptInterface( ) {

    }

    @JavascriptInterface
    public void postMessage(String imageBase) {
        HospitronicHelper.getInstance().hospitropnicHelperUpdates.onEcgGraphGeneratedPng(imageBase);
    }
}
