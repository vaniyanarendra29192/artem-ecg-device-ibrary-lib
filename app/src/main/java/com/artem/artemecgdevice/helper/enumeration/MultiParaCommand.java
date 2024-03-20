package com.artem.artemecgdevice.helper.enumeration;

public enum MultiParaCommand {
    startMultiPara,
    startSpo2Heart,
    startTemperature,
    startBloodPressure;

    public byte[] getBytes() {
        switch (this) {
            case startMultiPara:
                return ("START_MULTIPARA").getBytes();
            case startSpo2Heart:
                return ("GET_SPO2_HEART").getBytes();
            case startTemperature:
                return ("GET_TEMP").getBytes();
            case startBloodPressure:
                return ("GET_BP").getBytes();
            default:
                return ("").getBytes();
        }
    }
}


