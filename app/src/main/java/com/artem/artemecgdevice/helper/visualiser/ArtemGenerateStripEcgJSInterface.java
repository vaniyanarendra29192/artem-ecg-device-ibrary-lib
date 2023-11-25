package com.artem.artemecgdevice.helper.visualiser;

import static com.artem.artemecgdevice.helper.ecg.GraphHelper.mergeWithStripGraph;

import android.content.Context;
import android.webkit.JavascriptInterface;

import com.artem.artemecgdevice.helper.ecg.ArtemEcgUpdates;

/***
 *Created By Ankit
 **/
public class ArtemGenerateStripEcgJSInterface {

    private final ArtemEcgUpdates artemEcgUpdates;
    private final Context mContext;

    public ArtemGenerateStripEcgJSInterface(ArtemEcgUpdates artemEcgUpdates, Context mContext) {
        this.artemEcgUpdates = artemEcgUpdates;
        this.mContext = mContext;
    }

    @JavascriptInterface
    public void postMessage(String imageBase) {
        if (artemEcgUpdates != null) {
            artemEcgUpdates.onEcgStripGraphGenerated(imageBase, mergeWithStripGraph(imageBase, mContext));
        }
    }
}
