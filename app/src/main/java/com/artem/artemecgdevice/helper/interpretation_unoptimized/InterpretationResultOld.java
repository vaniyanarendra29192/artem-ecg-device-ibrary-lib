package com.artem.artemecgdevice.helper.interpretation_unoptimized;

import org.json.JSONObject;

public class InterpretationResultOld {
    public String hr, pr, st, rr, Qt, Qtc, Qrs, pxis, Qxis, Txis;

    public InterpretationResultOld(String hr, String pr, String st, String rr, String qt, String qtc, String qrs, String pxis, String qxis, String txis) {
        this.hr = hr;
        this.pr = pr;
        this.st = st;
        this.rr = rr;
        this.Qt = qt;
        this.Qtc = qtc;
        this.Qrs = qrs;
        this.pxis = pxis;
        this.Qxis = qxis;
        this.Txis = txis;
    }

    public String getHr() {
        return hr;
    }

    public void setHr(String hr) {
        this.hr = hr;
    }

    public String getPr() {
        return pr;
    }

    public void setPr(String pr) {
        this.pr = pr;
    }

    public String getSt() {
        return st;
    }

    public void setSt(String st) {
        this.st = st;
    }

    public String getRr() {
        return rr;
    }

    public void setRr(String rr) {
        this.rr = rr;
    }

    public String getQt() {
        return Qt;
    }

    public void setQt(String qt) {
        Qt = qt;
    }

    public String getQtc() {
        return Qtc;
    }

    public void setQtc(String qtc) {
        Qtc = qtc;
    }

    public String getQrs() {
        return Qrs;
    }

    public void setQrs(String qrs) {
        Qrs = qrs;
    }

    public String getPxis() {
        return pxis;
    }

    public void setPxis(String pxis) {
        this.pxis = pxis;
    }

    public String getQxis() {
        return Qxis;
    }

    public void setQxis(String qxis) {
        Qxis = qxis;
    }

    public String getTxis() {
        return Txis;
    }

    public void setTxis(String txis) {
        Txis = txis;
    }

    public String jsonString() {
        try {
            JSONObject item = new JSONObject();
            item.put("hr", this.hr);
            item.put("pr", this.pr);
            item.put("st", this.st);
            item.put("rr", this.rr);
            item.put("Qt", this.Qt);
            item.put("Qtc", this.Qtc);
            item.put("Qrs", this.Qrs);
            item.put("pxis", this.pxis);
            item.put("Qxis", this.Qxis);
            item.put("Txis", this.Txis);
            return item.toString();
        } catch (Exception e) {
            return "{}";
        }

    }
}
