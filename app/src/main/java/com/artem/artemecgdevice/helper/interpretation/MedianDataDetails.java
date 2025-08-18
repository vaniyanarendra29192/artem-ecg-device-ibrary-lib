package com.artem.artemecgdevice.helper.interpretation;

import java.util.ArrayList;

public class MedianDataDetails {
	public float msStAmplitude;
	public float msWidth;
	public float msMiddlePoint;
	public float msRRInterval;
	public float msStSlope;
	public boolean mbOk;
	public float msFault;
	public ArrayList<Float> mcPoints = new ArrayList();
	public ArrayList<Float> miMedData = new ArrayList();

	public MedianDataDetails(float msStAmplitude, float msWidth, float msMiddlePoint, float msRRInterval, float msStSlope, boolean mbOk, float msFault) {
		this.msStAmplitude = msStAmplitude;
		this.msWidth = msWidth;
		this.msMiddlePoint = msMiddlePoint;
		this.msRRInterval = msRRInterval;
		this.msStSlope = msStSlope;
		this.mbOk = mbOk;
		this.msFault = msFault;
	}

	public float getMsStAmplitude() {
		return this.msStAmplitude;
	}

	public void setMsStAmplitude(float msStAmplitude) {
		this.msStAmplitude = msStAmplitude;
	}

	public float getMsWidth() {
		return this.msWidth;
	}

	public void setMsWidth(float msWidth) {
		this.msWidth = msWidth;
	}

	public float getMsMiddlePoint() {
		return this.msMiddlePoint;
	}

	public void setMsMiddlePoint(float msMiddlePoint) {
		this.msMiddlePoint = msMiddlePoint;
	}

	public float getMsRRInterval() {
		return this.msRRInterval;
	}

	public void setMsRRInterval(float msRRInterval) {
		this.msRRInterval = msRRInterval;
	}

	public float getMsStSlope() {
		return this.msStSlope;
	}

	public void setMsStSlope(float msStSlope) {
		this.msStSlope = msStSlope;
	}

	public boolean isMbOk() {
		return this.mbOk;
	}

	public void setMbOk(boolean mbOk) {
		this.mbOk = mbOk;
	}

	public float getMsFault() {
		return this.msFault;
	}

	public void setMsFault(float msFault) {
		this.msFault = msFault;
	}

	public ArrayList<Float> GetMedianPoints() {
		return this.mcPoints;
	}

	public void SetMedianPoints(int iIndex, Float iMedPoint) {
		this.mcPoints.set(iIndex, iMedPoint);
	}

	public void addMedianPoints(Float iMedPoint) {
		this.mcPoints.add(iMedPoint);
	}

	public void SetMedianData(ArrayList<Float> iMedData) {
		for(int i = 0; i < 360; ++i) {
			this.miMedData.add((Float)iMedData.get(i));
		}

	}

	public ArrayList<Float> GetMedianData() {
		return this.miMedData;
	}
}
