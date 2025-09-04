package com.artem.artemecgdevice.helper.interpretation_unoptimized;

import java.util.ArrayList;

public class MedianDataDetails {
	public  float msStAmplitude;
	public float msWidth;
	public float msMiddlePoint;
	public float msRRInterval;
	public float msStSlope;
	public boolean mbOk;
	public float msFault;
	public ArrayList<Float> mcPoints=new ArrayList<Float>();
	public ArrayList<Double> miMedData=new ArrayList<Double>();
	public MedianDataDetails(float msStAmplitude, float msWidth, float msMiddlePoint,
			float msRRInterval, float msStSlope, boolean mbOk, float msFault) {
	
		this.msStAmplitude = msStAmplitude;
		this.msWidth = msWidth;
		this.msMiddlePoint = msMiddlePoint;
		this.msRRInterval = msRRInterval;
		this.msStSlope = msStSlope;
		this.mbOk = mbOk;
		this.msFault = msFault;
	}
	public float getMsStAmplitude() {
		return msStAmplitude;
	}
	public void setMsStAmplitude(float msStAmplitude) {
		this.msStAmplitude = msStAmplitude;
	}
	public float getMsWidth() {
		return msWidth;
	}
	public void setMsWidth(float msWidth) {
		this.msWidth = msWidth;
	}
	public float getMsMiddlePoint() {
		return msMiddlePoint;
	}
	public void setMsMiddlePoint(float msMiddlePoint) {
		this.msMiddlePoint = msMiddlePoint;
	}
	public float getMsRRInterval() {
		return msRRInterval;
	}
	public void setMsRRInterval(float msRRInterval) {
		this.msRRInterval = msRRInterval;
	}
	public float getMsStSlope() {
		return msStSlope;
	}
	public void setMsStSlope(float msStSlope) {
		this.msStSlope = msStSlope;
	}
	public boolean isMbOk() {
		return mbOk;
	}
	public void setMbOk(boolean mbOk) {
		this.mbOk = mbOk;
	}
	public float getMsFault() {
		return msFault;
	}
	public void setMsFault(float msFault) {
		this.msFault = msFault;
	}
	
	public ArrayList<Float> GetMedianPoints(){
		return mcPoints;
	}
	public void SetMedianPoints(int iIndex,Float iMedPoint){
		
		mcPoints.set(iIndex,iMedPoint);
	}
public void addMedianPoints(Float iMedPoint){
		
		mcPoints.add(iMedPoint);
	}
	public void SetMedianData(ArrayList<Double> iMedData){
		for(int i = 0; i< Constant.MAX_MED_WIDTH; i++){
			miMedData.add(iMedData.get(i));
		}
	}
	public ArrayList<Double> GetMedianData(){
		return miMedData;
	}
}
