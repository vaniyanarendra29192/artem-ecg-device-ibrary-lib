package com.artem.artemecgdevice.helper.enumeration;

public enum MultiParaCommand {
    startMultiPara,
    stopMultiPara,
    startSpo2Heart,
    startTemperature,
    startBloodPressure,
    stopBloodPressure,
    getBatteryLevel;

    public byte[] getBytes() {
        switch (this) {
            case startMultiPara:
                return ("START_MULTIPARA").getBytes();
            case stopMultiPara:
                return ("STOP_MULTIPARA").getBytes();
            case startSpo2Heart:
                return ("GET_SPO2_HEART").getBytes();
            case startTemperature:
                return ("GET_TEMP").getBytes();
            case startBloodPressure:
                return ("GET_BP").getBytes();
            case stopBloodPressure:
                return ("STOP_BP").getBytes();
            case getBatteryLevel:
                return ("BATTERY_STATUS").getBytes();
            default:
                return ("").getBytes();
        }
    }

}


