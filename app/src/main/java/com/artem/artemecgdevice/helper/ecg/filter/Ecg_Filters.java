package com.artem.artemecgdevice.helper.ecg.filter;

public class Ecg_Filters {

    private EcgParameters ecgParameters;
    private long previousLpfiltValue = 0L;
    private long previousPreviousLpfiltValue = 0L;
    private int[] lpfiltBuffer;
    private int lpfiltIndex = 0;
    private long previousHpfiltValue = 0L;
    private int[] hpfiltBuffer;
    private int hpfiltIndex = 0;


    public Ecg_Filters(EcgParameters paramEcgParameters) {
        this.ecgParameters = paramEcgParameters;
        this.lpfiltBuffer = new int[paramEcgParameters.lowPassFilterWindow];
        this.hpfiltBuffer = new int[paramEcgParameters.highPassFilterWindow];

    }

    public double lowPassFilter(double paramInt) {
        int lpfiltHalfWindowIndex = this.lpfiltIndex - this.ecgParameters.lowPassFilterWindow / 2;
        if (lpfiltHalfWindowIndex < 0) {
            lpfiltHalfWindowIndex += this.ecgParameters.lowPassFilterWindow;
        }
        long lpfiltValue = (long) ((this.previousLpfiltValue << 1) - this.previousPreviousLpfiltValue + paramInt - ((long) this.lpfiltBuffer[lpfiltHalfWindowIndex] << 1) + this.lpfiltBuffer[this.lpfiltIndex]);
        this.previousPreviousLpfiltValue = this.previousLpfiltValue;
        this.previousLpfiltValue = lpfiltValue;
        int filteredValue = (int) (lpfiltValue / (this.ecgParameters.lowPassFilterWindow * this.ecgParameters.lowPassFilterWindow / 4));
        this.lpfiltBuffer[this.lpfiltIndex] = (int) paramInt;
        if (++this.lpfiltIndex == this.ecgParameters.lowPassFilterWindow) {
            this.lpfiltIndex = 0;
        }
        return filteredValue;

    }


    public double highPassFilter(double paramInt) {
        this.previousHpfiltValue += (long) (paramInt - this.hpfiltBuffer[this.hpfiltIndex]);

        int hpfiltHalfWindowIndex = this.hpfiltIndex - this.ecgParameters.highPassFilterWindow / 2;
        if (hpfiltHalfWindowIndex < 0) {
            hpfiltHalfWindowIndex += this.ecgParameters.highPassFilterWindow;
        }
        int filteredValue = (int) (this.hpfiltBuffer[hpfiltHalfWindowIndex] - (this.previousHpfiltValue / this.ecgParameters.highPassFilterWindow));
        this.hpfiltBuffer[this.hpfiltIndex] = (int) paramInt;
        if (++this.hpfiltIndex == this.ecgParameters.highPassFilterWindow) {
            this.hpfiltIndex = 0;
        }

        return filteredValue;
    }

}
