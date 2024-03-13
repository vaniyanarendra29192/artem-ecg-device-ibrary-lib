package com.artem.artemecgdevice.helper.visualiser;

import android.graphics.Bitmap;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.artem.artemecgdevice.helper.ecg.ArtemEcgHelper;

import java.util.Objects;

/***
 *Created By Ankit
 **/
public class ArtemWebClient extends WebViewClient {
    private final ArtemVisualiserUpdates artemVisualiserUpdates;
    private final ArtemEcgHelper artemEcgHelper;

    public ArtemWebClient(ArtemVisualiserUpdates artemVisualiserUpdates,ArtemEcgHelper artemEcgHelper) {
        this.artemVisualiserUpdates = artemVisualiserUpdates;
        this.artemEcgHelper = artemEcgHelper;
    }

    @Override
    public void onPageStarted(WebView view, String url, Bitmap favicon) {
        super.onPageStarted(view, url, favicon);
    }

    @Override
    public void onPageFinished(WebView view, String url) {
        super.onPageFinished(view, url);
        if (Objects.equals(url, ArtemVisualiserConstants.plottingWebAsset)) {
            artemEcgHelper.changeCurrentEcgProcessState();
            if (artemVisualiserUpdates != null) {
                artemVisualiserUpdates.onPlottingWebpageLoadComplete();
            }
        } else if (Objects.equals(url, ArtemVisualiserConstants.generateGraphWebAsset)) {
            artemEcgHelper.startCollectingData();
            if (artemVisualiserUpdates != null) {
                artemVisualiserUpdates.onGenerateEcgWebpageLoadComplete();
            }
        } else if (Objects.equals(url, ArtemVisualiserConstants.generateStripGraphWebAsset)) {
            artemEcgHelper.startGeneratingEcgStripGraph();
            if (artemVisualiserUpdates != null) {
                artemVisualiserUpdates.onGenerateEcgStripWebpageLoadComplete();
            }
        }
    }
}