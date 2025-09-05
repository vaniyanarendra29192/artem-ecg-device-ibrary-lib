package filter;


import utils.Sample;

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
        setDivideParam(300);
        minusParam = 120;
        addParam = 50;
    }

    /**
     * This Function set deviceParam Value
     * value = 300 for ECG Graph
     * value = 140 for ECG Strip
     */
    public void setDivideParam(int deviceParam) {
        this.divideParam = deviceParam;
    }

    public double[] getEcgFilteredSamples(Sample sampleData, boolean withScale) {
        if (withScale) {
            return new double[] { scale(filterL1.highPassFilter(filterL1.lowPassFilter(sampleData.getL1()))),
                    scale(filterL2.highPassFilter(filterL2.lowPassFilter(sampleData.getL2()))),
                    scale(filterL3.highPassFilter(filterL3.lowPassFilter(sampleData.getL3()))),
                    scale(filterLAvr.highPassFilter(filterLAvr.lowPassFilter(sampleData.getLAvr()))),
                    scale(filterLAvl.highPassFilter(filterLAvl.lowPassFilter(sampleData.getLAvl()))),
                    scale(filterLAvf.highPassFilter(filterLAvf.lowPassFilter(sampleData.getLAvf()))),
                    scale(filterLV1.highPassFilter(filterLV1.lowPassFilter(sampleData.getLV1()))),
                    scale(filterLV2.highPassFilter(filterLV2.lowPassFilter(sampleData.getLV2()))),
                    scale(filterLV3.highPassFilter(filterLV3.lowPassFilter(sampleData.getLV3()))),
                    scale(filterLV4.highPassFilter(filterLV4.lowPassFilter(sampleData.getLV4()))),
                    scale(filterLV5.highPassFilter(filterLV5.lowPassFilter(sampleData.getLV5()))),
                    scale(filterLV6.highPassFilter(filterLV6.lowPassFilter(sampleData.getLV6()))) };
        } else {
            return new double[] { filterL1.highPassFilter(filterL1.lowPassFilter(sampleData.getL1())),
                    filterL2.highPassFilter(filterL2.lowPassFilter(sampleData.getL2())),
                    filterL3.highPassFilter(filterL3.lowPassFilter(sampleData.getL3())),
                    filterLAvr.highPassFilter(filterLAvr.lowPassFilter(sampleData.getLAvr())),
                    filterLAvl.highPassFilter(filterLAvl.lowPassFilter(sampleData.getLAvl())),
                    filterLAvf.highPassFilter(filterLAvf.lowPassFilter(sampleData.getLAvf())),
                    filterLV1.highPassFilter(filterLV1.lowPassFilter(sampleData.getLV1())),
                    filterLV2.highPassFilter(filterLV2.lowPassFilter(sampleData.getLV2())),
                    filterLV3.highPassFilter(filterLV3.lowPassFilter(sampleData.getLV3())),
                    filterLV4.highPassFilter(filterLV4.lowPassFilter(sampleData.getLV4())),
                    filterLV5.highPassFilter(filterLV5.lowPassFilter(sampleData.getLV5())),
                    filterLV6.highPassFilter(filterLV6.lowPassFilter(sampleData.getLV6())) };
        }
    }

    public double scale(double val) {
        return (minusParam - val) / divideParam + addParam;
    }

}
