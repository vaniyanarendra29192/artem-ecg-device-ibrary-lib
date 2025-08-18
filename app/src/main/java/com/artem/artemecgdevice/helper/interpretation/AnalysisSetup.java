package com.artem.artemecgdevice.helper.interpretation;

public class AnalysisSetup {
    private int msPostJpoint;
    public AnalysisSetup(int sPostJpoint) {
        this.msPostJpoint = sPostJpoint;
    }
    public int getMsPostJpoint() {
        return this.msPostJpoint;
    }
    public void setMsPostJpoint(int sPostJpoint) {
        this.msPostJpoint = sPostJpoint;
    }
}
