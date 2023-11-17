package com.artem.artemecgdevice.helper.interpretation;


import android.util.Log;

import java.text.DecimalFormat;
import java.util.ArrayList;


public class Interpretation1 {
    //double pr1,qt1,qtc1;
    float pd, pr, qt, qrs, rr;

    Double qtc;
    double intercommonhret;
    int ptq, ptj, ptst, pttend;
    int pdcnt, prcnt, hrat, hratcnt, rrcnt, qrscnt;
    int qtcnt, qtccnt;
    ArrayList<Integer> tf1 = new ArrayList<Integer>();
    ArrayList<Integer> tv1 = new ArrayList<Integer>();
    ArrayList<Integer> tv2 = new ArrayList<Integer>();
    ArrayList<Float> poGlobIntervals = new ArrayList<Float>();
    ArrayList<Integer> poGlobDurations = new ArrayList<Integer>();
    ArrayList<Tana> tanaDetails = new ArrayList<Tana>();
    Uanar uanaObject;
    Trace[] traceDetails;
    ArrayList<Trace> traceList = new ArrayList<Trace>();
    ArrayList<Integer> pts = new ArrayList<Integer>();
    DecimalFormat decim = new DecimalFormat("0.00");
    boolean giLog = false;
    ArrayList<Float> Res = new ArrayList<Float>();

    public void InitializeAnalysis(double commonhret) {
        intercommonhret = commonhret;

        int i, j, anapage = 0;
        for (i = 0; i < AnalysisObjectConstant.MAXTRACE; i++) // todo not found
        {
            Tana tanaObject = new Tana(new ArrayList<Integer>(), false, false, false, 0, 0, 0f, 0f,
                    0f, 0f, -1, -1, 0, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f,
                    0f, 0f, 0f, 0.0);
            Trace traceObject = new Trace("", 0, 0, 0, 0,
                    new ArrayList<Integer>(), 0, 0, 0);
            for (j = 0; j < AnalysisObjectConstant.TRACEWID; j++)
                tanaObject.getPts().add(-1);
            tanaDetails.add(tanaObject);
            traceList.add(traceObject);
        }
        if (giLog) {

        }
        uanaObject = new Uanar(0, 0, 0, 0, 0f, 0f, 0d, 0d, 0f, 0f, 0, 0f, 0f, 0f, new ArrayList<Float>());
        pd = pr = qt = rr = qrs = 0f;
        qtc = 0d;
        pdcnt = prcnt = 0;
        hrat = hratcnt = rrcnt = qrscnt = qtcnt = qtccnt = 0;
    }

    public void SendClassPointers(float poInterval, Integer poDuration, int iLeadIndex) {
        poGlobIntervals.add(iLeadIndex, poInterval);
        poGlobDurations.add(iLeadIndex, poDuration);
    }

    public void FillInputData(EcgsLeadData[] siRawData, ArrayList<Double> siAnalysisPoints, float siPostJpoint, float iAge) {
        giLog = false;
        for (int i = 0; i < AnalysisObjectConstant.MAXTRACE; i++) {
            for (int j = 0; j < AnalysisObjectConstant.TRACEWID; j++) {
                traceList.get(i).getArr().add(siRawData[j].getvalueByLeadname(i + 1));
                if (giLog) {
                    //Log.d(AppLog.appLogTag,"siAnalysisPoints[j]"+ siAnalysisPoints.get(j));
                }
                if (siAnalysisPoints.get(j) == AnalysisObjectConstant.POINT_Q) {
                    tanaDetails.get(i).getPts().set(j, AnalysisObjectConstant.QON);
                    if (giLog) {

                    }
                    // AnnotationBuffer[i][j] = 5;
                } else if (siAnalysisPoints.get(j) == AnalysisObjectConstant.POINT_J) {
                    tanaDetails.get(i).getPts().set(j, AnalysisObjectConstant.J);
                    if (giLog) {

                    }
                    //ekta to ask
                    float iIndex = j + (siPostJpoint + 1) * 10 * AnalysisObjectConstant.TEAK_PER_SECOND / 1000;
                    if (iIndex < AnalysisObjectConstant.TRACEWID) {
                        tanaDetails.get(i).getPts().set((int) iIndex, AnalysisObjectConstant.ST);

                        if (giLog) {

                        }
                    }
                    // AnnotationBuffer[i][j] = 10;
                    // AnnotationBuffer[i][iIndex] = 15;
                }
                // TRACE("\nRaw data interpret[%d][%d]=%d\n",i,j,trace[i].arr[j]);

            }
            // traceList.push(traceObject);
        }
        // uanaObject.age = iAge;
        uanaObject.setAge(iAge);
    }

    /////////////////////////////////////done...............
    public InterpretationResult analyse(Axis poAxis) {
        giLog = false;
        //	anaP(0);
        /* anaP(1);
		 anaT(1);
		anaparam(1);
		 upuana(1);*/
        for (int i = 0; i < AnalysisObjectConstant.MAXTRACE; i++) {
            anaP(i);
            anaT(i);
            anaparam(i);
            upuana(i);
        }

        // EDSTrace3("analyse\n",0,0,0,0,0);
        if (giLog) {
            // Log.d(AppLog.appLogTag,"analyse 0,0,0,0,0");

        }
        anaaxis(poAxis);

        return
                new InterpretationResult(
                        new DecimalFormat("####").format(tanaDetails.get(1).getHrat()),
                        Double.valueOf(Double.parseDouble(decim.format(uanaObject.getPr()))).toString(),
                        Double.valueOf(Double.parseDouble(decim.format(tanaDetails.get(1).getSt()))).toString(),
                        Double.valueOf(Double.parseDouble(decim.format(tanaDetails.get(1).getRr()))).toString(),
                        Double.valueOf(Double.parseDouble(decim.format(uanaObject.getQt()))).toString(),
                        Double.valueOf(Double.parseDouble(decim.format(uanaObject.getQtc()))).toString(),
                        Double.valueOf(Double.parseDouble(decim.format(tanaDetails.get(1).getQrs()))).toString(),
                        Double.valueOf(Double.parseDouble(decim.format(uanaObject.getPaxis()))).toString(),
                        Double.valueOf(Double.parseDouble(decim.format(uanaObject.getQaxis()))).toString(),
                        Double.valueOf(Double.parseDouble(decim.format(uanaObject.getTaxis()))).toString()
                );

    }

    public void anaP(int lead) {
        int i = 0, j = 0, jmin = 0, prevq = 0;
        boolean done = false;
        giLog = false;
        /*
         * Assumed that P is always uniphasic. First bulge before QON,
         * satisfying height/width criteria for P wave, is identified as P wave.
         */
        if (giLog) {

        }
        for (i = 0; i < AnalysisObjectConstant.TRACEWID; i++) {
            // tv1[i] = 0;
            tv1.add(0);
        }
        for (i = AnalysisObjectConstant.PSTICK; i < AnalysisObjectConstant.TRACEWID; i++) {
            tv1.set(i, (traceList.get(lead).getArr().get(i) - traceList.get(lead).getArr().get(i - AnalysisObjectConstant.PSTICK)));
            if (giLog) {

            }
        }
        for (prevq = -1, i = 0; i < AnalysisObjectConstant.TRACEWID; i++) {
            if (tanaDetails.get(lead).getPts().get(i) == AnalysisObjectConstant.QON && prevq >= 0) {
                jmin = prevq + 84; /* 42 is @350ms */
                if (giLog) {

                }
                for (done = false, j = i; !done && j > jmin; j--) {
                    if (tv1.get(j) > AnalysisObjectConstant.PSLOPE && tv1.get(j - 1) > AnalysisObjectConstant.PSLOPE) { // upright
                        done = isP(lead, j, jmin, true); //true indicates
                        // +ve slope
                        if (giLog) {

                        }
                    } else if (tv1.get(j) < (-1 * AnalysisObjectConstant.PSLOPE) && tv1.get(j - 1) < (-1 * AnalysisObjectConstant.PSLOPE)) {
                        done = isP(lead, j, jmin, false); //false indicates -ve slope
                        if (giLog) {

                        }
                    } else {
                    }
                }
            }
            if (tanaDetails.get(lead).getPts().get(i) == AnalysisObjectConstant.QON) {
                prevq = i;
                if (giLog) {
                    // Log.d(AppLog.appLogTag,"\nQON  tana["+lead+"].pts["+i+"] = "+i+"");
                }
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
                if (tv1.get(k) < (-1 * AnalysisObjectConstant.PSLOPE) && tv1.get(k - 1) < (-1 * AnalysisObjectConstant.PSLOPE)) {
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
                    if (tv1.get(k - l) < (-1 * AnalysisObjectConstant.PSLOPE)) {
                        done = false;
                    }
                }
                if (done) {
                    /* Find high point on sticks at j & k */
                    for (endpt = j, l = 1; l <= AnalysisObjectConstant.PSTICK; l++)
                        if (traceList.get(lead).getArr().get(endpt) <= traceList.get(lead).getArr().get(j - l)) {
                            endpt = j - l;
                        } else {
                        }
                    for (stpt = k, l = 1; l <= AnalysisObjectConstant.PSTICK; l++)

                        if (traceList.get(lead).getArr().get(stpt) < traceList.get(lead).getArr().get(k - l)) {
                            stpt = k - l;
                        } else {
                        }
                    /* Find lowest peak between stpt & endpt */
                    for (peakpt = stpt, l = stpt + 1; l <= endpt; l++)
                        if (traceList.get(lead).getArr().get(l) < traceList.get(lead).getArr().get(peakpt)) {
                            peakpt = l;
                        } else {
                        }
                    side1 = traceList.get(lead).getArr().get(stpt) - traceList.get(lead).getArr().get(peakpt);
                    side2 = traceList.get(lead).getArr().get(endpt) - traceList.get(lead).getArr().get(peakpt);

                    if ((endpt - stpt) > AnalysisObjectConstant.PWIDMIN &&
                            (endpt - stpt) < AnalysisObjectConstant.PWIDMAX &&
                            side1 > AnalysisObjectConstant.PHITMIN &&
                            side2 > AnalysisObjectConstant.PHITMIN) {
                        tanaDetails.get(lead).getPts().set(stpt, AnalysisObjectConstant.PON);
                        tanaDetails.get(lead).getPts().set(peakpt, AnalysisObjectConstant.PPEAK);
                        if (tanaDetails.get(lead).getPts().get(endpt) != AnalysisObjectConstant.QON) {
                            tanaDetails.get(lead).getPts().set(endpt, AnalysisObjectConstant.PEND);
                        } else {
                            tanaDetails.get(lead).getPts().set(endpt - 1, AnalysisObjectConstant.PEND);
                        }
                        return (true);
                    }
                }
            }
            return (true);
        } else {
            if (giLog) {
                Log.d(AppLog.appLogTag, "done=" + done + "  k=" + k + "  j=" + j + " jmin=" + jmin + "");
            }
            /* Find opposite side of bulge */
            for (done = false, k = j; !done && k >= jmin; k--) {
                if (tv1.get(k) > AnalysisObjectConstant.PSLOPE
                        && tv1.get(k - 1) > AnalysisObjectConstant.PSLOPE) {
                    done = true;
                } else {
                }
            }
            if (!done) {
                return (false);
            }
            for (k++; k >= jmin; k--) {
                /*
                 * Find start of bulge by looking at PSTICKL consecutive sticks
                 * (@10 sticks)
                 */
                for (done = true, l = 0; done == true && l < AnalysisObjectConstant.PSTICKL; l++) {
                    //if (tv1[k - l] > moduleexportsInterpretation1.constant.PSLOPE)
                    if (tv1.get(k - l) > AnalysisObjectConstant.PSLOPE) {
                        done = false;
                    }
                }
                if (done) {
                    /* Find low point on sticks at j & k */
                    for (endpt = j, l = 1; l <= AnalysisObjectConstant.PSTICK; l++) {
                        if (traceList.get(lead).getArr().get(endpt) >= traceList.get(lead).getArr().get(j - l)) {
                            endpt = j - l;
                        } else {
                        }
                    }
                    for (stpt = k, l = 1; l <= AnalysisObjectConstant.PSTICK; l++) {
                        //if (traceList[lead].arr[stpt] > traceList[lead].arr[k- l])
                        if (traceList.get(lead).getArr().get(stpt) > traceList.get(lead).getArr().get(k - l)) {
                            stpt = k - l;
                            if (giLog) {
                                Log.d(AppLog.appLogTag, "stpt=" + stpt + "  k=" + k + "  l=" + l + "");
                            }
                        } else {
                        }
                    }
                    /* Find highest peak between stpt & endpt */
                    for (peakpt = stpt, l = stpt + 1; l <= endpt; l++) {
                        if (traceList.get(lead).getArr().get(l) > traceList.get(lead).getArr().get(peakpt)) {
                            peakpt = l;
                        } else {
                        }
                    }
                    side1 = traceList.get(lead).getArr().get(peakpt) - traceList.get(lead).getArr().get(stpt);
                    side2 = traceList.get(lead).getArr().get(peakpt) - traceList.get(lead).getArr().get(endpt);
                    if ((endpt - stpt) > AnalysisObjectConstant.PWIDMIN &&
                            (endpt - stpt) < AnalysisObjectConstant.PWIDMAX &&
                            side1 > AnalysisObjectConstant.PHITMIN &&
                            side2 > AnalysisObjectConstant.PHITMIN) {

                        tanaDetails.get(lead).getPts().set(stpt, AnalysisObjectConstant.PON);
                        tanaDetails.get(lead).getPts().set(peakpt, AnalysisObjectConstant.PPEAK);

                        // AnnotationBuffer[lead][stpt] = -5;
                        // AnnotationBuffer[lead][peakpt] = -10;

                        if (tanaDetails.get(lead).getPts().get(endpt) != AnalysisObjectConstant.QON) {
                            tanaDetails.get(lead).getPts().set(endpt, AnalysisObjectConstant.PEND);
                            // AnnotationBuffer[lead][endpt] = -15;
                        } else {
                            tanaDetails.get(lead).getPts().set(endpt - 1, AnalysisObjectConstant.PEND);
                            // AnnotationBuffer[lead][endpt-1] = -15;
                        }
                        return (true);
                    }
                }
            }
            return (false);
        }
        //ekta to ask
        //return (false);

    }

    //done.....................................
    public void anaT(int lead) {
        giLog = false;
        int i;
			/* Assumed that T is always present after QRS.
			   Sometimes it is iso-electric, hence undetectable.
			   It could be Upright, Inverted, BiphasicUpDn or BiphasicDnUp.
			*/

        for (i = 0; i < AnalysisObjectConstant.TRACEWID; i++) {
            //tv1[i] = 0;
            tv1.set(i, 0);
        }
        for (i = AnalysisObjectConstant.TSTICK; i < AnalysisObjectConstant.TRACEWID; i++) {
            tv1.set(i, traceList.get(lead).getArr().get(i) - traceList.get(lead).getArr().get(i - AnalysisObjectConstant.TSTICK));
            if (giLog) {
                //Log.d(AppLog.appLogTag,"\n\nIn Ana_T tv1["+tv1[i]+"]="+i+"");
                Log.d(AppLog.appLogTag, "\n\nIn Ana_T tv1[" + tv1.get(i) + "]=" + i + "");
            }
        }
        for (i = 0; i < AnalysisObjectConstant.TRACEWID; i++) {
            if (tanaDetails.get(lead).getPts().get(i) == AnalysisObjectConstant.ST) {
                isT(lead, i);
            }
        }

    }

    //done.......................
    public boolean anaparam(int lead) {
        giLog = false;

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
	/*	int pos1, pos2, pos3;
		float val2;
		float val1;
		int vmin;
		int vmax;
		float val;
		int lenp1, lenp2;
		double dval1, dval2;

		double pval;
		double tval;
		int qpeak;
		int speak;
		int ppeakat, npeakat, rscross; // added.
		int qrcross;
		int ppeak;
		int npeak;
		float center;
		int off;
		float vall;
		float valst;*/
        tval = vall = 0;
        pval = 0;
        valst = 0;


        ptq = ptj = ptst = -1;

        lenp1 = lenp2 = -1;
        /* 2nd QRS is considered for analysis. Locate it */

        for (qcnt = 0, i = 0; qcnt < 3 && i < AnalysisObjectConstant.TRACEWID; i++) {
            // if( tanaDetails[lead].pts[i] ==
            // moduleexportsInterpretation1.constant.QON)
            if (tanaDetails.get(lead).getPts().get(i) == AnalysisObjectConstant.QON) {
                qons[qcnt] = i;
                qcnt++;
            }
        }

        if (qcnt < 2) {


            return false;
        } else // till the end of the function.
        {

            /* Find HRAT, RR, QRS, ST etc. */
            val = (qons[qcnt - 1] - qons[0]) / (qcnt - 1);
            // tanaDetails[lead].hrat = ((60000.0 / (val * 8.25))*2);
            Log.d(AppLog.appLogTag, "hrat:-" + ((60000.0 / (val * 8.25)) * 2));

            tanaDetails.get(lead).setHrat(intercommonhret);
            // if(tanaDetails[lead].hrat > 0)
            if (tanaDetails.get(lead).getHrat() > 0) {
                hratcnt++;
                if (giLog) {
                    // console.log("hrat:-"+hrat);
                    Log.d(AppLog.appLogTag, "hrat:-" + hrat);
                }
                // hrat += parseInt(tanaDetails[lead].hrat);
                hrat += tanaDetails.get(lead).getHrat();
            }
            // tanaDetails[lead].rr = val * 1000.0 /
            // moduleexportsInterpretation1.constant.TICKPERSEC;// todo not
            // found in file
            tanaDetails.get(lead).setRr(val * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
            // if(tanaDetails[lead].rr > 0)
            if (tanaDetails.get(lead).getRr() > 0) {
                rrcnt++;
                // rr += tanaDetails[lead].rr;
                rr += tanaDetails.get(lead).getRr();
            }

            // TRACE("lead=%d qcnt=%d ",lead,qcnt);
            // console.log("lead="+lead+" qcnt="+qcnt);
            if (giLog) {
                // console.log("\nlead='"+lead+"' qcnt='"+qcnt+"'");
                Log.d(AppLog.appLogTag, "\nlead='" + lead + "' qcnt='" + qcnt + "'");
            }
            ptq = qons[1];
            jmax = (qcnt > 2) ? qons[2] : AnalysisObjectConstant.TRACEWID;

            for (j = qons[1]; j < jmax; j++) {
                //Log.d(AppLog.appLogTag,"lead con gaurav ::::::Cons.J::"+ (tanaDetails.get(lead).getPts().get(j)==AnalysisObjectConstant.ST));
                if (tanaDetails.get(lead).getPts().get(j).equals(AnalysisObjectConstant.J)) {
                    tanaDetails.get(lead).setQrs((j - qons[1]) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                    qrscnt++;
                    qrs += tanaDetails.get(lead).getQrs();
                    ptj = j;
                    tanaDetails.get(lead).setQrsok(true);
                } else {
                }
                if (giLog) {
                    //	Log.d(AppLog.appLogTag,"lead con gaurav ::::::ST::"+ (tanaDetails.get(lead).getPts().get(j).equals(AnalysisObjectConstant.ST)));
                }
                if (tanaDetails.get(lead).getPts().get(j).equals(AnalysisObjectConstant.ST)) // todo
                {
                    if (giLog) {
                        Log.d(AppLog.appLogTag, "tan[" + lead + "].pts[" + j + "] == " + AnalysisObjectConstant.ST + "=" + j);
                    }
                    ptst = j;
                } else {
                }
            }

            /* Finding vat , qa, ra, sa, qd, sd */
            // ppeak = npeak = traceList[lead].arr[ptq];
            ppeak = npeak = traceList.get(lead).getArr().get(ptq); // QON(1)
            ppeakat = npeakat = ptq;
            //Log.d(AppLog.appLogTag,"ppeak::"+ppeak   +"    ppeakat::ptq::::   "+ptq);
            for (j = (int) (ptq + 1); j < ptj; j++) {
                // if( traceList[lead].arr[j] > ppeak)
                if (traceList.get(lead).getArr().get(j) > ppeak) {
                    // ppeak = traceList[lead].arr[j];
                    ppeak = traceList.get(lead).getArr().get(j);
                    ppeakat = j;
                }
                // if( traceList[lead].arr[j] < npeak)
                if (traceList.get(lead).getArr().get(j) < npeak) {
                    /* npeak = traceList[lead].arr[j]; */
                    npeak = traceList.get(lead).getArr().get(j);
                    npeakat = j;
                }
            }

            // if( ppeak > traceList[lead].arr[ptq] && ppeak >
            // traceList[lead].arr[ptj])
            if (ppeak > traceList.get(lead).getArr().get((int) ptq)
                    && ppeak > traceList.get(lead).getArr().get((int) ptj)) {
                // tanaDetails[lead].vat = (ppeakat-ptq) * 1000.0 /
                // moduleexportsInterpretation1.constant.TICKPERSEC;
                tanaDetails.get(lead).setVat((ppeakat - ptq) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                if (giLog) {
                    // console.log("Interpretation1 tana['"+lead+"'].vat= '"+tanaDetails[lead].vat+"'\n");
                    Log.d(AppLog.appLogTag, "Interpretation1 tana['" + lead
                            + "'].vat= '" + tanaDetails.get(lead).getVat()
                            + "'\n");
                }
                // fprintf(
                // fp_ana,"Interpretation1 tanaDetails[%d].vat= %.2f\n",
                // lead,tanaDetails[lead].vat, deb3, deb4, deb5);

                // poGlobIntervals[lead]->SetVatInterval(tanaDetails[lead].vat);
                // tanaDetails[lead].ra = (ppeak-traceList[lead].arr[ptq]) /
                // 819.2;
                tanaDetails.get(lead)
                        .setRa((ppeak - traceList.get(lead).getArr()
                                .get((int) ptq)) / 819.2);
                // qpeak = traceList[lead].arr[ptq];
                qpeak = traceList.get(lead).getArr().get((int) ptq);
                qrcross = Math.round(ptq);
                for (j = (int) (ptq + 1); j <= ppeakat; j++) {
                    // if( traceList[lead].arr[j] < qpeak)
                    if (traceList.get(lead).getArr().get(j) < qpeak) {
                        // qpeak = traceList[lead].arr[j];
                        qpeak = traceList.get(lead).getArr().get(j);
                        if (giLog) {
                            // consol.log("\nqpeak="+qpeak+" trace["+lead+"].arr["+j+"]="+traceList[lead].arr[j]+"");
                            Log.d(AppLog.appLogTag, "qpeak=" + qpeak + " trace["
                                    + lead + "].arr[" + j + "]="
                                    + traceList.get(lead).getArr().get(j) + "");
                        }

                    }
                    // if(traceList[lead].arr[j] < traceList[lead].arr[ptq])
                    if (traceList.get(lead).getArr().get(j) < traceList
                            .get(lead).getArr().get((int) ptq)) {
                        qrcross = j;
                        if (giLog) {
                            // consol.log("\nqrcross="+qrcross+" j="+j+" ");
                            //Log.d(AppLog.appLogTag,"qrcross=" + qrcross + " j="	+ j + " ");
                        }
                    }
                }
                //giLog=false;
                // speak = traceList[lead].arr[ptj];
                speak = traceList.get(lead).getArr().get((int) ptj);
                rscross = (int) ptj;
                for (j = (int) (ptj - 1); j >= ppeakat; j--) {
                    // if( traceList[lead].arr[j] < speak)
                    if (traceList.get(lead).getArr().get(j) < speak) {
                        // speak = traceList[lead].arr[j];
                        speak = traceList.get(lead).getArr().get(j);
                    }
                    // if( traceList[lead].arr[j] < traceList[lead].arr[ptq])
                    if (traceList.get(lead).getArr().get(j) < traceList
                            .get(lead).getArr().get((int) ptq)) {
                        rscross = j;
                        if (giLog) {
                            // console.log("\nrscross="+rscross+" j="+j+"");
                            //Log.d(AppLog.appLogTag,"\nrscross=" + rscross + " j="+ j + "");
                        }
                    }
                }
                //giLog=false;
                // if(tanaDetails[lead].qrsok)
                if (tanaDetails.get(lead).getQrsok()) {
                    /*
                     * tanaDetails[lead].qd = (qrcross-ptq) * 1000.0 /
                     * moduleexportsInterpretation1.constant.TICKPERSEC;
                     * tanaDetails[lead].sd = (ptj-rscross) * 1000.0 /
                     * moduleexportsInterpretation1.constant.TICKPERSEC;
                     * tanaDetails[lead].qa = (qpeak-traceList[lead].arr[ptq]) /
                     * 819.2;
                     */
                    tanaDetails.get(lead).setQd((qrcross - ptq) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                    tanaDetails.get(lead).setSd((ptj - rscross) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                    tanaDetails.get(lead).setQa((qpeak - traceList.get(lead).getArr().get(ptq)) / 819.2);
					/*Log.d(AppLog.appLogTag,"tanaDetails.get(lead).setQd::"+tanaDetails.get(lead).getQd());
					Log.d(AppLog.appLogTag,"tanaDetails.get(lead).setQd::"+tanaDetails.get(lead).getSd());
					Log.d(AppLog.appLogTag,"tanaDetails.get(lead).setQd::"+tanaDetails.get(lead).getQa());*/
                    if (ptj > rscross) {
                        // tanaDetails[lead].sa =
                        // (speak-traceList[lead].arr[qons[1]]) / 819.2;
                        tanaDetails.get(lead).setSa((speak - traceList.get(lead).getArr().get(qons[1])) / 819.2);
                        //	Log.d(AppLog.appLogTag,"tanaDetails.get(lead).setSa:::"+tanaDetails.get(lead).getSa());
                    } else {
                        // tanaDetails[lead].sa = 0;
                        tanaDetails.get(lead).setSa(0d);
                        //	Log.d(AppLog.appLogTag,"tanaDetails.get(lead).setSa:::"+tanaDetails.get(lead).getSa());
                    }
                } else {
                    /*
                     * tanaDetails[lead].qd = 0; tanaDetails[lead].qa = 0;
                     * tanaDetails[lead].sd = 0;
                     */

                    tanaDetails.get(lead).setQd(0d);
                    tanaDetails.get(lead).setQa(0d);
                    tanaDetails.get(lead).setSd(0d);
                }
                //	giLog=false;
            } else {
                // tanaDetails[lead].qd = tanaDetails[lead].vat = 0;
                tanaDetails.get(lead).setQd(0d);
                tanaDetails.get(lead).setVat(0d);
                if (ptj > 0) {
                    // tanaDetails[lead].sd = (ptj-ptq) * 1000.0 /
                    // moduleexportsInterpretation1.constant.TICKPERSEC;
                    tanaDetails.get(lead).setSd((ptj - ptq) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                    Log.d(AppLog.appLogTag, "tanaDetails.get(lead).setQd::" + tanaDetails.get(lead).getSd());

                } else {
                    // tanaDetails[lead].sd = 0;//later
                    tanaDetails.get(lead).setSd(0d);
                    Log.d(AppLog.appLogTag, "tanaDetails.get(lead).setQd::" + tanaDetails.get(lead).getSd());
                }
                /*
                 * tanaDetails[lead].qa = tanaDetails[lead].ra = 0;
                 * tanaDetails[lead].sa = (npeak-traceList[lead].arr[ptq]-npeak)
                 * / 819.2;
                 */

                tanaDetails.get(lead).setQa(0d);
                tanaDetails.get(lead).setRa(0d);
                tanaDetails.get(lead).setSa((npeak - traceList.get(lead).getArr().get((int) ptq)) / 819.2);
                //	Log.d(AppLog.appLogTag,"tanaDetails.get(lead).setQd::"+tanaDetails.get(lead).getSa());
            }
            /* Find Pa, Pd, PR etc. *///////////////////////////////////////////////////////////////////////////////////////////////////////////////////
            pos1 = pos2 = pos3 = -1;
            for (i = qons[0] + 1; i < qons[1]; i++) { // if(
                //Log.d(AppLog.appLogTag,"tanaDetails.get(lead).getPts() ("+i+")::"+tanaDetails.get(lead).getPts().get(i));
                if (tanaDetails.get(lead).getPts().get(i) == AnalysisObjectConstant.PON) // todo
                {
                    pos1 = i;
                }
                if (tanaDetails.get(lead).getPts().get(i) == AnalysisObjectConstant.PPEAK) // todo
                {
                    pos2 = i;
                }
                if (tanaDetails.get(lead).getPts().get(i) == AnalysisObjectConstant.PEND) // todo
                {
                    pos3 = i;
                }
            }
            //Log.d(AppLog.appLogTag,"pos1:::"+pos1+"  pos2  "+pos2+"   pos3  "+pos3 );
            if (pos1 >= 0) {
                // tanaDetails[lead].pok = true;
                tanaDetails.get(lead).setPok(true);
                lenp1 = pos1;
                // val = (traceList[lead].arr[pos2]-traceList[lead].arr[pos1]);
                val = traceList.get(lead).getArr().get(pos2)
                        - traceList.get(lead).getArr().get(pos1);
                // val += (traceList[lead].arr[pos2]-traceList[lead].arr[pos3]);
                val += (traceList.get(lead).getArr().get(pos2) - traceList
                        .get(lead).getArr().get(pos3));
                pval = (float) (val / 2.0 / 820.0);
                //Log.d(AppLog.appLogTag,"PVAL::::::::::::::Gaurav::::::::: "+pval);
                if (pval >= 0) {
                    // tanaDetails[lead].papos = pval;
                    tanaDetails.get(lead).setPapos(pval);
                    // tanaDetails[lead].ptype =
                    // moduleexportsInterpretation1.constant.PUP; // todo not
                    // found in file
                    tanaDetails.get(lead).setPtype(AnalysisObjectConstant.PUP);
                } else {
                    // tanaDetails[lead].paneg = pval;
                    tanaDetails.get(lead).setPaneg(pval);
                    // tanaDetails[lead].ptype =
                    // moduleexportsInterpretation1.constant.PINV; // todo not
                    // found in file
                    tanaDetails.get(lead).setPtype(AnalysisObjectConstant.PINV);
                }

                // pd += (pos3-pos1) * 1000.0 /
                // moduleexportsInterpretation1.constant.TICKPERSEC;
                pd += (pos3 - pos1) * 1000.0
                        / AnalysisObjectConstant.TICKPERSEC;
                // pr += (i-pos1) * 1000.0 /
                // moduleexportsInterpretation1.constant.TICKPERSEC;
                tanaDetails.get(lead).setPr((float) ((i - pos1) * 1000.0 / AnalysisObjectConstant.TICKPERSEC));
                pr += (i - pos1) * 1000.0 / AnalysisObjectConstant.TICKPERSEC;
                if (giLog) {
                    // console.log("\n pd = "+pd+" pr = "+pr+" pos3 ="+pos3+" pos1="+pos1+" i="+i+" pdcnt="+pdcnt+" prcnt="+prcnt+"");
                    Log.d(AppLog.appLogTag, "\n gaurav pd = " + pd + " pr = " + pr
                            + " pos3 =" + pos3 + " pos1=" + pos1 + " i=" + i
                            + " pdcnt=" + pdcnt + " prcnt=" + prcnt + "QRS:" + qrs);
                }
                pdcnt++;
                prcnt++;

            }
            /* Find T, TType, QT, QTc etc. */
            // jmax = (qcnt > 2) ? qons[2] :
            // moduleexportsInterpretation1.constant.TRACEWID;
            jmax = (qcnt > 2) ? qons[2] : AnalysisObjectConstant.TRACEWID;
            pos1 = pos2 = -1;
            //giLog=true;
            //Log.d(AppLog.appLogTag,"jmax??????"+jmax);
            for (j = qons[1]; j < jmax; j++) {
                // if( tanaDetails[lead].pts[j] ==
                // moduleexportsInterpretation1.constant.ST)
                if (tanaDetails.get(lead).getPts().get(j) == AnalysisObjectConstant.ST) {
                    pos1 = j;
                    if (giLog) {
                        // console.log("\n pos1="+pos1+" j="+j+"");
                        Log.d(AppLog.appLogTag, "\n pos1=" + pos1 + " j=" + j + "");
                    }
                }
                // if( tanaDetails[lead].pts[j] ==
                // moduleexportsInterpretation1.constant.TEND)
                if (tanaDetails.get(lead).getPts().get(j) == AnalysisObjectConstant.TEND) {
                    pos2 = j;
                    if (giLog) {
                        // console.log("\n pos2="+pos2+" j="+j+" ");
                        Log.d(AppLog.appLogTag, "\n pos2=" + pos2 + " j=" + j + " ");
                    }

                }
            }
            //Log.d(AppLog.appLogTag,"pos1?????????????????????????"+pos2);
            if (pos1 >= 0 && pos2 >= 0) {
                // tanaDetails[lead].tok = true;
                tanaDetails.get(lead).setTok(true);
                lenp2 = pos2;
                vmin = vmax = traceList.get(lead).getArr().get(pos1);
                for (j = pos1 + 1; j <= pos2; j++) {
                    // if( traceList[lead].arr[j] < vmin)
                    if (traceList.get(lead).getArr().get(j) < vmin) {
                        // vmin = traceList[lead].arr[j];
                        vmin = traceList.get(lead).getArr().get(j);
                        if (giLog) {
                            // console.log("\n vmin='"+vmin+"' trace["+lead+"].arr["+j+"]= "+traceList[lead].arr[j]+"");
                            Log.d(AppLog.appLogTag, "\n vmin='" + vmin + "' trace["
                                    + lead + "].arr[" + j + "]= "
                                    + traceList.get(lead).getArr().get(j) + "");
                        }
                    }
                    // if( traceList[lead].arr[j] > vmax)
                    if (traceList.get(lead).getArr().get(j) > vmax) {
                        // vmax = traceList[lead].arr[j];
                        vmax = traceList.get(lead).getArr().get(j);
                        if (giLog) {
                            // console.log("\n vmax="+vmax+" trace["+lead+"].arr["+j+"]="+traceList[lead].arr[j]+" ");
                            System.out
                                    .println("\n vmax="
                                            + vmax
                                            + " trace["
                                            + lead
                                            + "].arr["
                                            + j
                                            + "]="
                                            + traceList.get(lead).getArr()
                                            .get(j) + " ");
                        }
                    }
                }
                tval = (float) ((vmax - vmin) / 820.0);
                // tanaDetails[lead].qt = (pos2 - qons[1]) * 1000.0 /
                // moduleexportsInterpretation1.constant.TICKPERSEC;
                tanaDetails.get(lead).setQt(
                        (pos2 - qons[1]) * 1000.0
                                / AnalysisObjectConstant.TICKPERSEC);
                // qt += tanaDetails[lead].qt;
                qt += tanaDetails.get(lead).getQt();
                qtcnt++;
                // dval1 = tanaDetails[lead].qt / 1000.0;
                // dval2 = tanaDetails[lead].rr / 1000.0;
                dval1 = tanaDetails.get(lead).getQt() / 1000.0;
                //Log.d(AppLog.appLogTag,"dval1dval1::"+dval1+"    tanaDetails.get(lead).getQt()::"+ tanaDetails.get(lead).getQt());
                dval2 = tanaDetails.get(lead).getRr() / 1000.0;
                if (dval2 > 0) {
                    // tanaDetails[lead].qtc = (dval1 / Math.sqrt( dval2)) *
                    // 1000.0;
                    tanaDetails.get(lead).setQtc((dval1 / Math.sqrt(dval2)) * 1000);

                    // qtc += tanaDetails[lead].qtc;
                    qtc += tanaDetails.get(lead).getQtc();
                    qtccnt++;
                }
                val = (vmax - vmin) * 2 / 10;
                if ((vmax - val) > traceList.get(lead).getArr().get(pos1)
                        && (vmax - val) > traceList.get(lead).getArr()
                        .get(pos2)
                        && (vmin + val) < traceList.get(lead).getArr()
                        .get(pos1)
                        && (vmin + val) < traceList.get(lead).getArr()
                        .get(pos2)) {
                    // tanaDetails[lead].ttype =
                    // moduleexportsInterpretation1.constant.TBI;
                    tanaDetails.get(lead).setTtype(AnalysisObjectConstant.TBI);
                    if ((vmax - val) > (vmin + val)) {
                        // tanaDetails[lead].tapos = tval;
                        tanaDetails.get(lead).setTapos(tval);
                    } else {
                        // tanaDetails[lead].taneg = -1*tval;
                        tanaDetails.get(lead).setTaneg(-1 * tval);
                    }
                    if (giLog) {
                        // to be cheacked ekta
                        // console.log("\n tana["+lead+"].tapos="+tanaDetails[lead]+"  tana["+tapos+"].taneg="+tanaDetails[lead].taneg+"");
                        Log.d(AppLog.appLogTag, "\n tana[" + lead + "].tapos=" + tanaDetails.get(lead).getTapos() + "  tana[ tapos ].taneg=" + tanaDetails.get(lead).getTaneg() + "");
                    }
                } else {
                    for (done = false, j = pos1 + 1; !done && j < pos2; j++) {
                        // val1 = traceList[lead].arr[j-1] -
                        // traceList[lead].arr[j-1-moduleexportsInterpretation1.constant.TSTICK];
                        val1 = traceList.get(lead).getArr().get(j - 1)
                                - traceList
                                .get(lead)
                                .getArr()
                                .get(j - 1
                                        - AnalysisObjectConstant.TSTICK);
                        // val2 = traceList[lead].arr[j] -
                        // traceList[lead].arr[j-moduleexportsInterpretation1.constant.TSTICK];
                        val2 = traceList.get(lead).getArr().get(j)
                                - traceList.get(lead).getArr()
                                .get(j - AnalysisObjectConstant.TSTICK);

						/*if (val1 > moduleexportsInterpretation1.constant.TSLOPMIN
								&& val2 > moduleexportsInterpretation1.constant.TSLOPMIN)
*/
                        if (val1 > AnalysisObjectConstant.TSLOPMIN
                                && val2 > AnalysisObjectConstant.TSLOPMIN) {
                            done = true;
                            //tanaDetails[lead].ttype = moduleexportsInterpretation1.constant.TUP;
                            tanaDetails.get(lead).setTtype(AnalysisObjectConstant.TUP);
                        } else if (val1 < (-1 * AnalysisObjectConstant.TSLOPMIN)
                                && val2 < (-1 * AnalysisObjectConstant.TSLOPMIN)) {
                            done = true;
                            //tanaDetails[lead].ttype = moduleexportsInterpretation1.constant.TINV;
                            tanaDetails.get(lead).setTtype(AnalysisObjectConstant.TINV);
                        } else {
                        }
                    }
                }
            }
            if (tanaDetails.get(lead).getTtype() == AnalysisObjectConstant.TUP) {
                //tanaDetails[lead].tapos = tval;
                tanaDetails.get(lead).setTapos(tval);
            } else if (tanaDetails.get(lead).getTtype() == AnalysisObjectConstant.TINV) {
                //tanaDetails[lead].taneg = -1 * tval;
                tanaDetails.get(lead).setTaneg(-1 * tval);
            }

            //tanaDetails[lead].len = (qons[qcnt - 1] - qons[0]) / (qcnt - 1);
            tanaDetails.get(lead).setLen((qons[qcnt - 1] - qons[0]) / (qcnt - 1));
            if (lenp1 >= 0) {
                //tanaDetails[lead].spt = lenp1 - 15;
                tanaDetails.get(lead).setSpt(lenp1 - 15);
            } else {
				/*tanaDetails[lead].spt = qons[1]
						- (tanaDetails[lead].len * 3 / 10);*/
                tanaDetails.get(lead).setSpt(qons[1] - tanaDetails.get(lead).getLen() * 3 / 10);
            }

            if (lenp2 >= 0
                    && (lenp2 - tanaDetails.get(lead).getSpt() + 10) > tanaDetails.get(lead).getLen()) {
                //	tanaDetails[lead].len = lenp2 - tanaDetails[lead].spt + 5;
                tanaDetails.get(lead).setLen(lenp2 - tanaDetails.get(lead).getSpt() + 5);
            }
            if ((tanaDetails.get(lead).getSpt() + tanaDetails.get(lead).getLen()) > AnalysisObjectConstant.TRACEWID) {
                //tanaDetails[lead].len = moduleexportsInterpretation1.constant.TRACEWID- tanaDetails[lead].spt;
                tanaDetails.get(lead).setLen(AnalysisObjectConstant.TRACEWID - tanaDetails.get(lead).getSpt());
            }

            // calculation of st(mm) & stslop(mv/s)

            if (tanaDetails.get(lead).getQrsok()) {
                //valst = traceList[lead].arr[ptst] - traceList[lead].arr[ptq];
                valst = traceList.get(lead).getArr().get((int) ptst) - traceList.get(lead).getArr().get((int) ptq);
                //	tanaDetails[lead].st = ((valst * 500) / 4096) / 10;
                tanaDetails.get(lead).setSt(((valst * 500) / 4096) / 10);
                // 100lL
				
			/*	if (tanaDetails[lead].st < -5 || tanaDetails[lead].st > 7)
					tanaDetails[lead].st = 0;
				*/
                if (tanaDetails.get(lead).getSt() < -5 || tanaDetails.get(lead).getSt() > 7)
                    //tanaDetails[lead].st = 0;
                    tanaDetails.get(lead).setSt(0);

                center = (ptj + 9);
                if (giLog) {
                    //	console.log("\ncenter=" + center + " ptj=" + ptj + "");
                    Log.d(AppLog.appLogTag, "\ncenter=" + center + " ptj=" + ptj + "");
                }
                off = (20 * AnalysisObjectConstant.TICKPERSEC / 1000) + 1; // 20MS
                if ((center + off) < AnalysisObjectConstant.TRACEWID
                        && (center - off) > 0) {
					/*vall = traceList[lead].arr[parseInt(center + off)]
							- traceList[lead].arr[parseInt(center - off)];*/

                    vall = traceList.get(lead).getArr().get((int) (center + off))
                            - traceList.get(lead).getArr().get((int) (center - off));

                    vall = vall * 1000 / 40;
                    //tanaDetails[lead].stslop = ((vall * 50) / 4096) / 10; // mV/s
                    // with
                    // 10x
                    tanaDetails.get(lead).setStslop(((vall * 50) / 4096) / 10);
                    if (giLog) {
						/*console.log("\ntana[" + lead + "].sts ="
								+ tanaDetails[lead].stslop + " ");*/
                        Log.d(AppLog.appLogTag, "\ntana[" + lead + "].sts ="
                                + tanaDetails.get(lead).getStslop() + " ");
                    }
                } else {
                }

            }


            return true;

        } // end of else loop

    }

    public void isT(int lead, int i) {
        giLog = false;
        int j = 0, k = 0;
        int jmin, jmax, slope, vmin, vmax;
        boolean done, gotit;
        jmin = i + AnalysisObjectConstant.TSEARCHL;   // todo not found in file
        jmax = i + AnalysisObjectConstant.TSEARCHR;    // todo not found in file
        //Log.d(AppLog.appLogTag,"Jmin???????"+jmin+" Jmax?????"+jmax);
		/*for( k = i; k < (moduleexportsInterpretation1.constant.TRACEWID-moduleexportsInterpretation1.constant.TSTICKL) && 
		 * tanaDetails[lead].pts[k] != moduleexportsInterpretation1.constant.PON && 
		     tanaDetails[lead].pts[k] != moduleexportsInterpretation1.constant.QON; k++)
			;*/
        for (k = i; k < (AnalysisObjectConstant.TRACEWID - AnalysisObjectConstant.TSTICKL) &&
                tanaDetails.get(lead).getPts().get(k) != AnalysisObjectConstant.PON &&
                tanaDetails.get(lead).getPts().get(k) != AnalysisObjectConstant.QON; k++)
            ;

        if (jmax > k) {
            jmax = k;
        }
        slope = 0;
        for (j = (int) jmin; j < jmax; j++) {
            //if( Math.abs(tv1[j]) > slope)
            if (Math.abs(tv1.get(j)) > slope) {
                slope = Math.abs(tv1.get(j));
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
                if (Math.abs(tv1.get(j + k)) > slope) {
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
            vmin = vmax = traceList.get(lead).getArr().get(i);
            for (k = i + 1; k <= j; k++) {
                if (traceList.get(lead).getArr().get(k) < vmin) {
                    vmin = traceList.get(lead).getArr().get(k);
                }
                if (traceList.get(lead).getArr().get(k) > vmax) {
                    vmax = traceList.get(lead).getArr().get(k);
                }
            }
            if ((j - i) > AnalysisObjectConstant.TWIDMIN &&
                    (j - i) < AnalysisObjectConstant.TWIDMAX &&
                    (vmax - vmin) > AnalysisObjectConstant.THITMIN) {
                tanaDetails.get(lead).getPts().set(j, AnalysisObjectConstant.TEND);
                pttend = j;
                //	AnnotationBuffer[lead][j] = 20;
            }
        }
    }

    //done...................
    public void anaaxis(Axis poAxis) {
        giLog = false;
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
//	if( !traceList[leadI].filled || !traceList[leadaVF].filled)
//	{
//		return(FALSE);
//	}
//	else
//	{
        //added by kiran on 22\10\02 to find AVF value using lead I
        //& II , when AVF is zero.
        for (int p = 0; p < AnalysisObjectConstant.TOTAL_LEADS; p++) {
            aftercalculetedObject.add(new CalculetedObject(0, 0, 0, 0, 0, 0, 0, 0, 0));
        }
        iValII = (tanaDetails.get(iLeadII).getPapos() + tanaDetails.get(iLeadII).getPaneg()) * 1000;
        valaVFp = (tanaDetails.get(leadaVF).getPapos() + tanaDetails.get(leadaVF).getPaneg()) * 1000;
        valIp = (tanaDetails.get(leadI).getPapos() + tanaDetails.get(leadI).getPaneg()) * 1000;

        if (valaVFp == 0 && valIp == 0) {
            tanaDetails.get(0).setPok(false);
            tanaDetails.get(5).setPok(false);
        } else {
            tanaDetails.get(0).setPok(true);
            tanaDetails.get(5).setPok(true);
            if (valaVFp == 0 && valIp != 0) {
                if (valIp > iValII)            // If lead I is > lead II value, then can't calculate.
                    valaVFp = 0;
                else
                    valaVFp = Math.sqrt((iValII * iValII) - (valIp * valIp));
            }
            if (valIp == 0 && valaVFp != 0) {
                if (valaVFp > iValII)            // If lead aVF is > lead II value, then can't calculate.
                    valIp = 0;
                else
                    valIp = Math.sqrt((iValII * iValII) - (valaVFp * valaVFp));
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
            tanaDetails.get(0).setTok(false);
            tanaDetails.get(5).setTok(false);

        } else {
            //tanaDetails[0].tok = tanaDetails[5].tok = true;
            tanaDetails.get(0).setTok(true);
            tanaDetails.get(5).setTok(true);
            if (valaVFt == 0 && valIt != 0) {
                if (valIt > iValII)            // If lead I is > lead II value, then can't calculate.
                    valaVFt = 0;
                else
                    valaVFt = Math.sqrt((iValII * iValII) - (valIt * valIt));
            }
            if (valIt == 0 && valaVFt != 0) {
                if (valaVFp > iValII)            // If lead aVF is > lead II value, then can't calculate.
                    valIp = 0;
                else
                    valIp = Math.sqrt((iValII * iValII) - (valaVFp * valaVFp));
            }

        }
        //end
        //Log.d(AppLog.appLogTag,"valIpvalIpvalIpvalIpvalIpvalIpvalIp::::::::: "+aftercalculetedObject.get(leadI).getValqrs() +"hhhhhh    "+aftercalculetedObject.get(leadaVF).getValqrs());
        uanaObject.setPaxis(anaaxiscal(valIp, valaVFp));
        //Log.d(AppLog.appLogTag,"anaaxiscal( valIp, valaVFp)::"+valIp);
        uanaObject.setQaxis(anaaxiscal(aftercalculetedObject.get(leadI).getValqrs(), aftercalculetedObject.get(leadaVF).getValqrs()));
        uanaObject.setTaxis(anaaxiscal(aftercalculetedObject.get(leadI).getValt(), aftercalculetedObject.get(leadaVF).getValt()));
        if (false) {
            Log.d(AppLog.appLogTag, "\nPaxis= " + uanaObject.getPaxis() + ", Qaxis=" + uanaObject.getQaxis() + ", Taxis=" + uanaObject.getTaxis() + "\n");
        }
        //	fprintf( fp_ana,"Interpretation1 Paxis= %d, Qaxis=%d, Taxis=%d\n", uanaObject.paxis, uanaObject.qaxis, uanaObject.taxis, deb4, deb5);

        //	poAxis->SetPAxis(short int(uanaObject.paxis));
        //	poAxis->SetQAxis(short int(uanaObject.qaxis));
        //	poAxis->SetTAxis(short int(uanaObject.taxis));
        Log.d(AppLog.appLogTag, "\nPaxis= " + uanaObject.getPaxis() + ", Qaxis=" + uanaObject.getQaxis() + ", Taxis=" + uanaObject.getTaxis() + "\n");

        //return true;
//	}
    }

    //done.......................................
    public CalculetedObject anaaxisval(int lead, double valqrs, double valt) {
        giLog = false;
        int i = 0;
        double imax = 0, ptqon = 0, ptj = 0, ptst = 0, pttend = 0, valmin = 0, valmax = 0;

        imax = tanaDetails.get(lead).getSpt() + tanaDetails.get(lead).getLen();
        ptqon = ptj = ptst = pttend = -1;
        if (giLog) {
            Log.d(AppLog.appLogTag, "imax =" + imax + " tana[" + lead + "].spt =" + tanaDetails.get(lead).getSpt() + "  tana[" + lead + "].len =" + tanaDetails.get(lead).getLen() + "");
        }
        for (i = Math.round(tanaDetails.get(lead).getSpt()); i < imax; i++) {
            //Log.d(AppLog.appLogTag,"In anaaxisval  tana["+lead+"].pts["+i+"] ="+tanaDetails[lead].pts[i]+"");

            if (tanaDetails.get(lead).getPts().get(i) == AnalysisObjectConstant.QON) {
                ptqon = i;
            }
            if (tanaDetails.get(lead).getPts().get(i) == AnalysisObjectConstant.J) {
                ptj = i;
            }
            if (tanaDetails.get(lead).getPts().get(i) == AnalysisObjectConstant.ST) {
                ptst = i;
            }
            if (tanaDetails.get(lead).getPts().get(i) == AnalysisObjectConstant.TEND) {
                pttend = i;
            }
        }
        if (ptqon >= 0 && ptj >= 0) {
            valmin = valmax = traceList.get(lead).getArr().get((int) ptqon);
            for (i = (int) (ptqon + 1); i <= ptj; i++) {
                if (valmin > traceList.get(lead).getArr().get(i)) {
                    valmin = traceList.get(lead).getArr().get(i);
                }
                if (valmax < traceList.get(lead).getArr().get(i)) {
                    valmax = traceList.get(lead).getArr().get(i);
                }
            }
            valqrs = (valmax - traceList.get(lead).getArr().get((int) ptqon)) - (traceList.get(lead).getArr().get((int) ptqon) - valmin);
            //Log.d(AppLog.appLogTag,"valqrsvalqrsvalqrs::: "+valqrs);
        } else {
            valqrs = 0;
        }

        if (ptst >= 0 && pttend >= 0) {
            valmin = valmax = traceList.get(lead).getArr().get((int) pttend);
            for (i = (int) ptst; i < pttend; i++) {
                if (valmin > traceList.get(lead).getArr().get(i)) {
                    valmin = traceList.get(lead).getArr().get(i);
                }
                if (valmax < traceList.get(lead).getArr().get(i)) {
                    valmax = traceList.get(lead).getArr().get(i);
                }
            }
            valt = (valmax - traceList.get(lead).getArr().get((int) pttend)) - (traceList.get(lead).getArr().get((int) pttend) - valmin);
        } else {
            valt = 0;
        }
        if (giLog) {
            Log.d(AppLog.appLogTag, "lead=" + lead + "imax=" + imax + " ptqon=" + ptqon + " ptj=" + ptj + " ptst=" + ptst + " pttend=" + pttend + " valmin=" + valmin + " valmax=" + valmax + "  valt =" + valt + "  valqrs=" + valqrs + "");
        }
        //TODOCONSOLE
        //Log.d(AppLog.appLogTag,"lead="+lead+"imax="+imax+" ptqon="+ptqon+" ptj="+ptj+" ptst="+ptst+" pttend="+pttend+" valmin="+valmin+" valmax="+valmax+"  valt ="+valt+"  valqrs="+valqrs+"");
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

    public void upuana(int lead) {
//	Log.d(AppLog.appLogTag,"Gaurav patel::: qtccnt :: "+qtccnt+" ::qtcnt:::"+qtccnt );
        giLog = false;
        if (hratcnt > 0) {
            uanaObject.setHr(hrat / hratcnt);
            if (giLog) {
                Log.d(AppLog.appLogTag, "\nuana.hr=" + uanaObject.getHr() + " hrat=" + hrat + "  hratcnt=" + hratcnt + "");
            }
        }
        if (prcnt > 0) {
            uanaObject.setPr(pr / prcnt);
            if (giLog) {
                Log.d(AppLog.appLogTag, "\nuana.pr=" + uanaObject.getPr() + " pr=" + pr + " prcnt = " + prcnt + "");
            }
        }
        if (pdcnt > 0) {
            uanaObject.setPd(pd / pdcnt);
            if (giLog) {
                Log.d(AppLog.appLogTag, "\nuana.pd=" + uanaObject.getPd() + " pd=" + pd + " pdcnt = " + pdcnt + "");
            }
        }
        if (rrcnt > 0) {
            uanaObject.setRr(rr / rrcnt);
            if (giLog) {
                Log.d(AppLog.appLogTag, "\nuana.rr=" + uanaObject.getRr() + " rr=" + rr + " rrcnt = " + rrcnt + "");
            }
        }
        if (qrscnt > 0) {
            uanaObject.setQrs(qrs / qrscnt);
            if (giLog) {
                Log.d(AppLog.appLogTag, "\nuana.qrs=" + uanaObject.getQrs() + " qrs=" + qrs + " qrscnt = " + qrscnt + "");
            }

        }
        if (qtcnt > 0) {//Log.d(AppLog.appLogTag,"qt:::"+qt);
            uanaObject.setQt((double) (qt / qtcnt));
            if (giLog) {
                Log.d(AppLog.appLogTag, "\nuana.qt=" + uanaObject.getQt() + " qt=" + qt + " qtcnt = " + qtcnt + "");
            }
        }
        if (qtccnt > 0) {
            //Log.d(AppLog.appLogTag,"qtc:::"+qtc);
            uanaObject.setQtc((qtc / qtccnt));
            if (giLog) {
                Log.d(AppLog.appLogTag, "\nuana.qt=" + uanaObject.getQtc() + " qt=" + qtc + " qtcnt = " + qtccnt + "");
            }
        }

//	fprintf( fp_ana,"Interpretation1 uanaObject.pr= %.2f\tuanaObject.qrs=%.2f\tuanaObject.qt=%.2f\tuanaObject.qtc=%.2f\tuanaObject.pd=%.2f\n",
//			uanaObject.pr, uanaObject.qrs, uanaObject.qt, uanaObject.qtc,uanaObject.pd);
        //EDSTrace3("upuanaObject\n",0,0,0,0,0);


        //Log.d(AppLog.appLogTag,"hr:"+tanaDetails.get(lead).getHrat()+"\nPR:"+tanaDetails.get(lead).getPr()+"\nST:"+tanaDetails.get(lead).getSt()+"\nR-R"+tanaDetails.get(lead).getRr()+"\nQT:"+tanaDetails.get(lead).getQt()+"\nQTc:"+tanaDetails.get(lead).getQtc()+"\nQRS:"+tanaDetails.get(lead).getQrs()+"\nP:"+tanaDetails.get(lead).getPaneg()+"\nT:"+tanaDetails.get(lead).getTaneg());
        //Log.d(AppLog.appLogTag,"Lead "+lead+"Interpretation1 uana.pr= "+uanaObject.getPr()+"\tuana.qrs="+uanaObject.getQrs()+"\tuana.qt="+uanaObject.getQt()+"\tuana.qtc="+uanaObject.getQtc()+"\tuana.pd="+uanaObject.getPd()+"\tuana.hr="+uanaObject.getHr()+"\t T:"+uanaObject.getTaxis()+"\tP:"+uanaObject.getPaxis()+"\t R-R:"+uanaObject.getRr());
        //TODOCONSOLE
        //Log.d(AppLog.appLogTag,"iLead="+lead+" uana.pr= "+uanaObject.getPr()+"\tuana.qrs="+uanaObject.getQrs()+"\tuana.qt="+uanaObject.getQt()+"\tuana.qtc="+uanaObject.getQtc()+"\tuana.pd="+uanaObject.getPd()+"\n");
	
	
		
	
	/*for(var iLeadIndex=0;iLeadIndex<moduleexportsInterpretation1.constant.TOTAL_LEADS;iLeadIndex++)
	{
	//	poGlobIntervals[iLeadIndex]->SetPRInterval(uana.pr);
	//	poGlobIntervals[iLeadIndex]->SetQRSInterval(uana.qrs);
	//	poGlobIntervals[iLeadIndex]->SetQTInterval(uana.qt);
	//	poGlobIntervals[iLeadIndex]->SetQTCInterval(uana.qtc);

	//	poGlobDurations[iLeadIndex]->SetPduration(uana.pd);
//		EDSTrace3("Set Duration Value%f\n",uana.pd,0,0,0,0);
	Log.d(AppLog.appLogTag,"Set Duration Value "+uanaObject.pd);
	}*/

    }
}