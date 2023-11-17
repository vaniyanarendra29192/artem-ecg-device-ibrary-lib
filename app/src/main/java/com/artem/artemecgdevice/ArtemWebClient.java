package com.artem.artemecgdevice;

import android.graphics.Bitmap;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.artem.artemecgdevice.helper.HospitronicConstants;

import java.util.Objects;

/***
 *Created By Ankit
 **/
public class ArtemWebClient extends WebViewClient {
    public ArtemWebClient() {
    }

    @Override
    public void onPageStarted(WebView view, String url, Bitmap favicon) {
        super.onPageStarted(view, url, favicon);
    }

    @Override
    public void onPageFinished(WebView view, String url) {
        super.onPageFinished(view, url);
        if (Objects.equals(url, HospitronicConstants.plottingWebAsset)) {
            HospitronicHelper.getInstance().hospitropnicHelperUpdates.onPlottingWebpageLoadComplete();
        } else if (Objects.equals(url, HospitronicConstants.generateGraphWebAsset)) {
            HospitronicHelper.getInstance().hospitropnicHelperUpdates.onGenerateEcgWebpageLoadComplete();
        }
    }
}