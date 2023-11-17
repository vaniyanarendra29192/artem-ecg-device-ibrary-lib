package com.artem.artemecgdevice.helper.ecg;


import com.artem.artemecgdevice.helper.ecg.filter.EcgParameters;
import com.artem.artemecgdevice.helper.ecg.filter.Ecg_Filters;
import com.artem.artemecgdevice.helper.ecg.samplemodels.Sample;

public class FilterHelper {

    private int divideParam, minusParam, addParam;
    Ecg_Filters EF1;
    Ecg_Filters EF2;
    Ecg_Filters EF3;
    Ecg_Filters EF4;
    Ecg_Filters EF5;
    Ecg_Filters EF6;
    Ecg_Filters EF7;
    Ecg_Filters EF8;
    Ecg_Filters EF9;
    Ecg_Filters EF10;
    Ecg_Filters EF11;
    Ecg_Filters EF12;

    public FilterHelper() {
        EcgParameters ecgp = new EcgParameters(800);
        EF1 = new Ecg_Filters(ecgp);
        EF2 = new Ecg_Filters(ecgp);
        EF3 = new Ecg_Filters(ecgp);
        EF4 = new Ecg_Filters(ecgp);
        EF5 = new Ecg_Filters(ecgp);
        EF6 = new Ecg_Filters(ecgp);
        EF7 = new Ecg_Filters(ecgp);
        EF8 = new Ecg_Filters(ecgp);
        EF9 = new Ecg_Filters(ecgp);
        EF10 = new Ecg_Filters(ecgp);
        EF11 = new Ecg_Filters(ecgp);
        EF12 = new Ecg_Filters(ecgp);
        divideParam = 300;
        minusParam = 120;
        addParam = 50;
    }

    public double[] getEcgFilteredSamples(Sample sampleData, boolean withScale) {
        if (withScale) {
            return new double[]{
                    scale(EF1.hpfilt(EF1.lpfilt(sampleData.getL1())))
                    , scale(EF2.hpfilt(EF2.lpfilt(sampleData.getL2())))
                    , scale(EF3.hpfilt(EF3.lpfilt(sampleData.getL3())))
                    , scale(EF4.hpfilt(EF4.lpfilt(sampleData.getLAvr())))
                    , scale(EF5.hpfilt(EF5.lpfilt(sampleData.getLAvl())))
                    , scale(EF6.hpfilt(EF6.lpfilt(sampleData.getLAvf())))
                    , scale(EF7.hpfilt(EF7.lpfilt(sampleData.getLV1())))
                    , scale(EF8.hpfilt(EF8.lpfilt(sampleData.getLV2())))
                    , scale(EF9.hpfilt(EF9.lpfilt(sampleData.getLV3())))
                    , scale(EF10.hpfilt(EF10.lpfilt(sampleData.getLV4())))
                    , scale(EF11.hpfilt(EF11.lpfilt(sampleData.getLV5())))
                    , scale(EF12.hpfilt(EF12.lpfilt(sampleData.getLV6())))
            };
        } else {
            return new double[]{
                    EF1.hpfilt(EF1.lpfilt(sampleData.getL1()))
                    , EF2.hpfilt(EF2.lpfilt(sampleData.getL2()))
                    , EF3.hpfilt(EF3.lpfilt(sampleData.getL3()))
                    , EF4.hpfilt(EF4.lpfilt(sampleData.getLAvr()))
                    , EF5.hpfilt(EF5.lpfilt(sampleData.getLAvl()))
                    , EF6.hpfilt(EF6.lpfilt(sampleData.getLAvf()))
                    , EF7.hpfilt(EF7.lpfilt(sampleData.getLV1()))
                    , EF8.hpfilt(EF8.lpfilt(sampleData.getLV2()))
                    , EF9.hpfilt(EF9.lpfilt(sampleData.getLV3()))
                    , EF10.hpfilt(EF10.lpfilt(sampleData.getLV4()))
                    , EF11.hpfilt(EF11.lpfilt(sampleData.getLV5()))
                    , EF12.hpfilt(EF12.lpfilt(sampleData.getLV6()))
            };
        }
    }

    public double scale(double val) {
        return (minusParam - val) / divideParam + addParam;
    }

}
