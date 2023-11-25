package com.artem.artemecgdevice.helper.visualiser;

import static com.artem.artemecgdevice.helper.ecg.GraphHelper.mergeWithGraph;

import android.content.Context;
import android.webkit.JavascriptInterface;

import com.artem.artemecgdevice.helper.ecg.ArtemEcgUpdates;

/***
 *Created By Ankit
 **/
public class ArtemGenerateEcgJSInterface {

    private final ArtemEcgUpdates artemEcgUpdates;
    private final Context mContext;

    public ArtemGenerateEcgJSInterface(ArtemEcgUpdates artemEcgUpdates, Context mContext) {
        this.artemEcgUpdates = artemEcgUpdates;
        this.mContext = mContext;
    }

    @JavascriptInterface
    public void postMessage(String imageBase) {
        if (artemEcgUpdates != null) {
            artemEcgUpdates.onEcgGraphGenerated(imageBase, mergeWithGraph(imageBase, mContext));
        }
    }
}
