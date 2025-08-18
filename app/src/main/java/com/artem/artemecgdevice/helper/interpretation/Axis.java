package com.artem.artemecgdevice.helper.interpretation;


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
		return this.msTAxis;
	}

	public void setMsTAxis(int sTaxis) {
		this.msTAxis = sTaxis;
	}

	public int getMsPAxis() {
		return this.msPAxis;
	}

	public void setMsPAxis(int sPaxis) {
		this.msPAxis = sPaxis;
	}

	public int getMsQAxis() {
		return this.msQAxis;
	}

	public void setMsQAxis(int sQaxis) {
		this.msQAxis = sQaxis;
	}

	public void Reinitialize() {
		this.msTAxis = 0;
		this.msPAxis = 0;
		this.msQAxis = 0;
	}
}
