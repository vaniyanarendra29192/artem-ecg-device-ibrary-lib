package com.artem.artemecgdevice.helper.interpretation;

public class Axis {
	private int tAxis;
	private int pAxis;
	private int qAxis;
	public Axis(int tAxis, int pAxis, int qAxis) {
		this.tAxis = tAxis;
		this.pAxis = pAxis;
		this.qAxis = qAxis;
	}
	public int getTAxis() {
		return tAxis;
	}
	public void setTAxis(int tAxis) {
		this.tAxis = tAxis;
	}
	public int getPAxis() {
		return pAxis;
	}
	public void setPAxis(int pAxis) {
		this.pAxis = pAxis;
	}
	public int getQAxis() {
		return qAxis;
	}
	public void setQAxis(int qAxis) {
		this.qAxis = qAxis;
	}
	public void reinitialize(){
		tAxis=0;
		pAxis=0;
		qAxis=0;
	}
	
}
