package com.artem.artemecgdevice.helper.interpretation_optimized;

public class FindQRSResultData {
    double[] msAnaPoints;
    double[] msQPoint;
    double heartRate;

    EcgsLeadData[] samples2400;

    NegativelPositiveQrs[] negativePositiveQrs;
    EcgsLeadData[] analysisDifference;

    public EcgsLeadData[] getAnalysisDifference() {
        analysisDifference = new EcgsLeadData[getSamples2400().length];
        analysisDifference[0]=new EcgsLeadData(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0);
        return analysisDifference;
    }

    public void setAnalysisDifference(EcgsLeadData[] analysisDifference) {
        this.analysisDifference = analysisDifference;
    }

    public NegativelPositiveQrs[] getNegativePositiveQrs() {
        negativePositiveQrs = new NegativelPositiveQrs[Constant.TOTAL_LEADS];
        return negativePositiveQrs;
    }

    public void setNegativePositiveQrs(NegativelPositiveQrs[] negativelPositiveQrs) {
        this.negativePositiveQrs = negativelPositiveQrs;
    }

    public FindQRSResultData() {

    }

    public FindQRSResultData(double[] msAnaPoints, double[] msQPoint, double heartRate) {
        this.msAnaPoints = msAnaPoints;
        this.msQPoint = msQPoint;
        this.heartRate = heartRate;
    }

    public double[] getMsAnaPoints() {
        return msAnaPoints;
    }

    public void setMsAnaPoints(double[] msAnaPoints) {
        this.msAnaPoints = msAnaPoints;
    }

    public double[] getMsQPoint() {
        return msQPoint;
    }

    public void setMsQPoint(double[] msQPoint) {
        this.msQPoint = msQPoint;
    }

    public double getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(double heartRate) {
        this.heartRate = heartRate;
    }

    public EcgsLeadData[] getSamples2400() {
        return samples2400;
    }

    public void setSamples2400(EcgsLeadData[] samples2400) {
        this.samples2400 = samples2400;
    }
}
