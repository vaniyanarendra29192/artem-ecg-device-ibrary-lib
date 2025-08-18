package com.artem.artemecgdevice.helper.interpretation;

public class NegativelPositiveQrs {
    private float n;
    private float p;

    public NegativelPositiveQrs(float lNegativeQrs, float lPositiveQrs) {
        this.n = lNegativeQrs;
        this.p = lPositiveQrs;
    }

    public float getN() {
        return this.n;
    }

    public void setN(float n) {
        this.n = n;
    }

    public float getP() {
        return this.p;
    }

    public void setP(float p) {
        this.p = p;
    }
}
