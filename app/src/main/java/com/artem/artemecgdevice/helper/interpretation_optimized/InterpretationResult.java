package com.artem.artemecgdevice.helper.interpretation_optimized;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class InterpretationResult {
    public String hr, pr, st, rr, Qt, Qtc, Qrs, pxis, Qxis, Txis;

    public InterpretationResult(String hr, String pr, String st, String rr, String qt, String qtc, String qrs, String pxis, String qxis, String txis) {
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
            JSONArray measurementsArray = new JSONArray();
            measurementsArray.put(getMeasurementJSON("HR",this.hr,"bpm"));
            measurementsArray.put(getMeasurementJSON("PR",this.pr,"ms"));
            measurementsArray.put(getMeasurementJSON("ST",this.st,"ms"));
            measurementsArray.put(getMeasurementJSON("R-R",this.rr,"ms"));
            measurementsArray.put(getMeasurementJSON("QT",this.Qt,"ms"));
            measurementsArray.put(getMeasurementJSON("QTc",this.Qtc,"ms"));
            measurementsArray.put(getMeasurementJSON("QRs",this.Qrs,"ms"));
            measurementsArray.put(getMeasurementJSON("P",this.pxis,"deg"));
            measurementsArray.put(getMeasurementJSON("QRS",this.Qxis,"deg"));
            measurementsArray.put(getMeasurementJSON("T",this.Txis,"deg"));
            return measurementsArray.toString();
        } catch (Exception e) {
            return "{}";
        }

    }

    private JSONObject getMeasurementJSON(String name, String value, String uom) {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("name", name);
            jsonObject.put("value", value);
            jsonObject.put("uom", uom);
            return jsonObject;
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }

    }
}
