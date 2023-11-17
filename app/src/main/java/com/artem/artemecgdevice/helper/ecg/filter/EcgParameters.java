package com.artem.artemecgdevice.helper.ecg.filter;

public class EcgParameters {

    protected int a;
    protected double b;
    protected int c;
    protected int g;

    protected int v;
    protected final int w;
    protected int z;

    protected int A;
    protected int B;
    protected final int C;

    public EcgParameters(int paramInt) {
        this.a = paramInt;
        this.b = (1000.0D / this.a);
        this.c = ((int) (10.0D / this.b + 0.5D));
        this.g = ((int) (80.0D / this.b + 0.5D));
        this.v = ((int) (600.0D / this.b + 0.5D));

        this.z = this.c;
        this.A = (2 * this.c);
        this.B = this.v;
        this.C = this.g;
        this.w = this.v;
    }
}
