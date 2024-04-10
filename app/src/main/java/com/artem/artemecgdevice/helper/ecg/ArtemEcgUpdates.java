package com.artem.artemecgdevice.helper.ecg;

import com.artem.artemecgdevice.helper.interpretation.InterpretationResult;

public interface ArtemEcgUpdates {

    void onEcgGraphGenerated(String base64PngImage, String base64GraphImage);

    void onEcgStripGraphGenerated(String base64PngImage, String base64StripGraphImage);

    void onRecordedRawEcgData(String rawEcgData);

    void onDeviceRawEcgData(String rawEcgData);

    void onMeasurementData(InterpretationResult interpretationResult);

    void onNewPlottingDataAvailable(String newPlottingData);

    void onGenerateEcgDataAvailable(String newPlottingData);

}
