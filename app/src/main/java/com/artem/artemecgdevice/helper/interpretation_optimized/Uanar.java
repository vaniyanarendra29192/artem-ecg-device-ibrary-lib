package com.artem.artemecgdevice.helper.interpretation_optimized;

import java.util.ArrayList;

public class Uanar {
	private float age;
	private double paxis;
	private double qaxis;
	private double taxis;
	private double pd;
	private double qrs;
	private double qt;
	private double qtc;
	private double pr; // typeana
	private double rr;
	private double hr;
	private float rrave;
	private float rrmin;
	private float rrmax;
	private ArrayList<Float> res;

	public Uanar(float Age, int Paxis, int Qaxis, int Taxis, float Pd, float Qrs,
			double Qt, double Qtc, float Pr, float Rr, int Hr, float Rrave, float Rrmin,
			float Rrmax, ArrayList<Float> res2) {
		age=Age;
		paxis=Paxis;
		qaxis=Qaxis;
		taxis=Taxis;
		pd=Pd;
		qrs=Qrs;
		qt=Qt;
		qtc=Qtc;
		pr=Pr;
		rr=Rr;
		hr=Hr;
		rrave=Rrave;
		rrmin=Rrmin;
		rrmax=Rrmax;
		res=res2;

	}

	public float getAge() {
		return age;
	}

	public void setAge(float iAge) {
		this.age = iAge;
	}

	public double getPaxis() {
		return paxis;
	}

	public void setPaxis(double paxis) {
		this.paxis = paxis;
	}

	public double getQaxis() {
		return qaxis;
	}

	public void setQaxis(double qaxis) {
		this.qaxis = qaxis;
	}

	public double getTaxis() {
		return taxis;
	}

	public void setTaxis(double taxis) {
		this.taxis = taxis;
	}

	public double getPd() {
		return pd;
	}

	public void setPd(double pd) {
		this.pd = pd;
	}

	public double getQrs() {
		return qrs;
	}

	public void setQrs(double qrs) {
		this.qrs = qrs;
	}

	public Double getQt() {
		return qt;
	}

	public void setQt(double qt) {
		this.qt = qt;
	}

	public Double getQtc() {
		return qtc;
	}

	public void setQtc(double qtc) {
		this.qtc = qtc;
	}

	public double getPr() {
		return pr;
	}

	public void setPr(double pr) {
		this.pr = pr;
	}

	public double getRr() {
		return rr;
	}

	public void setRr(double rr) {
		this.rr = rr;
	}

	public double getHr() {
		return hr;
	}

	public void setHr(double hr) {
		this.hr = hr;
	}

	public float getRrave() {
		return rrave;
	}

	public void setRrave(float rrave) {
		this.rrave = rrave;
	}

	public float getRrmin() {
		return rrmin;
	}

	public void setRrmin(float rrmin) {
		this.rrmin = rrmin;
	}

	public float getRrmax() {
		return rrmax;
	}

	public void setRrmax(float rrmax) {
		this.rrmax = rrmax;
	}

	public ArrayList<Float> getRes() {
		return res;
	}

	public void setRes(ArrayList<Float> res) {
		this.res = res;
	}
}
