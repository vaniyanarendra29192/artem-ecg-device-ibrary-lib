package com.artem.artemecgdevice.helper.interpretation;

public class CalculetedObject {
	private double iMax;
	private double ptQOn;
	private double ptJ;
	private double ptSt;
	private double ptTEnd;
	private double valMin;
	private double valMax;
	private double valT;
	private double valQrs;
	public CalculetedObject(double iMax, double ptQOn, double ptJ, double ptSt,
			double ptTEnd, double valMin, double valMax, double valT,
			double valQrs) {
		this.iMax = iMax;
		this.ptQOn = ptQOn;
		this.ptJ = ptJ;
		this.ptSt = ptSt;
		this.ptTEnd = ptTEnd;
		this.valMin = valMin;
		this.valMax = valMax;
		this.valT = valT;
		this.valQrs = valQrs;
	}

	public double getImax() {
		return iMax;
	}

	public void setImax(double imax) {
		this.iMax = imax;
	}

	public double getPtqon() {
		return ptQOn;
	}

	public void setPtqon(double ptqon) {
		this.ptQOn = ptqon;
	}

	public double getPtj() {
		return ptJ;
	}

	public void setPtj(double ptj) {
		this.ptJ = ptj;
	}

	public double getPtst() {
		return ptSt;
	}

	public void setPtst(double ptst) {
		this.ptSt = ptst;
	}

	public double getPtTEnd() {
		return ptTEnd;
	}

	public void setPtTEnd(double ptTEnd) {
		this.ptTEnd = ptTEnd;
	}

	public double getValMin() {
		return valMin;
	}

	public void setValMin(double valMin) {
		this.valMin = valMin;
	}

	public double getValMax() {
		return valMax;
	}

	public void setValMax(double valMax) {
		this.valMax = valMax;
	}

	public double getValT() {
		return valT;
	}

	public void setValT(double valT) {
		this.valT = valT;
	}

	public double getValQrs() {
		return valQrs;
	}

	public void setValQrs(double valQrs) {
		this.valQrs = valQrs;
	}
	
}
