package com.artem.artemecgdevice.helper.enumeration;

import java.util.Arrays;
import java.util.List;

public enum MultiParaAcknowledgement {

    startMultiParaSuccessful,
    stopMultiParaSuccessful,
    startSpo2Successful,
    startTemperatureSuccessful,
    startBloodPressureSuccessful,
    stopBloodPressureSuccessful,
    getBatteryLevelOne,
    getBatteryLevelTwo,
    getBatteryLevelThree,
    getBatteryLevelFour,
    getBatteryLevelFive;

    public String getCommand(){
        switch (this) {
            case startMultiParaSuccessful:
                return "START_MULTIPARA_OK";
            case stopMultiParaSuccessful:
                return "STOP_MULTIPARA_OK";
            case startSpo2Successful:
                return "GET_SPO2_HEART_OK";
            case startTemperatureSuccessful:
                return "GET_TEMP_OK";
            case startBloodPressureSuccessful:
                return "GET_BP_OK";
            case stopBloodPressureSuccessful:
                return "STOP_BP_OK";
            case getBatteryLevelOne:
                return "BATTERY_STATUS_1";
            case getBatteryLevelTwo:
                return "BATTERY_STATUS_2";
            case getBatteryLevelThree:
                return "BATTERY_STATUS_3";
            case getBatteryLevelFour:
                return "BATTERY_STATUS_4";
            case getBatteryLevelFive:
                return "BATTERY_STATUS_5";
            default:
                return "";
        }
    }


    public List<String> listMultiParaAcknowledgement = Arrays.asList("START_MULTIPARA_OK", "STOP_MULTIPARA_OK","GET_SPO2_HEART_OK","GET_TEMP_OK","GET_BP_OK","STOP_BP_OK");

}
