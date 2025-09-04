package com.artem.artemecgdevice.helper.interpretation_unoptimized;

import java.util.ArrayList;

/*
 char pts[TRACEWID];
 int qrsok, pok, tok, ttype, ptype;
 float papos, paneg, tapos, taneg; /// p wave's positive amp.of//
 int spt, len;    ///stp = starting point ///
 int hrat;
 float rr, qrs, st, stslop;
 float  pd, pr;
 float  qt, qtc;
 float qa, qd, ra, sa, sd, vat;
 */
public class Tana {
	//private char[] pts;
	private ArrayList<Integer> pts;
	private boolean qrsok;
	private boolean pok;
	private boolean tok;
	private int ttype;
	private int ptype;
	private double papos;
	private double paneg;
	private double tapos;
	private double taneg;
	private int spt;
	private int len;
	private double hrat;
	private double rr;
	private double qrs;
	private float st;
	private float stslop;
	private float pd;
	private float pr;
	private double qt;
	private double qtc;
	private double qa;
	private double qd;
	private double ra;
	private double sa;
	private double sd;
	private double vat;

	public Tana(ArrayList<Integer> pts2, boolean i, boolean Pok, boolean Tok, int Ttype, int Ptype,
			double Papos, double Paneg, double Tapos, double Taneg, int Spt, int Len,
			double Hrat, double Rr, double Qrs, float St, float Stslop, float Pd,
			float Pr, double Qt, double Qtc, double Qa, double Qd, double Ra, double Sa,
			double Sd, double Vat) {
		pts = pts2;
		qrsok = i;
		pok = Pok;
		tok = Tok;
		ttype = Ttype;
		ptype = Ptype;
		papos = Papos;
		paneg = Paneg;
		tapos = Tapos;
		taneg = Taneg;
		spt = Spt;
		len = Len;
		hrat = Hrat;
		rr = Ra;
		qrs = Qrs;
		st = St;
		stslop = Stslop;
		pd = Pd;
		pr = Pr;
		qt = Qt;
		qtc = Qtc;
		qa = Qa;
		qd = Qd;
		ra = Ra;
		sa = Sa;
		sd = Sd;
		vat = Vat;
	}
	public ArrayList<Integer> getPts() {
		return pts;
	}

	public void setPts(ArrayList<Integer> pts) {
		this.pts = pts;
	}

	public boolean getQrsok() {
		return qrsok;
	}

	public void setQrsok(boolean b) {
		this.qrsok = b;
	}

	public boolean getPok() {
		return pok;
	}

	public void setPok(boolean b) {
		this.pok = b;
	}

	public boolean getTok() {
		return tok;
	}

	public void setTok(boolean b) {
		this.tok = b;
	}

	public int getTtype() {
		return ttype;
	}

	public void setTtype(int ttype) {
		this.ttype = ttype;
	}

	public int getPtype() {
		return ptype;
	}

	public void setPtype(int ptype) {
		this.ptype = ptype;
	}

	public double getPapos() {
		return papos;
	}

	public void setPapos(double pval) {
		this.papos = pval;
	}

	public double getPaneg() {
		return paneg;
	}

	public void setPaneg(double pval) {
		this.paneg = pval;
	}

	public double getTapos() {
		return tapos;
	}

	public void setTapos(double tval) {
		this.tapos = tval;
	}

	public double getTaneg() {
		return taneg;
	}

	public void setTaneg(double d) {
		this.taneg = d;
	}

	public int getSpt() {
		return spt;
	}

	public void setSpt(int spt) {
		this.spt = spt;
	}

	public int getLen() {
		return len;
	}

	public void setLen(int len) {
		this.len = len;
	}

	public double getHrat() {
		return hrat;
	}

	public void setHrat(double d) {
		this.hrat = d;
	}

	public double getRr() {
		return rr;
	}

	public void setRr(double d) {
		this.rr = d;
	}

	public double getQrs() {
		return qrs;
	}

	public void setQrs(double d) {
		this.qrs = d;
	}

	public float getSt() {
		return st;
	}

	public void setSt(float st) {
		this.st = st;
	}

	public float getStslop() {
		return stslop;
	}

	public void setStslop(float stslop) {
		this.stslop = stslop;
	}

	public float getPd() {
		return pd;
	}

	public void setPd(float pd) {
		this.pd = pd;
	}

	public float getPr() {
		return pr;
	}

	public void setPr(float pr) {
		this.pr = pr;
	}

	public double getQt() {
		return qt;
	}

	public void setQt(double d) {
		this.qt = d;
	}

	public double getQtc() {
		return qtc;
	}

	public void setQtc(double d) {
		this.qtc = d;
	}

	public double getQa() {
		return qa;
	}

	public void setQa(double d) {
		this.qa = d;
	}

	public double getQd() {
		return qd;
	}

	public void setQd(double d) {
		this.qd = d;
	}

	public double getRa() {
		return ra;
	}

	public void setRa(double d) {
		this.ra = d;
	}

	public double getSa() {
		return sa;
	}

	public void setSa(double d) {
		this.sa = d;
	}

	public double getSd() {
		return sd;
	}

	public void setSd(double d) {
		this.sd = d;
	}

	public double getVat() {
		return vat;
	}

	public void setVat(double d) {
		this.vat = d;
	}

}
