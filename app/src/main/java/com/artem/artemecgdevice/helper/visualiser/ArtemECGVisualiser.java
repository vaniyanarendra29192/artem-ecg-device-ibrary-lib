package com.artem.artemecgdevice.helper.visualiser;

import android.content.Context;
import android.util.AttributeSet;
import android.webkit.WebView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/***
 *Created By Ankit
 **/
public class ArtemECGVisualiser extends WebView {

    public ArtemECGVisualiser(@NonNull Context context) {
        super(context);
    }

    public ArtemECGVisualiser(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public ArtemECGVisualiser(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public ArtemECGVisualiser(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
    }

    public void addDataToView(ViewTypeVisualiser type, String data) {
        switch (type) {
            case livePlotting:
                this.loadUrl(ArtemVisualiserConstants.plottingEcgJS(data));
                break;
            case generateGraph:
                this.loadUrl(ArtemVisualiserConstants.generateEcgImageJS(data));
                break;
            case generateGraphStrip:
                this.loadUrl(ArtemVisualiserConstants.generateEcgStripImageJS(data));
                break;
        }
    }

    public void changeView(ViewTypeVisualiser type) {
        switch (type) {
            case livePlotting:
                this.loadUrl(ArtemVisualiserConstants.plottingWebAsset);
                break;
            case generateGraph:
                this.loadUrl(ArtemVisualiserConstants.generateGraphWebAsset);
                break;
            case generateGraphStrip:
                this.loadUrl(ArtemVisualiserConstants.generateStripGraphWebAsset);
                break;
        }
    }

}
