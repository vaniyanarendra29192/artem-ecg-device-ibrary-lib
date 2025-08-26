package com.artem.artemecgdevice.helper.interpretation;


import android.util.Log;

import java.text.DecimalFormat;
import java.util.ArrayList;


public class Interpretation1 {


    int pdCount, prCount, heartRate, heartRateCount, rrCount, qrsCount, qtCount, qtcCount, ptQ, ptJ, ptSt, ptTEnd;
    int[] tv1 = new int[AnalysisObjectConstant.TRACEWID];
    Tana[] tanaDetails = new Tana[AnalysisObjectConstant.MAXTRACE];
    Trace[] traceList = new Trace[AnalysisObjectConstant.MAXTRACE];
    Uanar uAnaObject;
    DecimalFormat ecgDecimalFormat = new DecimalFormat("0.00");
    double pDuration, prInterval, qtInterval, qrsDuration, rrInterval, qtcInterval;


    public void InitializeAnalysis() {
        int i, j, anapage = 0;
        for (i = 0; i < AnalysisObjectConstant.MAXTRACE; i++)
        {
            Tana tanaObject = new Tana(new ArrayList<Integer>(), false, false, false, 0, 0, 0f, 0f, 0f, 0f, -1, -1, 0, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.0);
            Trace traceObject = new Trace("", 0, 0, 0, 0, new ArrayList<Integer>(), 0, 0, 0);
            for (j = 0; j < AnalysisObjectConstant.TRACEWID; j++){
                tanaObject.getPts().add(-1);
            }
            tanaDetails[i]=tanaObject;
            traceList[i]=traceObject;
        }
        uAnaObject = new Uanar(0, 0, 0, 0, 0f, 0f, 0d, 0d, 0f, 0f, 0, 0f, 0f, 0f, new ArrayList<Float>());

        qtcInterval = 0.0;
        pdCount = prCount = 0;
        heartRate = heartRateCount = rrCount = qrsCount = qtCount = qtcCount = 0;
        pDuration = prInterval = qtInterval = rrInterval = qrsDuration = 0.0;
    }


    public void FillInputData(EcgsLeadData[] siRawData, double[] siAnalysisPoints, float iAge) {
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
            anaP(i);
            anaT(i);
            anaparam(i);

        }
        upuana();
        anaaxis();
        String strHr = String.valueOf(heartRate).split("\\.")[0];
        if (strHr.equals("0")) {
            strHr = String.valueOf(tanaDetails[1].getHrat()).split("\\.")[0];
        }
        return new InterpretationResult(strHr, Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(uAnaObject.getPr()))).toString(), Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(tanaDetails[1].getSt()))).toString(), Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(tanaDetails[1].getRr()))).toString(), Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(uAnaObject.getQt()))).toString(), Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(uAnaObject.getQtc()))).toString(), Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(tanaDetails[1].getQrs()))).toString(), Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(uAnaObject.getPaxis()))).toString(), Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(uAnaObject.getQaxis()))).toString(), Double.valueOf(Double.parseDouble(ecgDecimalFormat.format(uAnaObject.getTaxis()))).toString());
    }

    public void anaP(int lead) {
        int i = 0, j = 0, jmin = 0, prevq = 0;
        boolean done = false;

        for (i = AnalysisObjectConstant.PSTICK; i < AnalysisObjectConstant.TRACEWID; i++) {
            tv1[i]= (traceList[lead].getArr().get(i) - traceList[lead].getArr().get(i - AnalysisObjectConstant.PSTICK));
        }
        for (prevq = -1, i = 0; i < AnalysisObjectConstant.TRACEWID; i++) {
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.QON && prevq >= 0) {
                jmin = prevq + 84; /* 42 is @350ms */
                for (done = false, j = i; !done && j > jmin; j--) {
                    if (tv1[j] > AnalysisObjectConstant.PSLOPE && tv1[j - 1] > AnalysisObjectConstant.PSLOPE) { // upright
                        done = isP(lead, j, jmin, true); //true indicates
                    } else if (tv1[j] < (-1 * AnalysisObjectConstant.PSLOPE) && tv1[j - 1] < (-1 * AnalysisObjectConstant.PSLOPE)) {
                        done = isP(lead, j, jmin, false); //false indicates -ve slope
                    }
                }
            }
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.QON) {
                prevq = i;
            }
        }
    }

    ///done...................
    public boolean isP(int lead, int j, int jmin, boolean posslop) {
        int k = 0, l = 0, stpt = 0, peakpt = 0, endpt = 0;
        int side1 = 0, side2 = 0;
        boolean done = false;
        if (posslop) {
            /* Find opposite side of bulge */
            for (done = false, k = j; !done && k >= jmin; k--) {
                if (tv1[k] < (-1 * AnalysisObjectConstant.PSLOPE) && tv1[k - 1] < (-1 * AnalysisObjectConstant.PSLOPE)) {
                    done = true;
                } else {
                }
            }
            if (!done) {
                return (true);
            }
            for (k++; k >= jmin; k--) {
                /*
                 * Find start of bulge by looking at PSTICKL consecutive sticks
                 * (@10 sticks)
                 */
                for (done = true, l = 0; done == true && l < AnalysisObjectConstant.PSTICKL; l++) {
                    if (tv1[k - l] < (-1 * AnalysisObjectConstant.PSLOPE)) {
                        done = false;
                    }
                }
                if (done) {
                    /* Find high point on sticks at j & k */
                    for (endpt = j, l = 1; l <= AnalysisObjectConstant.PSTICK; l++)
                        if (traceList[lead].getArr().get(endpt) <= traceList[lead].getArr().get(j - l)) {
                            endpt = j - l;
                        } else {
                        }
                    for (stpt = k, l = 1; l <= AnalysisObjectConstant.PSTICK; l++)

                        if (traceList[lead].getArr().get(stpt) < traceList[lead].getArr().get(k - l)) {
                            stpt = k - l;
                        } else {
                        }
                    /* Find lowest peak between stpt & endpt */
                    for (peakpt = stpt, l = stpt + 1; l <= endpt; l++)
                        if (traceList[lead].getArr().get(l) < traceList[lead].getArr().get(peakpt)) {
                            peakpt = l;
                        } else {
                        }
                    side1 = traceList[lead].getArr().get(stpt) - traceList[lead].getArr().get(peakpt);
                    side2 = traceList[lead].getArr().get(endpt) - traceList[lead].getArr().get(peakpt);

                    if ((endpt - stpt) > AnalysisObjectConstant.PWIDMIN && (endpt - stpt) < AnalysisObjectConstant.PWIDMAX && side1 > AnalysisObjectConstant.PHITMIN && side2 > AnalysisObjectConstant.PHITMIN) {
                        tanaDetails[lead].getPts().set(stpt, AnalysisObjectConstant.PON);
                        tanaDetails[lead].getPts().set(peakpt, AnalysisObjectConstant.PPEAK);
                        if (tanaDetails[lead].getPts().get(endpt) != AnalysisObjectConstant.QON) {
                            tanaDetails[lead].getPts().set(endpt, AnalysisObjectConstant.PEND);
                        } else {
                            tanaDetails[lead].getPts().set(endpt - 1, AnalysisObjectConstant.PEND);
                        }
                        return (true);
                    }
                }
            }
            return (true);
        } else {
            for (done = false, k = j; !done && k >= jmin; k--) {
                if (tv1[k] > AnalysisObjectConstant.PSLOPE && tv1[k - 1] > AnalysisObjectConstant.PSLOPE) {
                    done = true;
                }
            }
            if (!done) {
                return (false);
            }
            for (k++; k >= jmin; k--) {
                for (done = true, l = 0; done == true && l < AnalysisObjectConstant.PSTICKL; l++) {
                    if (tv1[k - l] > AnalysisObjectConstant.PSLOPE) {
                        done = false;
                    }
                }
                if (done) {
                    for (endpt = j, l = 1; l <= AnalysisObjectConstant.PSTICK; l++) {
                        if (traceList[lead].getArr().get(endpt) >= traceList[lead].getArr().get(j - l)) {
                            endpt = j - l;
                        } else {
                        }
                    }
                    for (stpt = k, l = 1; l <= AnalysisObjectConstant.PSTICK; l++) {
                        //if (traceList[lead].arr[stpt] > traceList[lead].arr[k- l])
                        if (traceList[lead].getArr().get(stpt) > traceList[lead].getArr().get(k - l)) {
                            stpt = k - l;
                        }
                    }
                    for (peakpt = stpt, l = stpt + 1; l <= endpt; l++) {
                        if (traceList[lead].getArr().get(l) > traceList[lead].getArr().get(peakpt)) {
                            peakpt = l;
                        }
                    }
                    side1 = traceList[lead].getArr().get(peakpt) - traceList[lead].getArr().get(stpt);
                    side2 = traceList[lead].getArr().get(peakpt) - traceList[lead].getArr().get(endpt);
                    if ((endpt - stpt) > AnalysisObjectConstant.PWIDMIN && (endpt - stpt) < AnalysisObjectConstant.PWIDMAX && side1 > AnalysisObjectConstant.PHITMIN && side2 > AnalysisObjectConstant.PHITMIN) {
                        tanaDetails[lead].getPts().set(stpt, AnalysisObjectConstant.PON);
                        tanaDetails[lead].getPts().set(peakpt, AnalysisObjectConstant.PPEAK);
                        if (tanaDetails[lead].getPts().get(endpt) != AnalysisObjectConstant.QON) {
                            tanaDetails[lead].getPts().set(endpt, AnalysisObjectConstant.PEND);
                        } else {
                            tanaDetails[lead].getPts().set(endpt - 1, AnalysisObjectConstant.PEND);
                        }
                        return (true);
                    }
                }
            }
            return (false);
        }

    }

    public void anaT(int lead) {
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
                isT(lead, i);
            }
        }

    }

    //done.......................
    public boolean anaparam(int lead) {
        boolean done;
        int[] qons = new int[3];
        int i, j, jmax, qcnt;
        int pos1, pos2, pos3, val, val1, val2, vmin, vmax;
        int lenp1, lenp2;
        double dval1, dval2;

        float pval, tval;
        int qpeak, ppeak, npeak, speak, ppeakat, npeakat, qrcross, rscross;  //added.
        int center, off;
        float vall;
        float valst;
        tval  = 0;
        ptQ = ptJ = ptSt = -1;
        lenp1 = lenp2 = -1;

        for (qcnt = 0, i = 0; qcnt < 3 && i < AnalysisObjectConstant.TRACEWID; i++) {
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.QON) {
                qons[qcnt] = i;
                qcnt++;
            }
        }

        if (qcnt < 2) {
            return false;
        } else
        {
            val = (qons[qcnt - 1] - qons[0]) / (qcnt - 1);
            // tanaDetails[lead].hrat = ((60000.0 / (val * 8.25))*2);
            Log.d("Log :: ", "hrat:-" + ((60000.0 / (val * 8.25)) * 2));
            tanaDetails[lead].setHrat((60000.0 / (val * 8.25)) * 2);
            // if(tanaDetails[lead].hrat > 0)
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
            jmax = (qcnt > 2) ? qons[2] : AnalysisObjectConstant.TRACEWID;

            for (j = qons[1]; j < jmax; j++) {
                if (tanaDetails[lead].getPts().get(j).equals(AnalysisObjectConstant.J)) {
                    tanaDetails[lead].setQrs((j - qons[1]) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                    qrsCount++;
                    qrsDuration += tanaDetails[lead].getQrs();
                    ptJ = j;
                    tanaDetails[lead].setQrsok(true);
                } else {
                }
                if (tanaDetails[lead].getPts().get(j).equals(AnalysisObjectConstant.ST)) // todo
                {
                    ptSt = j;
                }
            }

            ppeak = npeak = traceList[lead].getArr().get(ptQ);
            ppeakat = npeakat = ptQ;
            for (j = (int) (ptQ + 1); j < ptJ; j++) {
                if (traceList[lead].getArr().get(j) > ppeak) {
                    ppeak = traceList[lead].getArr().get(j);
                    ppeakat = j;
                }
                if (traceList[lead].getArr().get(j) < npeak) {
                    npeak = traceList[lead].getArr().get(j);
                    npeakat = j;
                }
            }

            if (ppeak > traceList[lead].getArr().get((int) ptQ) && ppeak > traceList[lead].getArr().get((int) ptJ)) {
                tanaDetails[lead].setVat((ppeakat - ptQ) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                tanaDetails[lead].setRa((ppeak - traceList[lead].getArr().get((int) ptQ)) / 819.2);
                qpeak = traceList[lead].getArr().get((int) ptQ);
                qrcross = Math.round(ptQ);
                for (j = (int) (ptQ + 1); j <= ppeakat; j++) {
                    if (traceList[lead].getArr().get(j) < qpeak) {
                        qpeak = traceList[lead].getArr().get(j);
                    }
                    if (traceList[lead].getArr().get(j) < traceList[lead].getArr().get((int) ptQ)) {
                        qrcross = j;
                    }
                }
                speak = traceList[lead].getArr().get((int) ptJ);
                rscross = (int) ptJ;
                for (j = (int) (ptJ - 1); j >= ppeakat; j--) {
                    if (traceList[lead].getArr().get(j) < speak) {
                        speak = traceList[lead].getArr().get(j);
                    }
                    if (traceList[lead].getArr().get(j) < traceList[lead].getArr().get((int) ptQ)) {
                        rscross = j;
                    }
                }
                if (tanaDetails[lead].getQrsok()) {
                    tanaDetails[lead].setQd((qrcross - ptQ) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                    tanaDetails[lead].setSd((ptJ - rscross) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                    tanaDetails[lead].setQa((qpeak - traceList[lead].getArr().get(ptQ)) / 819.2);
                    if (ptJ > rscross) {
                        tanaDetails[lead].setSa((speak - traceList[lead].getArr().get(qons[1])) / 819.2);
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
                tanaDetails[lead].setSa((npeak - traceList[lead].getArr().get((int) ptQ)) / 819.2);
            }
            pos1 = pos2 = pos3 = -1;
            for (i = qons[0] + 1; i < qons[1]; i++) { // if(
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
                lenp1 = pos1;
                val = traceList[lead].getArr().get(pos2) - traceList[lead].getArr().get(pos1);
                val += (traceList[lead].getArr().get(pos2) - traceList[lead].getArr().get(pos3));
                pval = (float) (val / 2.0 / 820.0);
                if (pval >= 0) {
                    tanaDetails[lead].setPapos(pval);
                    tanaDetails[lead].setPtype(AnalysisObjectConstant.PUP);
                } else {
                    tanaDetails[lead].setPaneg(pval);
                    tanaDetails[lead].setPtype(AnalysisObjectConstant.PINV);
                }
                pDuration += (pos3 - pos1) * 1000.0 / AnalysisObjectConstant.TICKPERSEC;
                tanaDetails[lead].setPr((float) ((i - pos1) * 1000.0 / AnalysisObjectConstant.TICKPERSEC));
                prInterval += (i - pos1) * 1000.0 / AnalysisObjectConstant.TICKPERSEC;
                pdCount++;
                prCount++;

            }
            jmax = (qcnt > 2) ? qons[2] : AnalysisObjectConstant.TRACEWID;
            pos1 = pos2 = -1;
            for (j = qons[1]; j < jmax; j++) {
                if (tanaDetails[lead].getPts().get(j) == AnalysisObjectConstant.ST) {
                    pos1 = j;
                }
                if (tanaDetails[lead].getPts().get(j) == AnalysisObjectConstant.TEND) {
                    pos2 = j;
                }
            }
            if (pos1 >= 0 && pos2 >= 0) {
                // tanaDetails[lead].tok = true;
                tanaDetails[lead].setTok(true);
                lenp2 = pos2;
                vmin = vmax = traceList[lead].getArr().get(pos1);
                for (j = pos1 + 1; j <= pos2; j++) {
                    if (traceList[lead].getArr().get(j) < vmin) {
                        vmin = traceList[lead].getArr().get(j);
                    }
                    if (traceList[lead].getArr().get(j) > vmax) {
                        vmax = traceList[lead].getArr().get(j);
                    }
                }
                tval = (float) ((vmax - vmin) / 820.0);
                tanaDetails[lead].setQt((pos2 - qons[1]) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                // qt += tanaDetails[lead].qt;
                qtInterval += tanaDetails[lead].getQt();
                qtCount++;
                // dval1 = tanaDetails[lead].qt / 1000.0;
                // dval2 = tanaDetails[lead].rr / 1000.0;
                dval1 = tanaDetails[lead].getQt() / 1000.0;
                //Log.d("Log :: ","dval1dval1::"+dval1+"    tanaDetails.get(lead).getQt()::"+ tanaDetails.get(lead).getQt());
                dval2 = tanaDetails[lead].getRr() / 1000.0;
                if (dval2 > 0) {
                    // tanaDetails[lead].qtc = (dval1 / Math.sqrt( dval2)) *
                    // 1000.0;
                    tanaDetails[lead].setQtc((dval1 / Math.sqrt(dval2)) * 1000);

                    // qtc += tanaDetails[lead].qtc;
                    qtcInterval += tanaDetails[lead].getQtc();
                    qtcCount++;
                }
                val = (vmax - vmin) * 2 / 10;
                if ((vmax - val) > traceList[lead].getArr().get(pos1) && (vmax - val) > traceList[lead].getArr().get(pos2) && (vmin + val) < traceList[lead].getArr().get(pos1) && (vmin + val) < traceList[lead].getArr().get(pos2)) {
                    // tanaDetails[lead].ttype =
                    // moduleexportsInterpretation1.constant.TBI;
                    tanaDetails[lead].setTtype(AnalysisObjectConstant.TBI);
                    if ((vmax - val) > (vmin + val)) {
                        // tanaDetails[lead].tapos = tval;
                        tanaDetails[lead].setTapos(tval);
                    } else {
                        // tanaDetails[lead].taneg = -1*tval;
                        tanaDetails[lead].setTaneg(-1 * tval);
                    }

                } else {
                    for (done = false, j = pos1 + 1; !done && j < pos2; j++) {
                        // val1 = traceList[lead].arr[j-1] -
                        // traceList[lead].arr[j-1-moduleexportsInterpretation1.constant.TSTICK];
                        val1 = traceList[lead].getArr().get(j - 1) - traceList[lead].getArr().get(j - 1 - AnalysisObjectConstant.TSTICK);
                        // val2 = traceList[lead].arr[j] -
                        // traceList[lead].arr[j-moduleexportsInterpretation1.constant.TSTICK];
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
                        } else {
                        }
                    }
                }
            }
            if (tanaDetails[lead].getTtype() == AnalysisObjectConstant.TUP) {
                //tanaDetails[lead].tapos = tval;
                tanaDetails[lead].setTapos(tval);
            } else if (tanaDetails[lead].getTtype() == AnalysisObjectConstant.TINV) {
                //tanaDetails[lead].taneg = -1 * tval;
                tanaDetails[lead].setTaneg(-1 * tval);
            }

            //tanaDetails[lead].len = (qons[qcnt - 1] - qons[0]) / (qcnt - 1);
            tanaDetails[lead].setLen((qons[qcnt - 1] - qons[0]) / (qcnt - 1));
            if (lenp1 >= 0) {
                //tanaDetails[lead].spt = lenp1 - 15;
                tanaDetails[lead].setSpt(lenp1 - 15);
            } else {
				/*tanaDetails[lead].spt = qons[1]
						- (tanaDetails[lead].len * 3 / 10);*/
                tanaDetails[lead].setSpt(qons[1] - tanaDetails[lead].getLen() * 3 / 10);
            }

            if (lenp2 >= 0 && (lenp2 - tanaDetails[lead].getSpt() + 10) > tanaDetails[lead].getLen()) {
                //	tanaDetails[lead].len = lenp2 - tanaDetails[lead].spt + 5;
                tanaDetails[lead].setLen(lenp2 - tanaDetails[lead].getSpt() + 5);
            }
            if ((tanaDetails[lead].getSpt() + tanaDetails[lead].getLen()) > AnalysisObjectConstant.TRACEWID) {
                //tanaDetails[lead].len = moduleexportsInterpretation1.constant.TRACEWID- tanaDetails[lead].spt;
                tanaDetails[lead].setLen(AnalysisObjectConstant.TRACEWID - tanaDetails[lead].getSpt());
            }

            // calculation of st(mm) & stslop(mv/s)

            if (tanaDetails[lead].getQrsok()) {
                //valst = traceList[lead].arr[ptst] - traceList[lead].arr[ptq];
                valst = traceList[lead].getArr().get((int) ptSt) - traceList[lead].getArr().get((int) ptQ);
                //	tanaDetails[lead].st = ((valst * 500) / 4096) / 10;
                tanaDetails[lead].setSt(((valst * 500) / 4096) / 10);
                // 100lL
				
			/*	if (tanaDetails[lead].st < -5 || tanaDetails[lead].st > 7)
					tanaDetails[lead].st = 0;
				*/
                if (tanaDetails[lead].getSt() < -5 || tanaDetails[lead].getSt() > 7)
                    //tanaDetails[lead].st = 0;
                    tanaDetails[lead].setSt(0);

                center = (ptJ + 9);

                off = (20 * AnalysisObjectConstant.TICKPERSEC / 1000) + 1; // 20MS
                if ((center + off) < AnalysisObjectConstant.TRACEWID && (center - off) > 0) {
					/*vall = traceList[lead].arr[parseInt(center + off)]
							- traceList[lead].arr[parseInt(center - off)];*/

                    vall = traceList[lead].getArr().get((int) (center + off)) - traceList[lead].getArr().get((int) (center - off));

                    vall = vall * 1000 / 40;
                    //tanaDetails[lead].stslop = ((vall * 50) / 4096) / 10; // mV/s
                    // with
                    // 10x
                    tanaDetails[lead].setStslop(((vall * 50) / 4096) / 10);

                } else {
                }

            }


            return true;

        } // end of else loop

    }

    public void isT(int lead, int i) {

        int j = 0, k = 0;
        int jmin, jmax, slope, vmin, vmax;
        boolean done, gotit;
        jmin = i + AnalysisObjectConstant.TSEARCHL;   // todo not found in file
        jmax = i + AnalysisObjectConstant.TSEARCHR;    // todo not found in file
        //Log.d("Log :: ","Jmin???????"+jmin+" Jmax?????"+jmax);
		/*for( k = i; k < (moduleexportsInterpretation1.constant.TRACEWID-moduleexportsInterpretation1.constant.TSTICKL) && 
		 * tanaDetails[lead].pts[k] != moduleexportsInterpretation1.constant.PON && 
		     tanaDetails[lead].pts[k] != moduleexportsInterpretation1.constant.QON; k++)
			;*/
        for (k = i; k < (AnalysisObjectConstant.TRACEWID - AnalysisObjectConstant.TSTICKL) && tanaDetails[lead].getPts().get(k) != AnalysisObjectConstant.PON && tanaDetails[lead].getPts().get(k) != AnalysisObjectConstant.QON; k++)
            ;

        if (jmax > k) {
            jmax = k;
        }
        slope = 0;
        for (j = (int) jmin; j < jmax; j++) {
            //if( Math.abs(tv1[j]) > slope)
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
        for (done = false, j = (int) jmin; !done && j < jmax; j++) {
            for (gotit = true, k = 0; gotit && k < AnalysisObjectConstant.TSTICKL; k++) {
                //if( Math.abs(tv1[j+k]) > slope)
                if (Math.abs(tv1[j + k]) > slope) {
                    gotit = false;
                }
            }
            if (gotit) {
                done = true;
            }
        }

        if (done) {
            j = j - 1;
            /* How about finding isoelectric point on stick at j */
            vmin = vmax = traceList[lead].getArr().get(i);
            for (k = i + 1; k <= j; k++) {
                if (traceList[lead].getArr().get(k) < vmin) {
                    vmin = traceList[lead].getArr().get(k);
                }
                if (traceList[lead].getArr().get(k) > vmax) {
                    vmax = traceList[lead].getArr().get(k);
                }
            }
            if ((j - i) > AnalysisObjectConstant.TWIDMIN && (j - i) < AnalysisObjectConstant.TWIDMAX && (vmax - vmin) > AnalysisObjectConstant.THITMIN) {
                tanaDetails[lead].getPts().set(j, AnalysisObjectConstant.TEND);
                ptTEnd = j;
                //	AnnotationBuffer[lead][j] = 20;
            }
        }
    }

    //done...................
    public void anaaxis() {
        // changes are made in this function by kiran & shyam
        //to calculate value of
        // valIp , when tana[leadI].pok = false.
        // the value is found out using value of lead 2.
        int leadI, leadaVF, iLeadII;
        double iValII;
        //float theta;
        double valIp = 0, valaVFp = 0, valIqrs = 0, valaVFqrs = 0, valIt = 0, valaVFt = 0;
        float valIIqrs = 0, valIIt = 0;
        String[] str;
        String str1;
        ArrayList<CalculetedObject> aftercalculetedObject = new ArrayList<CalculetedObject>();
	
	/*
	 * 
	leadI = 0;
	leadaVF = 5;
	iLeadII = 1;
	 */
        leadI = 0;
        leadaVF = 5;
        iLeadII = 1;
        for (int p = 0; p < AnalysisObjectConstant.TOTAL_LEADS; p++) {
            aftercalculetedObject.add(new CalculetedObject(0, 0, 0, 0, 0, 0, 0, 0, 0));
        }
        iValII = (tanaDetails[iLeadII].getPapos() + tanaDetails[iLeadII].getPaneg()) * 1000;
        valaVFp = (tanaDetails[leadaVF].getPapos() + tanaDetails[leadaVF].getPaneg()) * 1000;
        valIp = (tanaDetails[leadI].getPapos() + tanaDetails[leadI].getPaneg()) * 1000;

        if (valaVFp == 0 && valIp == 0) {
            tanaDetails[0].setPok(false);
            tanaDetails[5].setPok(false);
        } else {
            tanaDetails[0].setPok(true);
            tanaDetails[5].setPok(true);
            if (valaVFp == 0 && valIp != 0) {
                if (valIp > iValII)            // If lead I is > lead II value, then can't calculate.
                    valaVFp = 0;
                else valaVFp = Math.sqrt((iValII * iValII) - (valIp * valIp));
            }
            if (valIp == 0 && valaVFp != 0) {
                if (valaVFp > iValII)            // If lead aVF is > lead II value, then can't calculate.
                    valIp = 0;
                else valIp = Math.sqrt((iValII * iValII) - (valaVFp * valaVFp));
            }
        }
        //valaVFp = (tanaDetails[leadaVF].pok) ? /*(short int)*/(tanaDetails[leadaVF].papos + tanaDetails[leadaVF].paneg) * 1000 : 0;
        //MessageBox(NULL,str,"value",MB_OK);
        //return(0);
        //valIp = (tanaDetails[leadI].pok) ? /*(short int)*/(tanaDetails[leadI].papos + tanaDetails[leadI].paneg) * 1000 : sqrt((iValII * iValII) - (valaVFp * valaVFp));
        //valIp = (0)? /*(short int)*/(tanaDetails[leadI].papos + tanaDetails[leadI].paneg) * 1000 : sqrt((iValII * iValII) - (valaVFp * valaVFp));
        //0
        //aftercalculetedObject[leadI]=moduleexportsInterpretation1.anaaxisval( leadI, valIqrs, valIt);
        aftercalculetedObject.set(leadI, anaaxisval(leadI, valIqrs, valIt));

        //5
        //aftercalculetedObject[leadaVF]=moduleexportsInterpretation1.anaaxisval( leadaVF, valaVFqrs, valaVFt);
        aftercalculetedObject.set(leadaVF, anaaxisval(leadaVF, valaVFqrs, valaVFt));

        //Code added by kiran on 23\10\02 to find value of Taxis in case when
        //valIt or valaVFt is zero.

        //	aftercalculetedObject[iLeadII]=moduleexportsInterpretation1.anaaxisval(iLeadII,valIIqrs,valIIt);
        aftercalculetedObject.set(iLeadII, anaaxisval(iLeadII, valIIqrs, valIIt));

        if (valIt == 0 && valaVFt == 0) {
            //tanaDetails[0].tok = tanaDetails[5].tok = false;
            tanaDetails[0].setTok(false);
            tanaDetails[5].setTok(false);

        } else {
            //tanaDetails[0].tok = tanaDetails[5].tok = true;
            tanaDetails[0].setTok(true);
            tanaDetails[5].setTok(true);
            if (valaVFt == 0 && valIt != 0) {
                if (valIt > iValII)            // If lead I is > lead II value, then can't calculate.
                    valaVFt = 0;
                else valaVFt = Math.sqrt((iValII * iValII) - (valIt * valIt));
            }
            if (valIt == 0 && valaVFt != 0) {
                if (valaVFp > iValII)            // If lead aVF is > lead II value, then can't calculate.
                    valIp = 0;
                else valIp = Math.sqrt((iValII * iValII) - (valaVFp * valaVFp));
            }

        }
        //end
        //Log.d("Log :: ","valIpvalIpvalIpvalIpvalIpvalIpvalIp::::::::: "+aftercalculetedObject.get(leadI).getValqrs() +"hhhhhh    "+aftercalculetedObject.get(leadaVF).getValqrs());
        uAnaObject.setPaxis(anaaxiscal(valIp, valaVFp));
        //Log.d("Log :: ","anaaxiscal( valIp, valaVFp)::"+valIp);
        uAnaObject.setQaxis(anaaxiscal(aftercalculetedObject.get(leadI).getValqrs(), aftercalculetedObject.get(leadaVF).getValqrs()));
        uAnaObject.setTaxis(anaaxiscal(aftercalculetedObject.get(leadI).getValt(), aftercalculetedObject.get(leadaVF).getValt()));
        if (false) {
            Log.d("Log :: ", "\nPaxis= " + uAnaObject.getPaxis() + ", Qaxis=" + uAnaObject.getQaxis() + ", Taxis=" + uAnaObject.getTaxis() + "\n");
        }
        //	fprintf( fp_ana,"Interpretation1 Paxis= %d, Qaxis=%d, Taxis=%d\n", uanaObject.paxis, uanaObject.qaxis, uanaObject.taxis, deb4, deb5);

        //	poAxis->SetPAxis(short int(uanaObject.paxis));
        //	poAxis->SetQAxis(short int(uanaObject.qaxis));
        //	poAxis->SetTAxis(short int(uanaObject.taxis));
        Log.d("Log :: ", "\nPaxis= " + uAnaObject.getPaxis() + ", Qaxis=" + uAnaObject.getQaxis() + ", Taxis=" + uAnaObject.getTaxis() + "\n");

        //return true;
//	}
    }

    //done.......................................
    public CalculetedObject anaaxisval(int lead, double valqrs, double valt) {
        int i = 0;
        double imax = 0, ptqon = 0, ptj = 0, ptst = 0, pttend = 0, valmin = 0, valmax = 0;

        imax = tanaDetails[lead].getSpt() + tanaDetails[lead].getLen();
        ptqon = ptj = ptst = pttend = -1;
        for (i = Math.round(tanaDetails[lead].getSpt()); i < imax; i++) {
            //Log.d("Log :: ","In anaaxisval  tana["+lead+"].pts["+i+"] ="+tanaDetails[lead].pts[i]+"");

            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.QON) {
                ptqon = i;
            }
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.J) {
                ptj = i;
            }
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.ST) {
                ptst = i;
            }
            if (tanaDetails[lead].getPts().get(i) == AnalysisObjectConstant.TEND) {
                pttend = i;
            }
        }
        if (ptqon >= 0 && ptj >= 0) {
            valmin = valmax = traceList[lead].getArr().get((int) ptqon);
            for (i = (int) (ptqon + 1); i <= ptj; i++) {
                if (valmin > traceList[lead].getArr().get(i)) {
                    valmin = traceList[lead].getArr().get(i);
                }
                if (valmax < traceList[lead].getArr().get(i)) {
                    valmax = traceList[lead].getArr().get(i);
                }
            }
            valqrs = (valmax - traceList[lead].getArr().get((int) ptqon)) - (traceList[lead].getArr().get((int) ptqon) - valmin);
            //Log.d("Log :: ","valqrsvalqrsvalqrs::: "+valqrs);
        } else {
            valqrs = 0;
        }

        if (ptst >= 0 && pttend >= 0) {
            valmin = valmax = traceList[lead].getArr().get((int) pttend);
            for (i = (int) ptst; i < pttend; i++) {
                if (valmin > traceList[lead].getArr().get(i)) {
                    valmin = traceList[lead].getArr().get(i);
                }
                if (valmax < traceList[lead].getArr().get(i)) {
                    valmax = traceList[lead].getArr().get(i);
                }
            }
            valt = (valmax - traceList[lead].getArr().get((int) pttend)) - (traceList[lead].getArr().get((int) pttend) - valmin);
        } else {
            valt = 0;
        }
        return new CalculetedObject(imax, ptqon, ptj, ptst, pttend, valmin, valmax, valt, valqrs);
    }

    public double anaaxiscal(double valI, double valaVF) {

        double dia, ang;

        if (valaVF == 0 && valI >= 0) {
            return (0);
        }
        if (valaVF == 0 && valI < 0) {
            return (180);
        }
        if (valI == 0 && valaVF > 0) {
            return (90);
        }
        if (valI == 0 && valaVF < 0) {
            return (-90);
        }
        dia = Math.sqrt((valI * valI) + (valaVF * valaVF));


        if (valI > 0 && valaVF > 0) {
            ang = Math.asin(valaVF / dia);
        } else if (valI < 0 && valaVF > 0) {
            ang = Math.asin(valI * -1.0 / dia) + (3.14 / 2.0); //M_PI
        } else if (valI < 0 && valaVF < 0) {
            ang = (Math.asin((valI * -1.0 / dia) * -1.0) * -1.0) - (3.14 / 2.0); //M_PI
        } else if (valI > 0 && valaVF < 0) {
            ang = Math.asin(valaVF * -1.0 / dia) * -1.0;
        } else {
            ang = 0.0;
        }

        return ((ang * 180.0 / 3.14)); //M_PI
    }

    public void upuana() {
        if (heartRateCount > 0) {
            uAnaObject.setHr( (double) heartRate / heartRateCount);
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
        if (qtCount > 0) {//Log.d("Log :: ","qt:::"+qt);
            uAnaObject.setQt((double) (qtInterval / qtCount));
        }
        if (qtcCount > 0) {
            //Log.d("Log :: ","qtc:::"+qtc);
            uAnaObject.setQtc((qtcInterval / qtcCount));
        }
    }
}