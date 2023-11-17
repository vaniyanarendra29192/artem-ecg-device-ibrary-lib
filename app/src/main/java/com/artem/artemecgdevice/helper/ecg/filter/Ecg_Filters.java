package com.artem.artemecgdevice.helper.ecg.filter;

public class Ecg_Filters {

    private EcgParameters a;
    private long b = 0L;
    private long c = 0L;
    private int[] d;
    private int e = 0;
    private long f = 0L;
    private int[] g;
    private int h = 0;


    public Ecg_Filters(EcgParameters paramEcgParameters) {
        this.a = paramEcgParameters;
        this.d = new int[paramEcgParameters.A];
        this.g = new int[paramEcgParameters.B];

    }

    public double lpfilt(double paramInt) {
        int i2 = this.e - this.a.A / 2;
        if (i2 < 0) {
            i2 += this.a.A;
        }
        long l1 = (long) ((this.b << 1) - this.c + paramInt - (this.d[i2] << 1) + this.d[this.e]);
        this.c = this.b;
        this.b = l1;
        int i1 = (int) (l1 / (this.a.A * this.a.A / 4));
        this.d[this.e] = (int) paramInt;
        if (++this.e == this.a.A) {
            this.e = 0;
        }
        return i1;

    }


    public double hpfilt(double paramInt) {
        this.f += paramInt - this.g[this.h];

        int i2 = this.h - this.a.B / 2;
        if (i2 < 0) {
            i2 += this.a.B;
        }
        int i1 = (int) (this.g[i2] - (this.f / this.a.B));
        this.g[this.h] = (int) paramInt;
        if (++this.h == this.a.B) {
            this.h = 0;
        }

        return i1;
    }

}
