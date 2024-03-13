package com.artem.artemecgdevice.helper.ecg;

import com.artem.artemecgdevice.helper.interpretation.InterpretationResult;

public interface ArtemMultiParaUpdates {

    void onSpo2PulseAvailable(int spo2,int pulse);
    void onTemperatureData(String temperature);
    void onBloodPressureData(int systolic,int diastolic,int mean);
    void onNewMultiParaRawData(String rawData);


}
