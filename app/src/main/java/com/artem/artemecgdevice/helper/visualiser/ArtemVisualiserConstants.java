package com.artem.artemecgdevice.helper.visualiser;

/***
 *Created By Ankit
 **/
public class ArtemVisualiserConstants {
    public static final String plottingWebAsset = "file:///android_asset/1.html";
    public static final String generateGraphWebAsset = "file:///android_asset/hospitronicViewer.html";
    public static final String generateStripGraphWebAsset = "file:///android_asset/hospitronicViewer_strip.html";
    public static final String generateInterfaceName = "ECGGeneratedGraph";
    public static final String generateStripInterfaceName = "ECGStripGeneratedGraph";

    public static String generateEcgImageJS(String generateEcgData) {
        return "javascript:generateEcgImage('" + generateEcgData + "')";
    }

    public static String plottingEcgJS(String plottingData) {
        return "javascript:AndroidData('" + plottingData + "')";
    }
}
