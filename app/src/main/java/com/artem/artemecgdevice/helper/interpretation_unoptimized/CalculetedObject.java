package com.artem.artemecgdevice.helper.interpretation_unoptimized;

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
	public CalculetedObject(double Imax, double Ptqon, double Ptj, double Ptst,
			double Pttend, double Valmin, double Valmax, double Valt,
			double Valqrs) {
		imax=Imax;
		ptqon=Ptqon;
		ptj=Ptj;
		ptst=Ptst;
		pttend=Pttend;
		valmin=Valmin;
		valmax=Valmax;
		valt=Valt;
		valqrs=Valqrs;
	}

	public double getImax() {
		return imax;
	}

	public void setImax(double imax) {
		this.imax = imax;
	}

	public double getPtqon() {
		return ptqon;
	}

	public void setPtqon(double ptqon) {
		this.ptqon = ptqon;
	}

	public double getPtj() {
		return ptj;
	}

	public void setPtj(double ptj) {
		this.ptj = ptj;
	}

	public double getPtst() {
		return ptst;
	}

	public void setPtst(double ptst) {
		this.ptst = ptst;
	}

	public double getPttend() {
		return pttend;
	}

	public void setPttend(double pttend) {
		this.pttend = pttend;
	}

	public double getValmin() {
		return valmin;
	}

	public void setValmin(double valmin) {
		this.valmin = valmin;
	}

	public double getValmax() {
		return valmax;
	}

	public void setValmax(double valmax) {
		this.valmax = valmax;
	}

	public double getValt() {
		return valt;
	}

	public void setValt(double valt) {
		this.valt = valt;
	}

	public double getValqrs() {
		return valqrs;
	}

	public void setValqrs(double valqrs) {
		this.valqrs = valqrs;
	}
	
}
