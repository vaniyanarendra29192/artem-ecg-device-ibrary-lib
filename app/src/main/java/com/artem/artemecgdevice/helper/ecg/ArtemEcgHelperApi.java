package com.artem.artemecgdevice.helper.ecg;

import android.content.Context;

import com.artem.artemecgdevice.helper.visualiser.ArtemECGVisualiser;
import com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserUpdates;

/***
 *Created By Ankit
 **/
public interface ArtemEcgHelperApi {
    void setArtemEcgVisualiser(ArtemECGVisualiser visualiser);

    void setArtemEcgUpdatesCallback(ArtemEcgUpdates artemEcgUpdates);

    void setArtemMultiParaUpdatesCallback(ArtemMultiParaUpdates artemMultiParaUpdates);

    void setArtemVisualiserUpdatesCallback(ArtemVisualiserUpdates artemVisualiserUpdates);

    void startGeneratingEcgGraphWithVisualiser();

    void startGeneratingEcgStripGraph();

    void startMeasurementCalculation();

    void startGeneratingEcgGraph();

    void startGeneratingEcgStrip(String rawEcgData, String dataSeparator, Context context);

    void reset();
}
