package com.artem.artemecgdevice.helper.interpretation_optimized;

public class EcgsLeadData {
    private int L1;
    private int L2;
    private int L3;
    private int L4;
    private int L5;
    private int L6;
    private int L7;
    private int L8;
    private int L9;
    private int L10;
    private int L11;
    private int L12;

    public EcgsLeadData(int[] leadData) {
        L1 = leadData[0];
        L2 = leadData[1];
        L3 = leadData[2];
        L4 = leadData[3];
        L5 = leadData[4];
        L6 = leadData[5];
        L7 = leadData[6];
        L8 = leadData[7];
        L9 = leadData[8];
        L10 = leadData[9];
        L11 = leadData[10];
        L12 = leadData[11];
    }

    public EcgsLeadData(int l1, int l2, int l3, int l4, int l5, int l6, int l7,
                        int l8, int l9, int l10, int l11, int l12) {
        L1 = l1;
        L2 = l2;
        L3 = l3;
        L4 = l4;
        L5 = l5;
        L6 = l6;
        L7 = l7;
        L8 = l8;
        L9 = l9;
        L10 = l10;
        L11 = l11;
        L12 = l12;
    }

    public void setAllLeads(int leadData) {
        L1 = leadData;
        L2 = leadData;
        L3 = leadData;
        L4 = leadData;
        L5 = leadData;
        L6 = leadData;
        L7 = leadData;
        L8 = leadData;
        L9 = leadData;
        L10 = leadData;
        L11 = leadData;
        L12 = leadData;
    }
    public int getL1() {
        return L1;
    }

    public void setL1(int l1) {
        L1 = l1;
    }

    public int getL2() {
        return L2;
    }

    public void setL2(int l2) {
        L2 = l2;
    }

    public int getL3() {
        return L3;
    }

    public void setL3(int l3) {
        L3 = l3;
    }

    public int getL4() {
        return L4;
    }

    public void setL4(int l4) {
        L4 = l4;
    }

    public int getL5() {
        return L5;
    }

    public void setL5(int l5) {
        L5 = l5;
    }

    public int getL6() {
        return L6;
    }

    public void setL6(int l6) {
        L6 = l6;
    }

    public int getL7() {
        return L7;
    }

    public void setL7(int l7) {
        L7 = l7;
    }

    public int getL8() {
        return L8;
    }

    public void setL8(int l8) {
        L8 = l8;
    }

    public int getL9() {
        return L9;
    }

    public void setL9(int l9) {
        L9 = l9;
    }

    public int getL10() {
        return L10;
    }

    public void setL10(int l10) {
        L10 = l10;
    }

    public int getL11() {
        return L11;
    }

    public void setL11(int l11) {
        L11 = l11;
    }

    public int getL12() {
        return L12;
    }

    public void setL12(int l12) {
        L12 = l12;
    }

    public int getvalueByLeadname(int l) {
        switch (l) {
            case 1:
                return getL1();
            case 2:
                return getL2();
            case 3:
                return getL3();
            case 4:
                return getL4();
            case 5:
                return getL5();
            case 6:
                return getL6();
            case 7:
                return getL7();
            case 8:
                return getL8();
            case 9:
                return getL9();
            case 10:
                return getL10();
            case 11:
                return getL11();
            case 12:
                return getL12();
            default:
                return 0;
        }
    }
}
