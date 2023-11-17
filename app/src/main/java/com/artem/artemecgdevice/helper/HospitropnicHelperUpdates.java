package com.artem.artemecgdevice.helper;

import com.artem.artemecgdevice.helper.interpretation.InterpretationResult;

public interface HospitropnicHelperUpdates {
    public void onNewPlottingData(String plottingData);

    public void onGenerateEcgData(String generateEcgData);

    public void onEcgGraphGeneratedPng(String base64GraphImage);

    public void onRawEcgData(String rawEcgData);

    public void onMeasurementData(InterpretationResult interpretationResult);

    public void onUsbStatusChangeEvent(HospitronicHelperUsbStatus status);

    public void onPlottingWebpageLoadComplete();

    public void onGenerateEcgWebpageLoadComplete();

}
