package com.artem.artemecgdevice.helper.visualiser;

/***
 *Created By Ankit
 **/
public class ArtemVisualiserConstants {
    public static final String plottingHTMLFile = "1.html";
    public static final String plottingWebAsset = "file:///android_asset/" + plottingHTMLFile;
    public static final String generateGraphHTMLFile = "hospitronicViewer.html";
    public static final String generateGraphWebAsset = "file:///android_asset/" + generateGraphHTMLFile;
    public static final String generateStripGraphHTMLFile = "hospitronicViewer_strip.html";
    public static final String generateStripGraphWebAsset = "file:///android_asset/" + generateStripGraphHTMLFile;
    public static final String generateInterfaceName = "ECGGeneratedGraph";
    public static final String generateStripInterfaceName = "ECGStripGeneratedGraph";
    public static final String jsFunctionNameGenerateEcg = "generateEcgImage";
    public static final String jsFunctionNameLivePlotting = "AndroidData";

    public static String generateEcgImageJS(String generateEcgData) {
        return "javascript:" + jsFunctionNameGenerateEcg + "('" + generateEcgData + "')";
    }

    public static String plottingEcgJS(String plottingData) {
        return "javascript:" + jsFunctionNameLivePlotting + "('" + plottingData + "')";
    }

    public static String generateEcgImageJSFlutter(String generateEcgData) {
        return jsFunctionNameGenerateEcg + "('" + generateEcgData + "')";
    }

    public static String plottingEcgJSFlutter(String plottingData) {
        return jsFunctionNameLivePlotting + "('" + plottingData + "')";
    }

    public static String generateEcgStripImageJS(String plottingData) {
        return "javascript:savePageFimalImage_ECG_Strip('" + plottingData + "')";
    }
}
