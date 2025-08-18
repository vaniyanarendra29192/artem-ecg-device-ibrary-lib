package com.artem.artemecgdevice.helper.interpretation;

public class CalculetedObject {
	private double imax;
	private double ptqon;
	private double ptj;
	private double ptst;
	private double pttend;
	private double valmin;
	private double valmax;
	private double valt;
	private double valqrs;

	public CalculetedObject(double Imax, double Ptqon, double Ptj, double Ptst, double Pttend, double Valmin, double Valmax, double Valt, double Valqrs) {
		this.imax = Imax;
		this.ptqon = Ptqon;
		this.ptj = Ptj;
		this.ptst = Ptst;
		this.pttend = Pttend;
		this.valmin = Valmin;
		this.valmax = Valmax;
		this.valt = Valt;
		this.valqrs = Valqrs;
	}

	public double getImax() {
		return this.imax;
	}

	public void setImax(double imax) {
		this.imax = imax;
	}

	public double getPtqon() {
		return this.ptqon;
	}

	public void setPtqon(double ptqon) {
		this.ptqon = ptqon;
	}

	public double getPtj() {
		return this.ptj;
	}

	public void setPtj(double ptj) {
		this.ptj = ptj;
	}

	public double getPtst() {
		return this.ptst;
	}

	public void setPtst(double ptst) {
		this.ptst = ptst;
	}

	public double getPttend() {
		return this.pttend;
	}

	public void setPttend(double pttend) {
		this.pttend = pttend;
	}

	public double getValmin() {
		return this.valmin;
	}

	public void setValmin(double valmin) {
		this.valmin = valmin;
	}

	public double getValmax() {
		return this.valmax;
	}

	public void setValmax(double valmax) {
		this.valmax = valmax;
	}

	public double getValt() {
		return this.valt;
	}

	public void setValt(double valt) {
		this.valt = valt;
	}

	public double getValqrs() {
		return this.valqrs;
	}

	public void setValqrs(double valqrs) {
		this.valqrs = valqrs;
	}
}
