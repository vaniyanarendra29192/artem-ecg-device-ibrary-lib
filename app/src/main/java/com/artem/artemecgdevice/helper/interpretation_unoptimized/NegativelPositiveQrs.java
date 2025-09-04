package com.artem.artemecgdevice.helper.interpretation_unoptimized;

public class NegativelPositiveQrs {
private float n;
private float p;
public NegativelPositiveQrs(float lNegativeQrs, float lPositiveQrs) {
	this.n = lNegativeQrs;
	this.p = lPositiveQrs;
}
public float getN() {
	return n;
}
public void setN(float n) {
	this.n = n;
}
public float getP() {
	return p;
}
public void setP(float p) {
	this.p = p;
}
}
