package com.artem.artemecgdevice.helper.interpretation;

public class FindQRSResultData {
    double[] msAnaPoints;
    double[] msQPoint;

    public FindQRSResultData(double[] msAnaPoints, double[] msQPoint) {
        this.msAnaPoints = msAnaPoints;
        this.msQPoint = msQPoint;
    }
}
