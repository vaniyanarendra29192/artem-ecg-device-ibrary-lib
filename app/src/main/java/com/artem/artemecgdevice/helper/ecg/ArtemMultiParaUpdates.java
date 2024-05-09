package com.artem.artemecgdevice.helper.ecg;

import com.artem.artemecgdevice.helper.enumeration.MultiParaAcknowledgement;

public interface ArtemMultiParaUpdates {

    void onSpo2PulseAvailable(int spo2,int pulse);
    void onTemperatureData(String temperature);
    void onBloodPressureData(int systolic,int diastolic,int mean);
    void onAcknowledgementData(MultiParaAcknowledgement acknowledgement);
    void onNewMultiParaDecodedRawData(String rawData);
    void onNewMultiParaEncodedRawData(String rawData);
}
