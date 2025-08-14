package com.artem.artemecgdevice.helper.interpretation;

public class NegativelPositiveQrs {
private float negativeQrs;
private float positiveQrs;
public NegativelPositiveQrs(float negativeQrs, float positiveQrs) {
	this.negativeQrs = negativeQrs;
	this.positiveQrs = positiveQrs;
}
public float getNegativeQrs() {
	return negativeQrs;
}
public void setNegativeQrs(float negativeQrs) {
	this.negativeQrs = negativeQrs;
}
public float getPositiveQrs() {
	return positiveQrs;
}
public void setPositiveQrs(float positiveQrs) {
	this.positiveQrs = positiveQrs;
}
}
