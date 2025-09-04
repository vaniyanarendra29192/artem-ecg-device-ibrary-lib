package com.artem.artemecgdevice.helper.interpretation_unoptimized;

import java.util.ArrayList;

public class Trace {
	private String name;
	private int st;
	private int beg;
	private int end;
	private int y;
	private ArrayList<Integer> arr;
	private int filled;
	private int gain;
	private int age;

	public Trace(String Name, int St, int Beg, int End, int Y,ArrayList<Integer> poGlobDurations,
			int Filled, int Gain, int Age) {
		name = Name;
		st = St;
		beg = Beg;
		end = End;
		y = Y;
		arr = poGlobDurations;
		filled = Filled;
		gain = Gain;
		age = Age;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public int getSt() {
		return st;
	}

	public void setSt(int st) {
		this.st = st;
	}

	public int getBeg() {
		return beg;
	}

	public void setBeg(int beg) {
		this.beg = beg;
	}

	public int getEnd() {
		return end;
	}

	public void setEnd(int end) {
		this.end = end;
	}

	public int getY() {
		return y;
	}

	public void setY(int y) {
		this.y = y;
	}

	public ArrayList<Integer> getArr() {
		return arr;
	}

	public void setArr(ArrayList<Integer> arr) {
		this.arr = arr;
	}

	public int getFilled() {
		return filled;
	}

	public void setFilled(int filled) {
		this.filled = filled;
	}

	public int getGain() {
		return gain;
	}

	public void setGain(int gain) {
		this.gain = gain;
	}

	public int getAge() {
		return age;
	}

	public void setAge(int age) {
		this.age = age;
	}
}
