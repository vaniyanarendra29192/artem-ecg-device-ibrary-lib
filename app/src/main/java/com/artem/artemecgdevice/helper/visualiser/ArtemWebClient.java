package com.artem.artemecgdevice.helper.visualiser;

import android.graphics.Bitmap;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.artem.artemecgdevice.ArtemUsbEcgDeviceHelper;

import java.util.Objects;

/***
 *Created By Ankit
 **/
public class ArtemWebClient extends WebViewClient {
    private final ArtemVisualiserUpdates artemVisualiserUpdates;

    public ArtemWebClient(ArtemVisualiserUpdates artemVisualiserUpdates) {
        this.artemVisualiserUpdates = artemVisualiserUpdates;
    }

    @Override
    public void onPageStarted(WebView view, String url, Bitmap favicon) {
        super.onPageStarted(view, url, favicon);
    }

    @Override
    public void onPageFinished(WebView view, String url) {
        super.onPageFinished(view, url);
        if (Objects.equals(url, ArtemVisualiserConstants.plottingWebAsset)) {
            ArtemUsbEcgDeviceHelper.getInstance()._changeCurrentEcgProcessState();
            if (artemVisualiserUpdates != null) {
                artemVisualiserUpdates.onPlottingWebpageLoadComplete();
            }
        } else if (Objects.equals(url, ArtemVisualiserConstants.generateGraphWebAsset)) {
            ArtemUsbEcgDeviceHelper.getInstance().startCollectingData();
            if (artemVisualiserUpdates != null) {
                artemVisualiserUpdates.onGenerateEcgWebpageLoadComplete();
            }
        } else if (Objects.equals(url, ArtemVisualiserConstants.generateStripGraphWebAsset)) {
            ArtemUsbEcgDeviceHelper.getInstance().startGeneratingEcgStripGraph();
            if (artemVisualiserUpdates != null) {
                artemVisualiserUpdates.onGenerateEcgStripWebpageLoadComplete();
            }
        }
    }
}