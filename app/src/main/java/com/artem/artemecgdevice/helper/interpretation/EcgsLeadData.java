package com.artem.artemecgdevice.helper.interpretation;

public class EcgsLeadData {
    private int lead1;
    private int lead2;
    private int lead3;
    private int lead4;
    private int lead5;
    private int lead6;
    private int lead7;
    private int lead8;
    private int lead9;
    private int lead10;
    private int lead11;
    private int lead12;

    public EcgsLeadData(int[] leadData) {
        lead1 = leadData[0];
        lead2 = leadData[1];
        lead3 = leadData[2];
        lead4 = leadData[3];
        lead5 = leadData[4];
        lead6 = leadData[5];
        lead7 = leadData[6];
        lead8 = leadData[7];
        lead9 = leadData[8];
        lead10 = leadData[9];
        lead11 = leadData[10];
        lead12 = leadData[11];
    }

    public EcgsLeadData(int lead1, int lead2, int lead3, int lead4, int lead5, int lead6, int lead7,
                        int lead8, int lead9, int lead10, int lead11, int lead12) {
        this.lead1 = lead1;
        this.lead2 = lead2;
        this.lead3 = lead3;
        this.lead4 = lead4;
        this.lead5 = lead5;
        this.lead6 = lead6;
        this.lead7 = lead7;
        this.lead8 = lead8;
        this.lead9 = lead9;
        this.lead10 = lead10;
        this.lead11 = lead11;
        this.lead12 = lead12;
    }

    public int getLead1() {
        return lead1;
    }

    public void setLead1(int lead1) {
        this.lead1 = lead1;
    }

    public int getLead2() {
        return lead2;
    }

    public void setLead2(int lead2) {
        this.lead2 = lead2;
    }

    public int getLead3() {
        return lead3;
    }

    public void setLead3(int lead3) {
        this.lead3 = lead3;
    }

    public int getLead4() {
        return lead4;
    }

    public void setLead4(int lead4) {
        this.lead4 = lead4;
    }

    public int getLead5() {
        return lead5;
    }

    public void setLead5(int lead5) {
        this.lead5 = lead5;
    }

    public int getLead6() {
        return lead6;
    }

    public void setLead6(int lead6) {
        this.lead6 = lead6;
    }

    public int getLead7() {
        return lead7;
    }

    public void setLead7(int lead7) {
        this.lead7 = lead7;
    }

    public int getLead8() {
        return lead8;
    }

    public void setLead8(int lead8) {
        this.lead8 = lead8;
    }

    public int getLead9() {
        return lead9;
    }

    public void setLead9(int lead9) {
        this.lead9 = lead9;
    }

    public int getLead10() {
        return lead10;
    }

    public void setLead10(int lead10) {
        this.lead10 = lead10;
    }

    public int getLead11() {
        return lead11;
    }

    public void setLead11(int lead11) {
        this.lead11 = lead11;
    }

    public int getLead12() {
        return lead12;
    }

    public void setLead12(int lead12) {
        this.lead12 = lead12;
    }

    public int getValueByLeadName(int lead) {
        switch (lead) {
            case 1:
                return getLead1();
            case 2:
                return getLead2();
            case 3:
                return getLead3();
            case 4:
                return getLead4();
            case 5:
                return getLead5();
            case 6:
                return getLead6();
            case 7:
                return getLead7();
            case 8:
                return getLead8();
            case 9:
                return getLead9();
            case 10:
                return getLead10();
            case 11:
                return getLead11();
            case 12:
                return getLead12();
            default:
                return 0;
        }
    }
}
