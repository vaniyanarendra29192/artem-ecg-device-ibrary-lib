package com.artem.artemecgdevice.helper.ecg.samplemodels;

public class ArtemMultiParaDeviceSample {
    private ArtemEcgDeviceSample artemEcgDeviceSample;
    private int systolic,diastolic,mean,spo2,pulse;
    private String temperature;
    private String acknowledgement;

    public ArtemMultiParaDeviceSample(ArtemEcgDeviceSample artemEcgDeviceSample, int systolic, int diastolic, int mean, int spo2, int pulse, String temperature) {
        this.artemEcgDeviceSample = artemEcgDeviceSample;
        this.systolic = systolic;
        this.diastolic = diastolic;
        this.mean = mean;
        this.spo2 = spo2;
        this.pulse = pulse;
        this.temperature = temperature;
    }

    public ArtemMultiParaDeviceSample(String acknowledgement) {
        this.acknowledgement = acknowledgement;
    }

    public ArtemMultiParaDeviceSample() {

    }

    public ArtemEcgDeviceSample getArtemEcgDeviceSample() {
        return artemEcgDeviceSample;
    }

    public void setArtemEcgDeviceSample(ArtemEcgDeviceSample artemEcgDeviceSample) {
        this.artemEcgDeviceSample = artemEcgDeviceSample;
    }

    public int getSystolic() {
        return systolic;
    }

    public void setSystolic(int systolic) {
        this.systolic = systolic;
    }

    public int getDiastolic() {
        return diastolic;
    }

    public void setDiastolic(int diastolic) {
        this.diastolic = diastolic;
    }

    public int getMean() {
        return mean;
    }

    public void setMean(int mean) {
        this.mean = mean;
    }

    public int getSpo2() {
        return spo2;
    }

    public void setSpo2(int spo2) {
        this.spo2 = spo2;
    }

    public int getPulse() {
        return pulse;
    }

    public void setPulse(int pulse) {
        this.pulse = pulse;
    }

    public String getTemperature() {
        return temperature;
    }

    public void setTemperature(String temperature) {
        this.temperature = temperature;
    }

    public String getAcknowledgement() {
        return acknowledgement;
    }

    public void setAcknowledgement(String acknowledgement) {
        this.acknowledgement = acknowledgement;
    }
}
