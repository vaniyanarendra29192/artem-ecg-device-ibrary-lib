package com.artem.artemecgdevice.helper.enumeration;

public enum MultiParaAcknowledgement {
    startMultiParaSuccessful,
    stopMultiParaSuccessful,
    startSpo2Successful,
    startTemperatureSuccessful,
    startBloodPressureSuccessful,
    stopBloodPressureSuccessful,
    getBatteryLevelZero,
    getBatteryLevelOne,
    getBatteryLevelTwo,
    getBatteryLevelThree,
    getBatteryLevelFour,
    getBatteryLevelFive;
    public String getCommand(){
        switch (this) {
            case startMultiParaSuccessful:
                return "START_MULTIPARA_OK\n";
            case stopMultiParaSuccessful:
                return "STOP_MULTIPARA_OK\n";
            case startSpo2Successful:
                return "GET_SPO2_HEART_OK\n";
            case startTemperatureSuccessful:
                return "GET_TEMP_OK\n";
            case startBloodPressureSuccessful:
                return "GET_BP_OK\n";
            case stopBloodPressureSuccessful:
                return "STOP_BP_OK\n";
            case getBatteryLevelZero:
                return "BATTERY_STATUS_0\n";
            case getBatteryLevelOne:
                return "BATTERY_STATUS_1\n";
            case getBatteryLevelTwo:
                return "BATTERY_STATUS_2\n";
            case getBatteryLevelThree:
                return "BATTERY_STATUS_3\n";
            case getBatteryLevelFour:
                return "BATTERY_STATUS_4\n";
            case getBatteryLevelFive:
                return "BATTERY_STATUS_5\n";
            default:
                return "";
        }
    }
}
