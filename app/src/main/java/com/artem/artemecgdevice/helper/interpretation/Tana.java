package com.artem.artemecgdevice.helper.interpretation;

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
	private boolean qrsOk;
	private boolean pOk;
	private boolean tOk;
	private int tType;
	private int pType;
	private double paPos;
	private double paNeg;
	private double taPos;
	private double taNeg;
	private int sPt;
	private int len;
	private double hRat;
	private double rR;
	private double qRs;
	private float sT;
	private float stSlop;
	private float pD;
	private float pR;
	private double qT;
	private double qtC;
	private double qA;
	private double qD;
	private double rA;
	private double sA;
	private double sD;
	private double vAt;

	public Tana(ArrayList<Integer> pts, boolean qrsOk, boolean pOk, boolean tOk, int tType, int pType,
			double paPos, double paNeg, double taPos, double taNeg, int sPt, int len,
			double hRat, double rR, double qRs, float sT, float stSlop, float pD,
			float pR, double qT, double qtC, double qA, double qD, double rA, double sA,
			double sD, double vAt) {
		this.pts = pts;
		this.qrsOk = qrsOk;
		this.pOk = pOk;
		this.tOk = tOk;
		this.tType = tType;
		this.pType = pType;
		this.paPos = paPos;
		this.paNeg = paNeg;
		this.taPos = taPos;
		this.taNeg = taNeg;
		this.sPt = sPt;
		this.len = len;
		this.hRat = hRat;
		this.rR = rR;
		this.qRs = qRs;
		this.sT = sT;
		this.stSlop = stSlop;
		this.pD = pD;
		this.pR = pR;
		this.qT = qT;
		this.qtC = qtC;
		this.qA = qA;
		this.qD = qD;
		this.rA = rA;
		this.sA = sA;
		this.sD = sD;
		this.vAt = vAt;
	}
	public ArrayList<Integer> getPts() {
		return pts;
	}

	public void setPts(ArrayList<Integer> pts) {
		this.pts = pts;
	}

	public boolean isQrsOk() {
		return qrsOk;
	}

	public void setQrsOk(boolean qrsOk) {
		this.qrsOk = qrsOk;
	}

	public boolean isPOk() {
		return pOk;
	}

	public void setPOk(boolean pOk) {
		this.pOk = pOk;
	}

	public boolean isTOk() {
		return tOk;
	}

	public void setTOk(boolean tOk) {
		this.tOk = tOk;
	}

	public int getTType() {
		return tType;
	}

	public void setTType(int tType) {
		this.tType = tType;
	}

	public int getPType() {
		return pType;
	}

	public void setPType(int pType) {
		this.pType = pType;
	}

	public double getPaPos() {
		return paPos;
	}

	public void setPaPos(double paPos) {
		this.paPos = paPos;
	}

	public double getPaNeg() {
		return paNeg;
	}

	public void setPaNeg(double paNeg) {
		this.paNeg = paNeg;
	}

	public double getTaPos() {
		return taPos;
	}

	public void setTaPos(double taPos) {
		this.taPos = taPos;
	}

	public double getTaNeg() {
		return taNeg;
	}

	public void setTaNeg(double taNeg) {
		this.taNeg = taNeg;
	}

	public int getSPt() {
		return sPt;
	}

	public void setSPt(int sPt) {
		this.sPt = sPt;
	}

	public int getLen() {
		return len;
	}

	public void setLen(int len) {
		this.len = len;
	}

	public double getHeartRate() {
		return hRat;
	}

	public void setHeartRate(double hRat) {
		this.hRat = hRat;
	}

	public double getRR() {
		return rR;
	}

	public void setRR(double rR) {
		this.rR = rR;
	}

	public double getQRs() {
		return qRs;
	}

	public void setQRs(double qRs) {
		this.qRs = qRs;
	}

	public float getST() {
		return sT;
	}

	public void setST(float sT) {
		this.sT = sT;
	}

	public float getStSlop() {
		return stSlop;
	}

	public void setStSlop(float stSlop) {
		this.stSlop = stSlop;
	}

	public float getPD() {
		return pD;
	}

	public void setPD(float pD) {
		this.pD = pD;
	}

	public float getPR() {
		return pR;
	}

	public void setPR(float pR) {
		this.pR = pR;
	}

	public double getQT() {
		return qT;
	}

	public void setQT(double qT) {
		this.qT = qT;
	}

	public double getQTC() {
		return qtC;
	}

	public void setQtC(double qtC) {
		this.qtC = qtC;
	}

	public double getQA() {
		return qA;
	}

	public void setQA(double qA) {
		this.qA = qA;
	}

	public double getQD() {
		return qD;
	}

	public void setQD(double qD) {
		this.qD = qD;
	}

	public double getRA() {
		return rA;
	}

	public void setRA(double rA) {
		this.rA = rA;
	}

	public double getSA() {
		return sA;
	}

	public void setSA(double sA) {
		this.sA = sA;
	}

	public double getSD() {
		return sD;
	}

	public void setSD(double sD) {
		this.sD = sD;
	}

	public double getVAt() {
		return vAt;
	}

	public void setVAt(double vAt) {
		this.vAt = vAt;
	}

}
