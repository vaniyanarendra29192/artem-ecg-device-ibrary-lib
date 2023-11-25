package com.artem.artemecgdevice.helper.ecg.filter;


import com.artem.artemecgdevice.helper.ecg.samplemodels.Sample;

public class FilterHelper {

    Ecg_Filters filterL1;
    Ecg_Filters filterL2;
    Ecg_Filters filterL3;
    Ecg_Filters filterLAvr;
    Ecg_Filters filterLAvl;
    Ecg_Filters filterLAvf;
    Ecg_Filters filterLV1;
    Ecg_Filters filterLV2;
    Ecg_Filters filterLV3;
    Ecg_Filters filterLV4;
    Ecg_Filters filterLV5;
    Ecg_Filters filterLV6;
    private int divideParam, minusParam, addParam;

    public FilterHelper() {
        EcgParameters ecgp = new EcgParameters(800);
        filterL1 = new Ecg_Filters(ecgp);
        filterL2 = new Ecg_Filters(ecgp);
        filterL3 = new Ecg_Filters(ecgp);
        filterLAvr = new Ecg_Filters(ecgp);
        filterLAvl = new Ecg_Filters(ecgp);
        filterLAvf = new Ecg_Filters(ecgp);
        filterLV1 = new Ecg_Filters(ecgp);
        filterLV2 = new Ecg_Filters(ecgp);
        filterLV3 = new Ecg_Filters(ecgp);
        filterLV4 = new Ecg_Filters(ecgp);
        filterLV5 = new Ecg_Filters(ecgp);
        filterLV6 = new Ecg_Filters(ecgp);
        divideParam = 300;
        minusParam = 120;
        addParam = 50;
    }

    public double[] getEcgFilteredSamples(Sample sampleData, boolean withScale) {
        if (withScale) {
            return new double[]{
                    scale(filterL1.hpfilt(filterL1.lpfilt(sampleData.getL1())))
                    , scale(filterL2.hpfilt(filterL2.lpfilt(sampleData.getL2())))
                    , scale(filterL3.hpfilt(filterL3.lpfilt(sampleData.getL3())))
                    , scale(filterLAvr.hpfilt(filterLAvr.lpfilt(sampleData.getLAvr())))
                    , scale(filterLAvl.hpfilt(filterLAvl.lpfilt(sampleData.getLAvl())))
                    , scale(filterLAvf.hpfilt(filterLAvf.lpfilt(sampleData.getLAvf())))
                    , scale(filterLV1.hpfilt(filterLV1.lpfilt(sampleData.getLV1())))
                    , scale(filterLV2.hpfilt(filterLV2.lpfilt(sampleData.getLV2())))
                    , scale(filterLV3.hpfilt(filterLV3.lpfilt(sampleData.getLV3())))
                    , scale(filterLV4.hpfilt(filterLV4.lpfilt(sampleData.getLV4())))
                    , scale(filterLV5.hpfilt(filterLV5.lpfilt(sampleData.getLV5())))
                    , scale(filterLV6.hpfilt(filterLV6.lpfilt(sampleData.getLV6())))
            };
        } else {
            return new double[]{
                    filterL1.hpfilt(filterL1.lpfilt(sampleData.getL1()))
                    , filterL2.hpfilt(filterL2.lpfilt(sampleData.getL2()))
                    , filterL3.hpfilt(filterL3.lpfilt(sampleData.getL3()))
                    , filterLAvr.hpfilt(filterLAvr.lpfilt(sampleData.getLAvr()))
                    , filterLAvl.hpfilt(filterLAvl.lpfilt(sampleData.getLAvl()))
                    , filterLAvf.hpfilt(filterLAvf.lpfilt(sampleData.getLAvf()))
                    , filterLV1.hpfilt(filterLV1.lpfilt(sampleData.getLV1()))
                    , filterLV2.hpfilt(filterLV2.lpfilt(sampleData.getLV2()))
                    , filterLV3.hpfilt(filterLV3.lpfilt(sampleData.getLV3()))
                    , filterLV4.hpfilt(filterLV4.lpfilt(sampleData.getLV4()))
                    , filterLV5.hpfilt(filterLV5.lpfilt(sampleData.getLV5()))
                    , filterLV6.hpfilt(filterLV6.lpfilt(sampleData.getLV6()))
            };
        }
    }

    public double scale(double val) {
        return (minusParam - val) / divideParam + addParam;
    }

}
