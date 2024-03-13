package com.artem.artemecgdevice.helper.ecg.samplemodels;

import androidx.annotation.NonNull;

import java.util.Arrays;

public class ArtemEcgDeviceSample extends Sample {
    int[] rawSample;

    public ArtemEcgDeviceSample(int[] sample) {
        rawSample = sample;
    }

    public ArtemEcgDeviceSample() {
        rawSample = new int[]{0, 0, 0, 0, 0, 0, 0, 0,};
    }

    public int getL1() {
        return rawSample[0];
    }

    public int getL2() {
        return rawSample[1];
    }

    public int getL3() {
        return getLead3(rawSample[0], rawSample[1]);
    }

    public int getLAvr() {
        return getAvrLead(rawSample[0], rawSample[1]);
    }

    public int getLAvl() {
        return getAvlLead(rawSample[0], rawSample[1]);
    }

    public int getLAvf() {
        return getAvfLead(rawSample[0], rawSample[1]);
    }

    public int getLV1() {
        return rawSample[2];
    }

    public int getLV2() {
        return rawSample[3];
    }

    public int getLV3() {
        return rawSample[4];
    }

    public int getLV4() {
        return rawSample[5];
    }

    public int getLV5() {
        return rawSample[6];
    }

    public int getLV6() {
        return rawSample[7];
    }


    private int getLead3(int sampleFirst, int sampleSecond) {
        return (sampleSecond - sampleFirst) + 8388608;
    }

    private int getAvrLead(int sampleFirst, int sampleSecond) {
        return -(sampleFirst + sampleSecond) / 2;
    }

    private int getAvlLead(int sampleFirst, int sampleSecond) {
        return (sampleFirst - (sampleSecond / 2));
    }

    private int getAvfLead(int sampleFirst, int sampleSecond) {
        return (sampleSecond - (sampleFirst / 2));
    }

    @NonNull
    public String toString() {
        return Arrays.toString(rawSample);
    }
}
