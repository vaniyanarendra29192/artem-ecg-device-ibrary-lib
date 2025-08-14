package com.artem.artemecgdevice.helper.interpretation;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class InterpretationResult {
    public String heartRate, prInterval, stSegment, rrInterval, qtInterval, qtcInterval, qrsDuration, pAxis, qAxis, tAxis;

    public InterpretationResult(String heartRate, String prInterval, String stSegment, String rrInterval, String qtInterval, String qtcInterval, String qrsDuration, String pAxis, String qAxis, String tAxis) {
        this.heartRate = heartRate;
        this.prInterval = prInterval;
        this.stSegment = stSegment;
        this.rrInterval = rrInterval;
        this.qtInterval = qtInterval;
        this.qtcInterval = qtcInterval;
        this.qrsDuration = qrsDuration;
        this.pAxis = pAxis;
        this.qAxis = qAxis;
        this.tAxis = tAxis;
    }

    public String getHeartRate() {
        return heartRate;
    }

    public void setHeartRate(String heartRate) {
        this.heartRate = heartRate;
    }

    public String getPrInterval() {
        return prInterval;
    }

    public void setPrInterval(String prInterval) {
        this.prInterval = prInterval;
    }

    public String getStSegment() {
        return stSegment;
    }

    public void setStSegment(String stSegment) {
        this.stSegment = stSegment;
    }

    public String getRrInterval() {
        return rrInterval;
    }

    public void setRrInterval(String rrInterval) {
        this.rrInterval = rrInterval;
    }

    public String getQtInterval() {
        return qtInterval;
    }

    public void setQtInterval(String qtInterval) {
        this.qtInterval = qtInterval;
    }

    public String getQtcInterval() {
        return qtcInterval;
    }

    public void setQtcInterval(String qtcInterval) {
        this.qtcInterval = qtcInterval;
    }

    public String getQrsDuration() {
        return qrsDuration;
    }

    public void setQrsDuration(String qrsDuration) {
        this.qrsDuration = qrsDuration;
    }

    public String getPAxis() {
        return pAxis;
    }

    public void setPAxis(String pAxis) {
        this.pAxis = pAxis;
    }

    public String getQAxis() {
        return qAxis;
    }

    public void setQAxis(String qAxis) {
        this.qAxis = qAxis;
    }

    public String getTAxis() {
        return tAxis;
    }

    public void setTAxis(String tAxis) {
        this.tAxis = tAxis;
    }

    public String jsonString() {
        try {
            JSONArray measurementsArray = new JSONArray();
            measurementsArray.put(getMeasurementJSON("HR",this.heartRate,"bpm"));
            measurementsArray.put(getMeasurementJSON("PR",this.prInterval,"ms"));
            measurementsArray.put(getMeasurementJSON("ST",this.stSegment,"ms"));
            measurementsArray.put(getMeasurementJSON("R-R",this.rrInterval,"ms"));
            measurementsArray.put(getMeasurementJSON("QT",this.qtInterval,"ms"));
            measurementsArray.put(getMeasurementJSON("QTc",this.qtcInterval,"ms"));
            measurementsArray.put(getMeasurementJSON("QRs",this.qrsDuration,"ms"));
            measurementsArray.put(getMeasurementJSON("P",this.pAxis,"deg"));
            measurementsArray.put(getMeasurementJSON("QRS",this.qAxis,"deg"));
            measurementsArray.put(getMeasurementJSON("T",this.tAxis,"deg"));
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
