package com.artem.artemecgdevice.helper.ecg.samplemodels;

public class ArtemEcgFileSample extends Sample {
    int[] rawSample;

    public ArtemEcgFileSample(int[] sample) {
        rawSample = sample;
    }

    public ArtemEcgFileSample() {
        rawSample = new int[]{0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
    }

    public double[] getDoubleArray() {
        return new double[]{getL1(), getL2(), getL3(), getLAvr(), getLAvl(), getLAvf(), getLV1(), getLV2(), getLV3(), getLV4(), getLV5(), getLV6()};
    }

    public int getL1() {
        return rawSample[0];
    }

    public int getL2() {
        return rawSample[1];
    }

    public int getL3() {
        return rawSample[2];
    }

    public int getLAvr() {
        return rawSample[3];
    }

    public int getLAvl() {
        return rawSample[4];
    }

    public int getLAvf() {
        return rawSample[5];

    }

    public int getLV1() {
        return rawSample[6];
    }

    public int getLV2() {
        return rawSample[7];
    }

    public int getLV3() {
        return rawSample[8];
    }

    public int getLV4() {
        return rawSample[9];
    }

    public int getLV5() {
        return rawSample[10];
    }

    public int getLV6() {
        return rawSample[11];
    }


}
