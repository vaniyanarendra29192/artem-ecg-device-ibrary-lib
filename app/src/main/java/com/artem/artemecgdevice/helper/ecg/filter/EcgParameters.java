package com.artem.artemecgdevice.helper.ecg.filter;

public class EcgParameters {

    protected int sampleRate;
    protected double sampleIntervalMs;
    protected int lowPassWindow;
    protected int highPassWindow;

    protected int movingAverageWindow;
    protected final int movingAverageWindowFinal;
    protected int refractoryPeriodWindow;

    protected int lowPassFilterWindow;
    protected int highPassFilterWindow;
    protected final int highPassFilterWindowFinal;

    public EcgParameters(int sampleRate) {
        this.sampleRate = sampleRate;
        this.sampleIntervalMs = (1000.0D / this.sampleRate);
        this.lowPassWindow = ((int) (10.0D / this.sampleIntervalMs + 0.5D));
        this.highPassWindow = ((int) (80.0D / this.sampleIntervalMs + 0.5D));
        this.movingAverageWindow = ((int) (600.0D / this.sampleIntervalMs + 0.5D));

        this.refractoryPeriodWindow = this.lowPassWindow;
        this.lowPassFilterWindow = (2 * this.lowPassWindow);
        this.highPassFilterWindow = this.movingAverageWindow;
        this.highPassFilterWindowFinal = this.highPassWindow;
        this.movingAverageWindowFinal = this.movingAverageWindow;
    }
}
