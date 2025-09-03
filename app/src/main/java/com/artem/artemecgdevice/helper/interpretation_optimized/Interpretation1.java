package com.artem.artemecgdevice.helper.interpretation_optimized;


import android.util.Log;

import java.text.DecimalFormat;
import java.util.ArrayList;


public class Interpretation1 {


    int pdCount, prCount, heartRateCount, rrCount, qrsCount, qtCount, qtcCount, ptQ, ptJ, ptSt, ptTEnd;
    int[] tv1 = new int[AnalysisObjectConstant.TRACEWID];
    Tana[] tanaDetails = new Tana[AnalysisObjectConstant.MAXTRACE];
    Trace[] traceList = new Trace[AnalysisObjectConstant.MAXTRACE];
    Uanar uAnaObject;
    DecimalFormat ecgDecimalFormat = new DecimalFormat("0.00");
    double pDuration, prInterval, qtInterval, qrsDuration, rrInterval, qtcInterval,heartRate;


    public void initializeAnalysis() {
        for (int i = 0; i < AnalysisObjectConstant.MAXTRACE; i++)
        {
            Tana tanaObject = new Tana(new ArrayList<>(), false, false, false, 0, 0, 0f, 0f, 0f, 0f, -1, -1, 0, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.0);
            Trace traceObject = new Trace("", 0, 0, 0, 0, new ArrayList<>(), 0, 0, 0);
            for (int j = 0; j < AnalysisObjectConstant.TRACEWID; j++){
                tanaObject.getPts().add(-1);
            }
            tanaDetails[i]=tanaObject;
            traceList[i]=traceObject;
        }
        uAnaObject = new Uanar(0, 0, 0, 0, 0f, 0f, 0d, 0d, 0f, 0f, 0, 0f, 0f, 0f, new ArrayList<>());
        qtcInterval = 0.0;
        pdCount = prCount = 0;
        heartRate = heartRateCount = rrCount = qrsCount = qtCount = qtcCount = 0;
        pDuration = prInterval = qtInterval = rrInterval = qrsDuration = 0.0;
    }


    public void fillInputData(EcgsLeadData[] siRawData, double[] siAnalysisPoints, float iAge) {
        for (int i = 0; i < AnalysisObjectConstant.MAXTRACE; i++) {
            for (int j = 0; j < AnalysisObjectConstant.TRACEWID; j++) {
                traceList[i].getArr().add(siRawData[j].getvalueByLeadname(i + 1));
                if (siAnalysisPoints[j] == AnalysisObjectConstant.POINT_Q) {
                    tanaDetails[i].getPts().set(j, AnalysisObjectConstant.QON);
                } else if (siAnalysisPoints[j]  == AnalysisObjectConstant.POINT_J) {
                    tanaDetails[i].getPts().set(j, AnalysisObjectConstant.J);
                    float iIndex = j + (float) ((Constant.POSTJ_POINT + 1) * 10 * AnalysisObjectConstant.TEAK_PER_SECOND) / 1000;
                    if (iIndex < AnalysisObjectConstant.TRACEWID) {
                        tanaDetails[i].getPts().set((int) iIndex, AnalysisObjectConstant.ST);
                    }
                }

            }
        }
        uAnaObject.setAge(iAge);
    }


    public InterpretationResult analyse(double heartRate) {
        for (int i = 0; i < AnalysisObjectConstant.MAXTRACE; i++) {
            analyzePWave(i);
            analyzeTWave(i);
            analyzeParameters(i);

        }
        updateUniversalAnalysis();
        analyzeAxis();
        String strHr = String.valueOf(heartRate).split("\\.")[0];
        if (strHr.equals("0")) {
            strHr = String.valueOf(tanaDetails[1].getHrat()).split("\\.")[0];
        }
        return new InterpretationResult(strHr, Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(uAnaObject.getPr()))).toString(), Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(tanaDetails[1].getSt()))).toString(), Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(tanaDetails[1].getRr()))).toString(), Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(uAnaObject.getQt()))).toString(), Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(uAnaObject.getQtc()))).toString(), Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(tanaDetails[1].getQrs()))).toString(), Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(uAnaObject.getPaxis()))).toString(), Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(uAnaObject.getQaxis()))).toString(), Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(uAnaObject.getTaxis()))).toString());
    }

    public void analyzePWave(int lead) {
        int i , j , jMin , previousQ ;
        boolean done ;

        for (i = AnalysisObjectConstant.PSTICK; i < AnalysisObjectConstant.TRACEWID; i++) {
            tv1[i]= (traceList[lead].getArr().get(i) - traceList[lead].getArr().get(i - AnalysisObjectConstant.PSTICK));
        }
        for (previousQ = -1, i = 0; i < AnalysisObjectConstant.TRACEWID; i++) {
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.QON && previousQ >= 0) {
                jMin = previousQ + 84; /* 42 is @350ms */
                for (done = false, j = i; !done && j > jMin; j--) {
                    if (tv1[j] > AnalysisObjectConstant.PSLOPE && tv1[j - 1] > AnalysisObjectConstant.PSLOPE) { // upright
                        done = isPWave(lead, j, jMin, true); //true indicates
                    } else if (tv1[j] < (-1 * AnalysisObjectConstant.PSLOPE) && tv1[j - 1] < (-1 * AnalysisObjectConstant.PSLOPE)) {
                        done = isPWave(lead, j, jMin, false); //false indicates -ve slope
                    }
                }
            }
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.QON) {
                previousQ = i;
            }
        }
    }

    ///done...................
    public boolean isPWave(int lead, int j, int jMin, boolean positiveSlope) {
        int k , l , startPoint , peakPoint , endPoint ;
        int side1 , side2 ;
        boolean done ;
        if (positiveSlope) {
            /* Find opposite side of bulge */
            for (done = false, k = j; !done && k >= jMin; k--) {
                if (tv1[k] < (-1 * AnalysisObjectConstant.PSLOPE) && tv1[k - 1] < (-1 * AnalysisObjectConstant.PSLOPE)) {
                    done = true;
                }
            }
            if (!done) {
                return (true);
            }
            for (k++; k >= jMin; k--) {
                /*
                 * Find start of bulge by looking at PSTICKL consecutive sticks
                 * (@10 sticks)
                 */
                for (done = true, l = 0; done && l < AnalysisObjectConstant.PSTICKL; l++) {
                    if (tv1[k - l] < (-1 * AnalysisObjectConstant.PSLOPE)) {
                        done = false;
                    }
                }
                if (done) {
                    /* Find high point on sticks at j & k */
                    for (endPoint = j, l = 1; l <= AnalysisObjectConstant.PSTICK; l++)
                        if (traceList[lead].getArr().get(endPoint) <= traceList[lead].getArr().get(j - l)) {
                            endPoint = j - l;
                        }
                    for (startPoint = k, l = 1; l <= AnalysisObjectConstant.PSTICK; l++)

                        if (traceList[lead].getArr().get(startPoint) < traceList[lead].getArr().get(k - l)) {
                            startPoint = k - l;
                        }
                    /* Find lowest peak between startPoint & endPoint */
                    for (peakPoint = startPoint, l = startPoint + 1; l <= endPoint; l++)
                        if (traceList[lead].getArr().get(l) < traceList[lead].getArr().get(peakPoint)) {
                            peakPoint = l;
                        }
                    side1 = traceList[lead].getArr().get(startPoint) - traceList[lead].getArr().get(peakPoint);
                    side2 = traceList[lead].getArr().get(endPoint) - traceList[lead].getArr().get(peakPoint);

                    if ((endPoint - startPoint) > AnalysisObjectConstant.PWIDMIN && (endPoint - startPoint) < AnalysisObjectConstant.PWIDMAX && side1 > AnalysisObjectConstant.PHITMIN && side2 > AnalysisObjectConstant.PHITMIN) {
                        tanaDetails[lead].getPts().set(startPoint, AnalysisObjectConstant.PON);
                        tanaDetails[lead].getPts().set(peakPoint, AnalysisObjectConstant.PPEAK);
                        if (tanaDetails[lead].getPts().get(endPoint) != AnalysisObjectConstant.QON) {
                            tanaDetails[lead].getPts().set(endPoint, AnalysisObjectConstant.PEND);
                        } else {
                            tanaDetails[lead].getPts().set(endPoint - 1, AnalysisObjectConstant.PEND);
                        }
                        return (true);
                    }
                }
            }
            return (true);
        } else {
            for (done = false, k = j; !done && k >= jMin; k--) {
                if (tv1[k] > AnalysisObjectConstant.PSLOPE && tv1[k - 1] > AnalysisObjectConstant.PSLOPE) {
                    done = true;
                }
            }
            if (!done) {
                return (false);
            }
            for (k++; k >= jMin; k--) {
                for (done = true, l = 0; done && l < AnalysisObjectConstant.PSTICKL; l++) {
                    if (tv1[k - l] > AnalysisObjectConstant.PSLOPE) {
                        done = false;
                    }
                }
                if (done) {
                    for (endPoint = j, l = 1; l <= AnalysisObjectConstant.PSTICK; l++) {
                        if (traceList[lead].getArr().get(endPoint) >= traceList[lead].getArr().get(j - l)) {
                            endPoint = j - l;
                        }
                    }
                    for (startPoint = k, l = 1; l <= AnalysisObjectConstant.PSTICK; l++) {
                        //if (traceList[lead].arr[startPoint] > traceList[lead].arr[k- l])
                        if (traceList[lead].getArr().get(startPoint) > traceList[lead].getArr().get(k - l)) {
                            startPoint = k - l;
                        }
                    }
                    for (peakPoint = startPoint, l = startPoint + 1; l <= endPoint; l++) {
                        if (traceList[lead].getArr().get(l) > traceList[lead].getArr().get(peakPoint)) {
                            peakPoint = l;
                        }
                    }
                    side1 = traceList[lead].getArr().get(peakPoint) - traceList[lead].getArr().get(startPoint);
                    side2 = traceList[lead].getArr().get(peakPoint) - traceList[lead].getArr().get(endPoint);
                    if ((endPoint - startPoint) > AnalysisObjectConstant.PWIDMIN && (endPoint - startPoint) < AnalysisObjectConstant.PWIDMAX && side1 > AnalysisObjectConstant.PHITMIN && side2 > AnalysisObjectConstant.PHITMIN) {
                        tanaDetails[lead].getPts().set(startPoint, AnalysisObjectConstant.PON);
                        tanaDetails[lead].getPts().set(peakPoint, AnalysisObjectConstant.PPEAK);
                        if (tanaDetails[lead].getPts().get(endPoint) != AnalysisObjectConstant.QON) {
                            tanaDetails[lead].getPts().set(endPoint, AnalysisObjectConstant.PEND);
                        } else {
                            tanaDetails[lead].getPts().set(endPoint - 1, AnalysisObjectConstant.PEND);
                        }
                        return (true);
                    }
                }
            }
            return (false);
        }

    }

    public void analyzeTWave(int lead) {
        int i;
			/* Assumed that T is always present after QRS.
			   Sometimes it is iso-electric, hence undetectable.
			   It could be Upright, Inverted, BiphasicUpDn or BiphasicDnUp.
			*/

        for (i = AnalysisObjectConstant.TSTICK; i < AnalysisObjectConstant.TRACEWID; i++) {
            tv1[i]= traceList[lead].getArr().get(i) - traceList[lead].getArr().get(i - AnalysisObjectConstant.TSTICK);
        }
        for (i = 0; i < AnalysisObjectConstant.TRACEWID; i++) {
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.ST) {
                isTWave(lead, i);
            }
        }

    }

    //done.......................
    public void analyzeParameters(int lead) {
        boolean done;
        int[] qons = new int[3];
        int i, j, jMax, qCount;
        int pos1, pos2, pos3, val, val1, val2, vMin, vMax;
        int lenP1, lenP2;
        double dVal1, dVal2;

        float pVal, tVal;
        int qPeak, pPeak, nPeak, sPeak, pPeakAt, qRCross, rSCross;  //added.
        int center, off;
        float vAll;
        float valSt;
        tVal  = 0;
        ptQ = ptJ = ptSt = -1;
        lenP1 = lenP2 = -1;

        for (qCount = 0, i = 0; qCount < 3 && i < AnalysisObjectConstant.TRACEWID; i++) {
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.QON) {
                qons[qCount] = i;
                qCount++;
            }
        }

        val = (qons[qCount - 1] - qons[0]) / (qCount - 1);
        Log.d("Log :: ", "hrat:-" + ((60000.0 / (val * 8.25)) * 2));
        tanaDetails[lead].setHrat((60000.0 / (val * 8.25)) * 2);
        if (tanaDetails[lead].getHrat() > 0) {
            heartRateCount++;
            heartRate += tanaDetails[lead].getHrat();
        }
        tanaDetails[lead].setRr(val * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
        if (tanaDetails[lead].getRr() > 0) {
            rrCount++;
            rrInterval += tanaDetails[lead].getRr();
        }
        ptQ = qons[1];
        jMax = (qCount > 2) ? qons[2] : AnalysisObjectConstant.TRACEWID;

        for (j = qons[1]; j < jMax; j++) {
            if (tanaDetails[lead].getPts().get(j).equals(AnalysisObjectConstant.J)) {
                tanaDetails[lead].setQrs((j - qons[1]) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                qrsCount++;
                qrsDuration += tanaDetails[lead].getQrs();
                ptJ = j;
                tanaDetails[lead].setQrsok(true);
            }
            if (tanaDetails[lead].getPts().get(j).equals(AnalysisObjectConstant.ST))
            {
                ptSt = j;
            }
        }

        pPeak = nPeak = traceList[lead].getArr().get(ptQ);
        pPeakAt  = ptQ;
        for (j = ptQ + 1; j < ptJ; j++) {
            if (traceList[lead].getArr().get(j) > pPeak) {
                pPeak = traceList[lead].getArr().get(j);
                pPeakAt = j;
            }
            if (traceList[lead].getArr().get(j) < nPeak) {
                nPeak = traceList[lead].getArr().get(j);
            }
        }

        if (pPeak > traceList[lead].getArr().get(ptQ) && pPeak > traceList[lead].getArr().get(ptJ)) {
            tanaDetails[lead].setVat((pPeakAt - ptQ) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
            tanaDetails[lead].setRa((pPeak - traceList[lead].getArr().get(ptQ)) / 819.2);
            qPeak = traceList[lead].getArr().get(ptQ);
            qRCross = ptQ;
            for (j = ptQ + 1; j <= pPeakAt; j++) {
                if (traceList[lead].getArr().get(j) < qPeak) {
                    qPeak = traceList[lead].getArr().get(j);
                }
                if (traceList[lead].getArr().get(j) < traceList[lead].getArr().get(ptQ)) {
                    qRCross = j;
                }
            }
            sPeak = traceList[lead].getArr().get(ptJ);
            rSCross = ptJ;
            for (j = ptJ - 1; j >= pPeakAt; j--) {
                if (traceList[lead].getArr().get(j) < sPeak) {
                    sPeak = traceList[lead].getArr().get(j);
                }
                if (traceList[lead].getArr().get(j) < traceList[lead].getArr().get(ptQ)) {
                    rSCross = j;
                }
            }
            if (tanaDetails[lead].getQrsok()) {
                tanaDetails[lead].setQd((qRCross - ptQ) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                tanaDetails[lead].setSd((ptJ - rSCross) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                tanaDetails[lead].setQa((qPeak - traceList[lead].getArr().get(ptQ)) / 819.2);
                if (ptJ > rSCross) {
                    tanaDetails[lead].setSa((sPeak - traceList[lead].getArr().get(qons[1])) / 819.2);
                } else {
                    tanaDetails[lead].setSa(0d);
                }
            } else {
                tanaDetails[lead].setQd(0d);
                tanaDetails[lead].setQa(0d);
                tanaDetails[lead].setSd(0d);
            }
        } else {
            tanaDetails[lead].setQd(0d);
            tanaDetails[lead].setVat(0d);
            if (ptJ > 0) {
                tanaDetails[lead].setSd((ptJ - ptQ) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);

            } else {
                tanaDetails[lead].setSd(0d);
            }
            tanaDetails[lead].setQa(0d);
            tanaDetails[lead].setRa(0d);
            tanaDetails[lead].setSa((nPeak - traceList[lead].getArr().get(ptQ)) / 819.2);
        }
        pos1 = pos2 = pos3 = -1;
        for (i = qons[0] + 1; i < qons[1]; i++) {
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.PON)
            {
                pos1 = i;
            }
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.PPEAK)
            {
                pos2 = i;
            }
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.PEND)
            {
                pos3 = i;
            }
        }
        if (pos1 >= 0) {

            tanaDetails[lead].setPok(true);
            lenP1 = pos1;
            val = traceList[lead].getArr().get(pos2) - traceList[lead].getArr().get(pos1);
            val += (traceList[lead].getArr().get(pos2) - traceList[lead].getArr().get(pos3));
            pVal = (float) (val / 2.0 / 820.0);
            if (pVal >= 0) {
                tanaDetails[lead].setPapos(pVal);
                tanaDetails[lead].setPtype(AnalysisObjectConstant.PUP);
            } else {
                tanaDetails[lead].setPaneg(pVal);
                tanaDetails[lead].setPtype(AnalysisObjectConstant.PINV);
            }
            pDuration += (pos3 - pos1) * 1000.0 / AnalysisObjectConstant.TICKPERSEC;
            tanaDetails[lead].setPr((float) ((i - pos1) * 1000.0 / AnalysisObjectConstant.TICKPERSEC));
            prInterval += (i - pos1) * 1000.0 / AnalysisObjectConstant.TICKPERSEC;
            pdCount++;
            prCount++;

        }
        jMax = (qCount > 2) ? qons[2] : AnalysisObjectConstant.TRACEWID;
        pos1 = pos2 = -1;
        for (j = qons[1]; j < jMax; j++) {
            if (tanaDetails[lead].getPts().get(j) == AnalysisObjectConstant.ST) {
                pos1 = j;
            }
            if (tanaDetails[lead].getPts().get(j) == AnalysisObjectConstant.TEND) {
                pos2 = j;
            }
        }
        if (pos1 >= 0 && pos2 >= 0) {
            tanaDetails[lead].setTok(true);
            lenP2 = pos2;
            vMin = vMax = traceList[lead].getArr().get(pos1);
            for (j = pos1 + 1; j <= pos2; j++) {
                if (traceList[lead].getArr().get(j) < vMin) {
                    vMin = traceList[lead].getArr().get(j);
                }
                if (traceList[lead].getArr().get(j) > vMax) {
                    vMax = traceList[lead].getArr().get(j);
                }
            }
            tVal = (float) ((vMax - vMin) / 820.0);
            tanaDetails[lead].setQt((pos2 - qons[1]) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
            qtInterval += tanaDetails[lead].getQt();
            qtCount++;
            dVal1 = tanaDetails[lead].getQt() / 1000.0;
            dVal2 = tanaDetails[lead].getRr() / 1000.0;
            if (dVal2 > 0) {
                tanaDetails[lead].setQtc((dVal1 / Math.sqrt(dVal2)) * 1000);
                qtcInterval += tanaDetails[lead].getQtc();
                qtcCount++;
            }
            val = (vMax - vMin) * 2 / 10;
            if ((vMax - val) > traceList[lead].getArr().get(pos1) && (vMax - val) > traceList[lead].getArr().get(pos2) && (vMin + val) < traceList[lead].getArr().get(pos1) && (vMin + val) < traceList[lead].getArr().get(pos2)) {
                tanaDetails[lead].setTtype(AnalysisObjectConstant.TBI);
                if ((vMax - val) > (vMin + val)) {
                    tanaDetails[lead].setTapos(tVal);
                } else {
                    tanaDetails[lead].setTaneg(-1 * tVal);
                }

            } else {
                for (done = false, j = pos1 + 1; !done && j < pos2; j++) {
                    val1 = traceList[lead].getArr().get(j - 1) - traceList[lead].getArr().get(j - 1 - AnalysisObjectConstant.TSTICK);
                    val2 = traceList[lead].getArr().get(j) - traceList[lead].getArr().get(j - AnalysisObjectConstant.TSTICK);

						/*if (val1 > moduleexportsInterpretation1.constant.TSLOPMIN
								&& val2 > moduleexportsInterpretation1.constant.TSLOPMIN)
*/
                    if (val1 > AnalysisObjectConstant.TSLOPMIN && val2 > AnalysisObjectConstant.TSLOPMIN) {
                        done = true;
                        //tanaDetails[lead].ttype = moduleexportsInterpretation1.constant.TUP;
                        tanaDetails[lead].setTtype(AnalysisObjectConstant.TUP);
                    } else if (val1 < (-1 * AnalysisObjectConstant.TSLOPMIN) && val2 < (-1 * AnalysisObjectConstant.TSLOPMIN)) {
                        done = true;
                        //tanaDetails[lead].ttype = moduleexportsInterpretation1.constant.TINV;
                        tanaDetails[lead].setTtype(AnalysisObjectConstant.TINV);
                    }
                }
            }
        }
        if (tanaDetails[lead].getTtype() == AnalysisObjectConstant.TUP) {
            //tanaDetails[lead].tapos = tval;
            tanaDetails[lead].setTapos(tVal);
        } else if (tanaDetails[lead].getTtype() == AnalysisObjectConstant.TINV) {
            tanaDetails[lead].setTaneg(-1 * tVal);
        }

        tanaDetails[lead].setLen(val);
        if (lenP1 >= 0) {
            tanaDetails[lead].setSpt(lenP1 - 15);
        } else {
            tanaDetails[lead].setSpt(qons[1] - tanaDetails[lead].getLen() * 3 / 10);
        }

        if (lenP2 >= 0 && (lenP2 - tanaDetails[lead].getSpt() + 10) > tanaDetails[lead].getLen()) {
            tanaDetails[lead].setLen(lenP2 - tanaDetails[lead].getSpt() + 5);
        }
        if ((tanaDetails[lead].getSpt() + tanaDetails[lead].getLen()) > AnalysisObjectConstant.TRACEWID) {
            tanaDetails[lead].setLen(AnalysisObjectConstant.TRACEWID - tanaDetails[lead].getSpt());
        }

        if (tanaDetails[lead].getQrsok()) {
            valSt = traceList[lead].getArr().get(ptSt) - traceList[lead].getArr().get(ptQ);
            tanaDetails[lead].setSt(((valSt * 500) / 4096) / 10);
            if (tanaDetails[lead].getSt() < -5 || tanaDetails[lead].getSt() > 7){
                tanaDetails[lead].setSt(0);
            }
            center = (ptJ + 9);
            off = (20 * AnalysisObjectConstant.TICKPERSEC / 1000) + 1;
            if ((center + off) < AnalysisObjectConstant.TRACEWID && (center - off) > 0) {
                vAll = traceList[lead].getArr().get(center + off) - traceList[lead].getArr().get(center - off);
                vAll = vAll * 1000 / 40;
                tanaDetails[lead].setStslop(((vAll * 50) / 4096) / 10);

            }

        }


    }

    public void isTWave(int lead, int i) {

        int j , k ;
        int jMin, jMax, slope, vMin, vMax;
        boolean done, gotIt;
        jMin = i + AnalysisObjectConstant.TSEARCHL;
        jMax = i + AnalysisObjectConstant.TSEARCHR;
        for (k = i; k < (AnalysisObjectConstant.TRACEWID - AnalysisObjectConstant.TSTICKL) && tanaDetails[lead].getPts().get(k) != AnalysisObjectConstant.PON && tanaDetails[lead].getPts().get(k) != AnalysisObjectConstant.QON; k++){
        }
        if (jMax > k) {
            jMax = k;
        }
        slope = 0;
        for (j = jMin; j < jMax; j++) {
            if (Math.abs(tv1[j]) > slope) {
                slope = Math.abs(tv1[j]);
            }
        }
        slope = slope / AnalysisObjectConstant.TSLOPDIV;
        if (slope < AnalysisObjectConstant.TSLOPMIN) {
            slope = AnalysisObjectConstant.TSLOPMIN;
        }
        if (slope > AnalysisObjectConstant.TSLOPMAX) {
            slope = AnalysisObjectConstant.TSLOPMAX;
        }
        for (done = false, j = jMin; !done && j < jMax; j++) {
            for (gotIt = true, k = 0; gotIt && k < AnalysisObjectConstant.TSTICKL; k++) {
                if (Math.abs(tv1[j + k]) > slope) {
                    gotIt = false;
                }
            }
            if (gotIt) {
                done = true;
            }
        }

        if (done) {
            j = j - 1;
            vMin = vMax = traceList[lead].getArr().get(i);
            for (k = i + 1; k <= j; k++) {
                if (traceList[lead].getArr().get(k) < vMin) {
                    vMin = traceList[lead].getArr().get(k);
                }
                if (traceList[lead].getArr().get(k) > vMax) {
                    vMax = traceList[lead].getArr().get(k);
                }
            }
            if ((j - i) > AnalysisObjectConstant.TWIDMIN && (j - i) < AnalysisObjectConstant.TWIDMAX && (vMax - vMin) > AnalysisObjectConstant.THITMIN) {
                tanaDetails[lead].getPts().set(j, AnalysisObjectConstant.TEND);
                ptTEnd = j;
            }
        }
    }


    public void analyzeAxis() {
        int leadI, leadAVF, iLeadII;
        double iValII;
        double valIp , valAVFp , valIqrs = 0, valAVFqrs = 0, valIt = 0, valAVFt = 0;
        float valIIqrs = 0, valIIt = 0;
        ArrayList<CalculetedObject> afterCalculatedObject = new ArrayList<>();
        leadI = 0;
        leadAVF = 5;
        iLeadII = 1;
        for (int p = 0; p < AnalysisObjectConstant.TOTAL_LEADS; p++) {
            afterCalculatedObject.add(new CalculetedObject(0, 0, 0, 0, 0, 0, 0, 0, 0));
        }
        iValII = (tanaDetails[iLeadII].getPapos() + tanaDetails[iLeadII].getPaneg()) * 1000;
        valAVFp = (tanaDetails[leadAVF].getPapos() + tanaDetails[leadAVF].getPaneg()) * 1000;
        valIp = (tanaDetails[leadI].getPapos() + tanaDetails[leadI].getPaneg()) * 1000;

        if (valAVFp == 0 && valIp == 0) {
            tanaDetails[0].setPok(false);
            tanaDetails[5].setPok(false);
        } else {
            tanaDetails[0].setPok(true);
            tanaDetails[5].setPok(true);
            if (valAVFp == 0) {
                if (valIp > iValII)
                    valAVFp = 0;
                else valAVFp = Math.sqrt((iValII * iValII) - (valIp * valIp));
            }
            if (valIp == 0 && valAVFp != 0) {
                if (valAVFp > iValII)
                    valIp = 0;
                else valIp = Math.sqrt((iValII * iValII) - (valAVFp * valAVFp));
            }
        }
        afterCalculatedObject.set(leadI, analyzeAxisValue(leadI, valIqrs, valIt));
        afterCalculatedObject.set(leadAVF, analyzeAxisValue(leadAVF, valAVFqrs, valAVFt));
        afterCalculatedObject.set(iLeadII, analyzeAxisValue(iLeadII, valIIqrs, valIIt));
        tanaDetails[0].setTok(false);
        tanaDetails[5].setTok(false);
        uAnaObject.setPaxis(calculateAxisAngle(valIp, valAVFp));
        uAnaObject.setQaxis(calculateAxisAngle(afterCalculatedObject.get(leadI).getValqrs(), afterCalculatedObject.get(leadAVF).getValqrs()));
        uAnaObject.setTaxis(calculateAxisAngle(afterCalculatedObject.get(leadI).getValt(), afterCalculatedObject.get(leadAVF).getValt()));

    }

    //done.......................................
    public CalculetedObject analyzeAxisValue(int lead, double valQrs, double valT) {
        int i ;
        double iMax , ptQOn , ptJ , ptSt, ptTEnd , valMin = 0, valMax = 0;
        iMax = tanaDetails[lead].getSpt() + tanaDetails[lead].getLen();
        ptQOn = ptJ = ptSt = ptTEnd = -1;
        for (i = tanaDetails[lead].getSpt(); i < iMax; i++) {
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.QON) {
                ptQOn = i;
            }
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.J) {
                ptJ = i;
            }
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.ST) {
                ptSt = i;
            }
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.TEND) {
                ptTEnd = i;
            }
        }
        if (ptQOn >= 0 && ptJ >= 0) {
            valMin = valMax = traceList[lead].getArr().get((int) ptQOn);
            for (i = (int) (ptQOn + 1); i <= ptJ; i++) {
                if (valMin > traceList[lead].getArr().get(i)) {
                    valMin = traceList[lead].getArr().get(i);
                }
                if (valMax < traceList[lead].getArr().get(i)) {
                    valMax = traceList[lead].getArr().get(i);
                }
            }
            valQrs = (valMax - traceList[lead].getArr().get((int) ptQOn)) - (traceList[lead].getArr().get((int) ptQOn) - valMin);
        } else {
            valQrs = 0;
        }

        if (ptSt >= 0 && ptTEnd >= 0) {
            valMin = valMax = traceList[lead].getArr().get((int) ptTEnd);
            for (i = (int) ptSt; i < ptTEnd; i++) {
                if (valMin > traceList[lead].getArr().get(i)) {
                    valMin = traceList[lead].getArr().get(i);
                }
                if (valMax < traceList[lead].getArr().get(i)) {
                    valMax = traceList[lead].getArr().get(i);
                }
            }
            valT = (valMax - traceList[lead].getArr().get((int) ptTEnd)) - (traceList[lead].getArr().get((int) ptTEnd) - valMin);
        } else {
            valT = 0;
        }
        return new CalculetedObject(iMax, ptQOn, ptJ, ptSt, ptTEnd, valMin, valMax, valT, valQrs);
    }

    public double calculateAxisAngle(double valueI, double valueAVF) {

        double diagonal, angle;

        if (valueAVF == 0 && valueI >= 0) {
            return (0);
        }
        if (valueAVF == 0 && valueI < 0) {
            return (180);
        }
        if (valueI == 0 && valueAVF > 0) {
            return (90);
        }
        if (valueI == 0 && valueAVF < 0) {
            return (-90);
        }
        diagonal = Math.sqrt((valueI * valueI) + (valueAVF * valueAVF));


        if (valueI > 0 && valueAVF > 0) {
            angle = Math.asin(valueAVF / diagonal);
        } else if (valueI < 0 && valueAVF > 0) {
            angle = Math.asin(valueI * -1.0 / diagonal) + (3.14 / 2.0); //M_PI
        } else if (valueI < 0 && valueAVF < 0) {
            angle = (Math.asin((valueI * -1.0 / diagonal) * -1.0) * -1.0) - (3.14 / 2.0); //M_PI
        } else if (valueI > 0 && valueAVF < 0) {
            angle = Math.asin(valueAVF * -1.0 / diagonal) * -1.0;
        } else {
            angle = 0.0;
        }

        return ((angle * 180.0 / 3.14)); //M_PI
    }

    public void updateUniversalAnalysis() {
        if (heartRateCount > 0) {
            uAnaObject.setHr(heartRate / heartRateCount);
        }
        if (prCount > 0) {
            uAnaObject.setPr(prInterval / prCount);
        }
        if (pdCount > 0) {
            uAnaObject.setPd(pDuration / pdCount);
        }
        if (rrCount > 0) {
            uAnaObject.setRr(rrInterval / rrCount);
        }
        if (qrsCount > 0) {
            uAnaObject.setQrs(qrsDuration / qrsCount);
        }
        if (qtCount > 0) {
            uAnaObject.setQt(qtInterval / qtCount);
        }
        if (qtcCount > 0) {
            uAnaObject.setQtc((qtcInterval / qtcCount));
        }
    }
}