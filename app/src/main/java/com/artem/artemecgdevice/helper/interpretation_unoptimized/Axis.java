package com.artem.artemecgdevice.helper.interpretation_unoptimized;

public class Axis {
	private int msTAxis;
	private int msPAxis;
	private int msQAxis;
	public Axis(int msTAxis, int msPAxis, int msQAxis) {
		this.msTAxis = msTAxis;
		this.msPAxis = msPAxis;
		this.msQAxis = msQAxis;
	}
	public int getMsTAxis() {
		return msTAxis;
	}
	public void setMsTAxis(int sTaxis) {
		msTAxis = sTaxis;
	}
	public int getMsPAxis() {
		return msPAxis;
	}
	public void setMsPAxis(int sPaxis) {
		msPAxis = sPaxis;
	}
	public int getMsQAxis() {
		return msQAxis;
	}
	public void setMsQAxis(int sQaxis) {
		msQAxis = sQaxis;
	}	
	public void Reinitialize(){
		msTAxis=0;
		msPAxis=0;
		msQAxis=0;
	}
	
}
