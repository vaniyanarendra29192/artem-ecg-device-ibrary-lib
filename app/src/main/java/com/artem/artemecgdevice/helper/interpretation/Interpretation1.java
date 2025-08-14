package com.artem.artemecgdevice.helper.interpretation;




import java.text.DecimalFormat;
import java.util.ArrayList;


public class Interpretation1 {
    //double pr1,qt1,qtc1;
    float pDuration, pRInterval, qTInterval, qrsInterval, rRInterval;

    Double qTcInterval;
    double interCommonHrEt;
    int ptQ, ptJ, ptSt, ptTEnd;
    int pdCount, prCount, hrAt, hrAtCount, rrCount, qrsCount;
    int qtCount, qtcCount;
    ArrayList<Integer> tV1 = new ArrayList<>();
    ArrayList<Tana> tanaDetails = new ArrayList<>();
    Uanar uanarObject;
    ArrayList<Trace> traceList = new ArrayList<>();

    DecimalFormat decimalFormat = new DecimalFormat("0.00");
    boolean giLog = false;

    public void initializeAnalysis(double commonHrEt) {
        interCommonHrEt = commonHrEt;

        int i, j;
        for (i = 0; i < AnalysisObjectConstant.maxTrace; i++) // todo not found
        {
            Tana tanaObject = new Tana(new ArrayList<>(), false, false, false, 0, 0, 0f, 0f, 0f, 0f, -1, -1, 0, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0.0);
            Trace traceObject = new Trace("", 0, 0, 0, 0, new ArrayList<>(), 0, 0, 0);
            for (j = 0; j < AnalysisObjectConstant.traceWid; j++)
                tanaObject.getPts().add(-1);
            tanaDetails.add(tanaObject);
            traceList.add(traceObject);
        }
        uanarObject = new Uanar(0, 0, 0, 0, 0f, 0f, 0d, 0d, 0f, 0f, 0, 0f, 0f, 0f, new ArrayList<>());
        pDuration = pRInterval = qTInterval = rRInterval = qrsInterval = 0f;
        qTcInterval = 0d;
        pdCount = prCount = 0;
        hrAt = hrAtCount = rrCount = qrsCount = qtCount = qtcCount = 0;
    }


    public void FillInputData(EcgsLeadData[] siRawData, ArrayList<Double> siAnalysisPoints, float siPostJpoint, float iAge) {
        giLog = false;
        for (int i = 0; i < AnalysisObjectConstant.maxTrace; i++) {
            for (int j = 0; j < AnalysisObjectConstant.traceWid; j++) {
                traceList.get(i).getArr().add(siRawData[j].getValueByLeadName(i + 1));
                //System.out.println(AppLog.appLogTag+"siAnalysisPoints[j]"+ siAnalysisPoints.get(j));
                if (siAnalysisPoints.get(j) == AnalysisObjectConstant.POINT_Q) {
                    tanaDetails.get(i).getPts().set(j, AnalysisObjectConstant.QON);
                    // AnnotationBuffer[i][j] = 5;
                } else if (siAnalysisPoints.get(j) == AnalysisObjectConstant.POINT_J) {
                    tanaDetails.get(i).getPts().set(j, AnalysisObjectConstant.J);
                    //ekta to ask
                    float iIndex = j + (siPostJpoint + 1) * 10 * AnalysisObjectConstant.TEAK_PER_SECOND / 1000;
                    if (iIndex < AnalysisObjectConstant.traceWid) {
                        tanaDetails.get(i).getPts().set((int) iIndex, AnalysisObjectConstant.ST);

                    }
                    // AnnotationBuffer[i][j] = 10;
                    // AnnotationBuffer[i][iIndex] = 15;
                }
                // TRACE("\nRaw data interpret[%d][%d]=%d\n",i,j,trace[i].arr[j]);

            }
            // traceList.push(traceObject);
        }
        // uanarObject.age = iAge;
        uanarObject.setAge(iAge);
    }

    /////////////////////////////////////done...............
    public InterpretationResult analyse(Axis poAxis) {
        giLog = false;
        //	anaP(0);
        /* anaP(1);
		 anaT(1);
		anaparam(1);
		 upuana(1);*/
        for (int i = 0; i < AnalysisObjectConstant.maxTrace; i++) {
            anaP(i);
            anaT(i);
            anaparam(i);
            upuana(i);
        }

        // EDSTrace3("analyse\n",0,0,0,0,0);
        // System.out.println(AppLog.appLogTag+"analyse 0,0,0,0,0");
        anaaxis(poAxis);

        String strHr = String.valueOf(interCommonHrEt).split("\\.")[0];
        if (strHr.equals("0")) {
            strHr = String.valueOf(tanaDetails.get(1).getHeartRate()).split("\\.")[0];
        }
        return new InterpretationResult(String.valueOf(tanaDetails.get(1).getHeartRate()).split("\\.")[0], Double.valueOf(Double.parseDouble(decimalFormat.format(uanarObject.getPr()))).toString(), Double.valueOf(Double.parseDouble(decimalFormat.format(tanaDetails.get(1).getST()))).toString(), Double.valueOf(Double.parseDouble(decimalFormat.format(tanaDetails.get(1).getRR()))).toString(), Double.valueOf(Double.parseDouble(decimalFormat.format(uanarObject.getQt()))).toString(), Double.valueOf(Double.parseDouble(decimalFormat.format(uanarObject.getQtc()))).toString(), Double.valueOf(Double.parseDouble(decimalFormat.format(tanaDetails.get(1).getQRs()))).toString(), Double.valueOf(Double.parseDouble(decimalFormat.format(uanarObject.getPaxis()))).toString(), Double.valueOf(Double.parseDouble(decimalFormat.format(uanarObject.getQaxis()))).toString(), Double.valueOf(Double.parseDouble(decimalFormat.format(uanarObject.getTaxis()))).toString());


    }

    public void anaP(int lead) {
        int i, j, jmin, prevq;
        boolean done;
        giLog = false;
        /*
         * Assumed that P is always uniphasic. First bulge before QON,
         * satisfying height/width criteria for P wave, is identified as P wave.
         */
        for (i = 0; i < AnalysisObjectConstant.traceWid; i++) {
            // tv1[i] = 0;
            tV1.add(0);
        }
        for (i = AnalysisObjectConstant.pStick; i < AnalysisObjectConstant.traceWid; i++) {
            tV1.set(i, (traceList.get(lead).getArr().get(i) - traceList.get(lead).getArr().get(i - AnalysisObjectConstant.pStick)));
        }
        for (prevq = -1, i = 0; i < AnalysisObjectConstant.traceWid; i++) {
            if (tanaDetails.get(lead).getPts().get(i) == AnalysisObjectConstant.QON && prevq >= 0) {
                jmin = prevq + 84; /* 42 is @350ms */
                for (done = false, j = i; !done && j > jmin; j--) {
                    if (tV1.get(j) > AnalysisObjectConstant.pSlope && tV1.get(j - 1) > AnalysisObjectConstant.pSlope) { // upright
                        done = isP(lead, j, jmin, true); //true indicates
                        // +ve slope
                    } else if (tV1.get(j) < (-1 * AnalysisObjectConstant.pSlope) && tV1.get(j - 1) < (-1 * AnalysisObjectConstant.pSlope)) {
                        done = isP(lead, j, jmin, false); //false indicates -ve slope
                    }
                }
            }
            if (tanaDetails.get(lead).getPts().get(i) == AnalysisObjectConstant.QON) {
                prevq = i;
                // System.out.println(AppLog.appLogTag+"\nQON  tana["+lead+"].pts["+i+"] = "+i+"");
            }
        }
    }

    ///done...................
    public boolean isP(int lead, int j, int jmin, boolean posslop) {
        int k = 0, l, stpt, peakpt, endpt;
        int side1, side2;
        boolean done = false;
        if (posslop) {
            /* Find opposite side of bulge */
            for (done = false, k = j; !done && k >= jmin; k--) {
                if (tV1.get(k) < (-1 * AnalysisObjectConstant.pSlope) && tV1.get(k - 1) < (-1 * AnalysisObjectConstant.pSlope)) {
                    done = true;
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
                for (done = true, l = 0; done && l < AnalysisObjectConstant.PSTICKL; l++) {
                    if (tV1.get(k - l) < (-1 * AnalysisObjectConstant.pSlope)) {
                        done = false;
                    }
                }
                if (done) {
                    /* Find high point on sticks at j & k */
                    for (endpt = j, l = 1; l <= AnalysisObjectConstant.pStick; l++)
                        if (traceList.get(lead).getArr().get(endpt) <= traceList.get(lead).getArr().get(j - l)) {
                            endpt = j - l;
                        }
                    for (stpt = k, l = 1; l <= AnalysisObjectConstant.pStick; l++)

                        if (traceList.get(lead).getArr().get(stpt) < traceList.get(lead).getArr().get(k - l)) {
                            stpt = k - l;
                        }
                    /* Find lowest peak between stpt & endpt */
                    for (peakpt = stpt, l = stpt + 1; l <= endpt; l++)
                        if (traceList.get(lead).getArr().get(l) < traceList.get(lead).getArr().get(peakpt)) {
                            peakpt = l;
                        }
                    side1 = traceList.get(lead).getArr().get(stpt) - traceList.get(lead).getArr().get(peakpt);
                    side2 = traceList.get(lead).getArr().get(endpt) - traceList.get(lead).getArr().get(peakpt);

                    if ((endpt - stpt) > AnalysisObjectConstant.pWidMin && (endpt - stpt) < AnalysisObjectConstant.pWidMax && side1 > AnalysisObjectConstant.pHitMin && side2 > AnalysisObjectConstant.pHitMin) {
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
                System.out.println(AppLog.appLogTag+ "done=" + done + "  k=" + k + "  j=" + j + " jmin=" + jmin);
            }
            /* Find opposite side of bulge */
            for (done = false, k = j; !done && k >= jmin; k--) {
                if (tV1.get(k) > AnalysisObjectConstant.pSlope && tV1.get(k - 1) > AnalysisObjectConstant.pSlope) {
                    done = true;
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
                for (done = true, l = 0; done && l < AnalysisObjectConstant.PSTICKL; l++) {
                    //if (tv1[k - l] > moduleexportsInterpretation1.constant.PSLOPE)
                    if (tV1.get(k - l) > AnalysisObjectConstant.pSlope) {
                        done = false;
                    }
                }
                if (done) {
                    /* Find low point on sticks at j & k */
                    for (endpt = j, l = 1; l <= AnalysisObjectConstant.pStick; l++) {
                        if (traceList.get(lead).getArr().get(endpt) >= traceList.get(lead).getArr().get(j - l)) {
                            endpt = j - l;
                        }
                    }
                    for (stpt = k, l = 1; l <= AnalysisObjectConstant.pStick; l++) {
                        //if (traceList[lead].arr[stpt] > traceList[lead].arr[k- l])
                        if (traceList.get(lead).getArr().get(stpt) > traceList.get(lead).getArr().get(k - l)) {
                            stpt = k - l;
                            if (giLog) {
                                System.out.println(AppLog.appLogTag+ "stpt=" + stpt + "  k=" + k + "  l=" + l);
                            }
                        }
                    }
                    /* Find highest peak between stpt & endpt */
                    for (peakpt = stpt, l = stpt + 1; l <= endpt; l++) {
                        if (traceList.get(lead).getArr().get(l) > traceList.get(lead).getArr().get(peakpt)) {
                            peakpt = l;
                        }
                    }
                    side1 = traceList.get(lead).getArr().get(peakpt) - traceList.get(lead).getArr().get(stpt);
                    side2 = traceList.get(lead).getArr().get(peakpt) - traceList.get(lead).getArr().get(endpt);
                    if ((endpt - stpt) > AnalysisObjectConstant.pWidMin && (endpt - stpt) < AnalysisObjectConstant.pWidMax && side1 > AnalysisObjectConstant.pHitMin && side2 > AnalysisObjectConstant.pHitMin) {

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

        for (i = 0; i < AnalysisObjectConstant.traceWid; i++) {
            //tv1[i] = 0;
            tV1.set(i, 0);
        }
        for (i = AnalysisObjectConstant.tStick; i < AnalysisObjectConstant.traceWid; i++) {
            tV1.set(i, traceList.get(lead).getArr().get(i) - traceList.get(lead).getArr().get(i - AnalysisObjectConstant.tStick));
            if (giLog) {
                //System.out.println(AppLog.appLogTag+"\n\nIn Ana_T tv1["+tv1[i]+"]="+i+"");
                System.out.println(AppLog.appLogTag+ "\n\nIn Ana_T tv1[" + tV1.get(i) + "]=" + i);
            }
        }
        for (i = 0; i < AnalysisObjectConstant.traceWid; i++) {
            if (tanaDetails.get(lead).getPts().get(i) == AnalysisObjectConstant.ST) {
                isT(lead, i);
            }
        }

    }

    //done.......................
    public void anaparam(int lead) {
        giLog = false;

        boolean done;
        int[] qons = new int[3];
        int i, j, jmax, qcnt;
        int pos1, pos2, pos3, val, val1, val2, vmin, vmax;
        int lenp1, lenp2;
        double dval1, dval2;

        float pval, tval;
        int qpeak, ppeak, npeak, speak, ppeakat, qrcross, rscross;  //added.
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
        tval = 0;


        ptQ = ptJ = ptSt = -1;

        lenp1 = lenp2 = -1;
        /* 2nd QRS is considered for analysis. Locate it */

        for (qcnt = 0, i = 0; qcnt < 3 && i < AnalysisObjectConstant.traceWid; i++) {
            // if( tanaDetails[lead].pts[i] ==
            // moduleexportsInterpretation1.constant.QON)
            if (tanaDetails.get(lead).getPts().get(i) == AnalysisObjectConstant.QON) {
                qons[qcnt] = i;
                qcnt++;
            }
        }

        if (qcnt < 2) {


        } else // till the end of the function.
        {

            /* Find HRAT, RR, QRS, ST etc. */
            val = (qons[qcnt - 1] - qons[0]) / (qcnt - 1);
            // tanaDetails[lead].hrat = ((60000.0 / (val * 8.25))*2);
            System.out.println(AppLog.appLogTag+ "hrat:-" + ((60000.0 / (val * 8.25)) * 2));
            tanaDetails.get(lead).setHeartRate((60000.0 / (val * 8.25)) * 2);
            // if(tanaDetails[lead].hrat > 0)
            if (tanaDetails.get(lead).getHeartRate() > 0) {
                hrAtCount++;
                if (giLog) {
                    // console.log("hrat:-"+hrat);
                    System.out.println(AppLog.appLogTag+ "hrat:-" + hrAt);
                }
                // hrAt += parseInt(tanaDetails[lead].hrat);
                hrAt += (int) tanaDetails.get(lead).getHeartRate();
            }
            // tanaDetails[lead].rr = val * 1000.0 /
            // moduleexportsInterpretation1.constant.TICKPERSEC;// todo not
            // found in file
            tanaDetails.get(lead).setRR(val * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
            // if(tanaDetails[lead].rr > 0)
            if (tanaDetails.get(lead).getRR() > 0) {
                rrCount++;
                // rr += tanaDetails[lead].rr;
                rRInterval += (float) tanaDetails.get(lead).getRR();
            }

            // TRACE("lead=%d qcnt=%d ",lead,qcnt);
            // console.log("lead="+lead+" qcnt="+qcnt);
            if (giLog) {
                // console.log("\nlead='"+lead+"' qcnt='"+qcnt+"'");
                System.out.println(AppLog.appLogTag+ "\nlead='" + lead + "' qcnt='" + qcnt + "'");
            }
            ptQ = qons[1];
            jmax = (qcnt > 2) ? qons[2] : AnalysisObjectConstant.traceWid;

            for (j = qons[1]; j < jmax; j++) {
                //System.out.println(AppLog.appLogTag+"lead con gaurav ::::::Cons.J::"+ (tanaDetails.get(lead).getPts().get(j)==AnalysisObjectConstant.ST));
                if (tanaDetails.get(lead).getPts().get(j).equals(AnalysisObjectConstant.J)) {
                    tanaDetails.get(lead).setQRs((j - qons[1]) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                    qrsCount++;
                    qrsInterval += (float) tanaDetails.get(lead).getQRs();
                    ptJ = j;
                    tanaDetails.get(lead).setQrsOk(true);
                }
                //	System.out.println(AppLog.appLogTag+"lead con gaurav ::::::ST::"+ (tanaDetails.get(lead).getPts().get(j).equals(AnalysisObjectConstant.ST)));
                if (tanaDetails.get(lead).getPts().get(j).equals(AnalysisObjectConstant.ST)) // todo
                {
                    if (giLog) {
                        System.out.println(AppLog.appLogTag+ "tan[" + lead + "].pts[" + j + "] == " + AnalysisObjectConstant.ST + "=" + j);
                    }
                    ptSt = j;
                }
            }

            /* Finding vat , qa, ra, sa, qd, sd */
            // ppeak = npeak = traceList[lead].arr[ptq];
            ppeak = npeak = traceList.get(lead).getArr().get(ptQ); // QON(1)
            ppeakat = ptQ;
            //System.out.println(AppLog.appLogTag+"ppeak::"+ppeak   +"    ppeakat::ptq::::   "+ptq);
            for (j = ptQ + 1; j < ptJ; j++) {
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
                }
            }

            // if( ppeak > traceList[lead].arr[ptq] && ppeak >
            // traceList[lead].arr[ptj])
            if (ppeak > traceList.get(lead).getArr().get(ptQ) && ppeak > traceList.get(lead).getArr().get(ptJ)) {
                // tanaDetails[lead].vat = (ppeakat-ptq) * 1000.0 /
                // moduleexportsInterpretation1.constant.TICKPERSEC;
                tanaDetails.get(lead).setVAt((ppeakat - ptQ) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                if (giLog) {
                    // console.log("Interpretation1 tana['"+lead+"'].vat= '"+tanaDetails[lead].vat+"'\n");
                    System.out.println(AppLog.appLogTag+ "Interpretation1 tana['" + lead + "'].vat= '" + tanaDetails.get(lead).getVAt() + "'\n");
                }
                // fprintf(
                // fp_ana,"Interpretation1 tanaDetails[%d].vat= %.2f\n",
                // lead,tanaDetails[lead].vat, deb3, deb4, deb5);

                // poGlobIntervals[lead]->SetVatInterval(tanaDetails[lead].vat);
                // tanaDetails[lead].ra = (ppeak-traceList[lead].arr[ptq]) /
                // 819.2;
                tanaDetails.get(lead).setRA((ppeak - traceList.get(lead).getArr().get(ptQ)) / 819.2);
                // qpeak = traceList[lead].arr[ptq];
                qpeak = traceList.get(lead).getArr().get(ptQ);
                qrcross = Math.round(ptQ);
                for (j = ptQ + 1; j <= ppeakat; j++) {
                    // if( traceList[lead].arr[j] < qpeak)
                    if (traceList.get(lead).getArr().get(j) < qpeak) {
                        // qpeak = traceList[lead].arr[j];
                        qpeak = traceList.get(lead).getArr().get(j);
                        if (giLog) {
                            // consol.log("\nqpeak="+qpeak+" trace["+lead+"].arr["+j+"]="+traceList[lead].arr[j]+"");
                            System.out.println(AppLog.appLogTag+ "qpeak=" + qpeak + " trace[" + lead + "].arr[" + j + "]=" + traceList.get(lead).getArr().get(j));
                        }

                    }
                    // if(traceList[lead].arr[j] < traceList[lead].arr[ptq])
                    if (traceList.get(lead).getArr().get(j) < traceList.get(lead).getArr().get(ptQ)) {
                        qrcross = j;

                    }
                }
                //giLog=false;
                // speak = traceList[lead].arr[ptj];
                speak = traceList.get(lead).getArr().get(ptJ);
                rscross = ptJ;
                for (j = ptJ - 1; j >= ppeakat; j--) {
                    // if( traceList[lead].arr[j] < speak)
                    if (traceList.get(lead).getArr().get(j) < speak) {
                        // speak = traceList[lead].arr[j];
                        speak = traceList.get(lead).getArr().get(j);
                    }
                    // if( traceList[lead].arr[j] < traceList[lead].arr[ptq])
                    if (traceList.get(lead).getArr().get(j) < traceList.get(lead).getArr().get(ptQ)) {
                        rscross = j;

                    }
                }
                //giLog=false;
                // if(tanaDetails[lead].qrsok)
                if (tanaDetails.get(lead).isQrsOk()) {
                    /*
                     * tanaDetails[lead].qd = (qrcross-ptq) * 1000.0 /
                     * moduleexportsInterpretation1.constant.TICKPERSEC;
                     * tanaDetails[lead].sd = (ptj-rscross) * 1000.0 /
                     * moduleexportsInterpretation1.constant.TICKPERSEC;
                     * tanaDetails[lead].qa = (qpeak-traceList[lead].arr[ptq]) /
                     * 819.2;
                     */
                    tanaDetails.get(lead).setQD((qrcross - ptQ) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                    tanaDetails.get(lead).setSD((ptJ - rscross) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                    tanaDetails.get(lead).setQA((qpeak - traceList.get(lead).getArr().get(ptQ)) / 819.2);
					/*System.out.println(AppLog.appLogTag+"tanaDetails.get(lead).setQd::"+tanaDetails.get(lead).getQd());
					System.out.println(AppLog.appLogTag+"tanaDetails.get(lead).setQd::"+tanaDetails.get(lead).getSd());
					System.out.println(AppLog.appLogTag+"tanaDetails.get(lead).setQd::"+tanaDetails.get(lead).getQa());*/
                    if (ptJ > rscross) {
                        // tanaDetails[lead].sa =
                        // (speak-traceList[lead].arr[qons[1]]) / 819.2;
                        tanaDetails.get(lead).setSA((speak - traceList.get(lead).getArr().get(qons[1])) / 819.2);
                        //	System.out.println(AppLog.appLogTag+"tanaDetails.get(lead).setSa:::"+tanaDetails.get(lead).getSa());
                    } else {
                        // tanaDetails[lead].sa = 0;
                        tanaDetails.get(lead).setSA(0d);
                        //	System.out.println(AppLog.appLogTag+"tanaDetails.get(lead).setSa:::"+tanaDetails.get(lead).getSa());
                    }
                } else {
                    /*
                     * tanaDetails[lead].qd = 0; tanaDetails[lead].qa = 0;
                     * tanaDetails[lead].sd = 0;
                     */

                    tanaDetails.get(lead).setQD(0d);
                    tanaDetails.get(lead).setQA(0d);
                    tanaDetails.get(lead).setSD(0d);
                }
                //	giLog=false;
            } else {
                // tanaDetails[lead].qd = tanaDetails[lead].vat = 0;
                tanaDetails.get(lead).setQD(0d);
                tanaDetails.get(lead).setVAt(0d);
                if (ptJ > 0) {
                    // tanaDetails[lead].sd = (ptj-ptq) * 1000.0 /
                    // moduleexportsInterpretation1.constant.TICKPERSEC;
                    tanaDetails.get(lead).setSD((ptJ - ptQ) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                    System.out.println(AppLog.appLogTag+ "tanaDetails.get(lead).setQd::" + tanaDetails.get(lead).getSD());

                } else {
                    // tanaDetails[lead].sd = 0;//later
                    tanaDetails.get(lead).setSD(0d);
                    System.out.println(AppLog.appLogTag+ "tanaDetails.get(lead).setQd::" + tanaDetails.get(lead).getSD());
                }
                /*
                 * tanaDetails[lead].qa = tanaDetails[lead].ra = 0;
                 * tanaDetails[lead].sa = (npeak-traceList[lead].arr[ptq]-npeak)
                 * / 819.2;
                 */

                tanaDetails.get(lead).setQA(0d);
                tanaDetails.get(lead).setRA(0d);
                tanaDetails.get(lead).setSA((npeak - traceList.get(lead).getArr().get(ptQ)) / 819.2);
                //	System.out.println(AppLog.appLogTag+"tanaDetails.get(lead).setQd::"+tanaDetails.get(lead).getSa());
            }
            /* Find Pa, Pd, PR etc. *///////////////////////////////////////////////////////////////////////////////////////////////////////////////////
            pos1 = pos2 = pos3 = -1;
            for (i = qons[0] + 1; i < qons[1]; i++) { // if(
                //System.out.println(AppLog.appLogTag+"tanaDetails.get(lead).getPts() ("+i+")::"+tanaDetails.get(lead).getPts().get(i));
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
            //System.out.println(AppLog.appLogTag+"pos1:::"+pos1+"  pos2  "+pos2+"   pos3  "+pos3 );
            if (pos1 >= 0) {
                // tanaDetails[lead].pok = true;
                tanaDetails.get(lead).setPOk(true);
                lenp1 = pos1;
                // val = (traceList[lead].arr[pos2]-traceList[lead].arr[pos1]);
                val = traceList.get(lead).getArr().get(pos2) - traceList.get(lead).getArr().get(pos1);
                // val += (traceList[lead].arr[pos2]-traceList[lead].arr[pos3]);
                val += (traceList.get(lead).getArr().get(pos2) - traceList.get(lead).getArr().get(pos3));
                pval = (float) (val / 2.0 / 820.0);
                //System.out.println(AppLog.appLogTag+"PVAL::::::::::::::Gaurav::::::::: "+pval);
                if (pval >= 0) {
                    // tanaDetails[lead].papos = pval;
                    tanaDetails.get(lead).setPaPos(pval);
                    // tanaDetails[lead].ptype =
                    // moduleexportsInterpretation1.constant.PUP; // todo not
                    // found in file
                    tanaDetails.get(lead).setPType(AnalysisObjectConstant.pUp);
                } else {
                    // tanaDetails[lead].paneg = pval;
                    tanaDetails.get(lead).setPaNeg(pval);
                    // tanaDetails[lead].ptype =
                    // moduleexportsInterpretation1.constant.PINV; // todo not
                    // found in file
                    tanaDetails.get(lead).setPType(AnalysisObjectConstant.pInv);
                }

                // pd += (pos3-pos1) * 1000.0 /
                // moduleexportsInterpretation1.constant.TICKPERSEC;
                pDuration += (float) ((pos3 - pos1) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                // pr += (i-pos1) * 1000.0 /
                // moduleexportsInterpretation1.constant.TICKPERSEC;
                tanaDetails.get(lead).setPR((float) ((i - pos1) * 1000.0 / AnalysisObjectConstant.TICKPERSEC));
                pRInterval += (float) ((i - pos1) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                if (giLog) {
                    // console.log("\n pd = "+pd+" pr = "+pr+" pos3 ="+pos3+" pos1="+pos1+" i="+i+" pdcnt="+pdcnt+" prcnt="+prcnt+"");
                    System.out.println(AppLog.appLogTag+ "\n gaurav pd = " + pDuration + " pr = " + pRInterval + " pos3 =" + pos3 + " pos1=" + pos1 + " i=" + i + " pdcnt=" + pdCount + " prcnt=" + prCount + "QRS:" + qrsInterval);
                }
                pdCount++;
                prCount++;

            }
            /* Find T, TType, QT, QTc etc. */
            // jmax = (qcnt > 2) ? qons[2] :
            // moduleexportsInterpretation1.constant.TRACEWID;
            jmax = (qcnt > 2) ? qons[2] : AnalysisObjectConstant.traceWid;
            pos1 = pos2 = -1;
            //giLog=true;
            //System.out.println(AppLog.appLogTag+"jmax??????"+jmax);
            for (j = qons[1]; j < jmax; j++) {
                // if( tanaDetails[lead].pts[j] ==
                // moduleexportsInterpretation1.constant.ST)
                if (tanaDetails.get(lead).getPts().get(j) == AnalysisObjectConstant.ST) {
                    pos1 = j;
                    if (giLog) {
                        // console.log("\n pos1="+pos1+" j="+j+"");
                        System.out.println(AppLog.appLogTag+ "\n pos1=" + pos1 + " j=" + j);
                    }
                }
                // if( tanaDetails[lead].pts[j] ==
                // moduleexportsInterpretation1.constant.TEND)
                if (tanaDetails.get(lead).getPts().get(j) == AnalysisObjectConstant.TEND) {
                    pos2 = j;
                    if (giLog) {
                        // console.log("\n pos2="+pos2+" j="+j+" ");
                        System.out.println(AppLog.appLogTag+ "\n pos2=" + pos2 + " j=" + j + " ");
                    }

                }
            }
            //System.out.println(AppLog.appLogTag+"pos1?????????????????????????"+pos2);
            if (pos1 >= 0 && pos2 >= 0) {
                // tanaDetails[lead].tok = true;
                tanaDetails.get(lead).setTOk(true);
                lenp2 = pos2;
                vmin = vmax = traceList.get(lead).getArr().get(pos1);
                for (j = pos1 + 1; j <= pos2; j++) {
                    // if( traceList[lead].arr[j] < vmin)
                    if (traceList.get(lead).getArr().get(j) < vmin) {
                        // vmin = traceList[lead].arr[j];
                        vmin = traceList.get(lead).getArr().get(j);
                        if (giLog) {
                            // console.log("\n vmin='"+vmin+"' trace["+lead+"].arr["+j+"]= "+traceList[lead].arr[j]+"");
                            System.out.println(AppLog.appLogTag+ "\n vmin='" + vmin + "' trace[" + lead + "].arr[" + j + "]= " + traceList.get(lead).getArr().get(j));
                        }
                    }
                    // if( traceList[lead].arr[j] > vmax)
                    if (traceList.get(lead).getArr().get(j) > vmax) {
                        // vmax = traceList[lead].arr[j];
                        vmax = traceList.get(lead).getArr().get(j);
                        if (giLog) {
                            // console.log("\n vmax="+vmax+" trace["+lead+"].arr["+j+"]="+traceList[lead].arr[j]+" ");
                            System.out.println("\n vmax=" + vmax + " trace[" + lead + "].arr[" + j + "]=" + traceList.get(lead).getArr().get(j) + " ");
                        }
                    }
                }
                tval = (float) ((vmax - vmin) / 820.0);
                // tanaDetails[lead].qt = (pos2 - qons[1]) * 1000.0 /
                // moduleexportsInterpretation1.constant.TICKPERSEC;
                tanaDetails.get(lead).setQT((pos2 - qons[1]) * 1000.0 / AnalysisObjectConstant.TICKPERSEC);
                // qt += tanaDetails[lead].qt;
                qTInterval += (float) tanaDetails.get(lead).getQT();
                qtCount++;
                // dval1 = tanaDetails[lead].qt / 1000.0;
                // dval2 = tanaDetails[lead].rr / 1000.0;
                dval1 = tanaDetails.get(lead).getQT() / 1000.0;
                //System.out.println(AppLog.appLogTag+"dval1dval1::"+dval1+"    tanaDetails.get(lead).getQt()::"+ tanaDetails.get(lead).getQt());
                dval2 = tanaDetails.get(lead).getRR() / 1000.0;
                if (dval2 > 0) {
                    // tanaDetails[lead].qtc = (dval1 / Math.sqrt( dval2)) *
                    // 1000.0;
                    tanaDetails.get(lead).setQtC((dval1 / Math.sqrt(dval2)) * 1000);

                    // qtc += tanaDetails[lead].qtc;
                    qTcInterval += tanaDetails.get(lead).getVAt();
                    qtcCount++;
                }
                val = (vmax - vmin) * 2 / 10;
                if ((vmax - val) > traceList.get(lead).getArr().get(pos1) && (vmax - val) > traceList.get(lead).getArr().get(pos2) && (vmin + val) < traceList.get(lead).getArr().get(pos1) && (vmin + val) < traceList.get(lead).getArr().get(pos2)) {
                    // tanaDetails[lead].ttype =
                    // moduleexportsInterpretation1.constant.TBI;
                    tanaDetails.get(lead).setTType(AnalysisObjectConstant.tBi);
                    if ((vmax - val) > (vmin + val)) {
                        // tanaDetails[lead].tapos = tval;
                        tanaDetails.get(lead).setTaPos(tval);
                    } else {
                        // tanaDetails[lead].taneg = -1*tval;
                        tanaDetails.get(lead).setTaNeg(-1 * tval);
                    }
                    if (giLog) {
                        // to be cheacked ekta
                        // console.log("\n tana["+lead+"].tapos="+tanaDetails[lead]+"  tana["+tapos+"].taneg="+tanaDetails[lead].taneg+"");
                        System.out.println(AppLog.appLogTag+ "\n tana[" + lead + "].tapos=" + tanaDetails.get(lead).getTaPos() + "  tana[ tapos ].taneg=" + tanaDetails.get(lead).getTaNeg());
                    }
                } else {
                    for (done = false, j = pos1 + 1; !done && j < pos2; j++) {
                        // val1 = traceList[lead].arr[j-1] -
                        // traceList[lead].arr[j-1-moduleexportsInterpretation1.constant.TSTICK];
                        val1 = traceList.get(lead).getArr().get(j - 1) - traceList.get(lead).getArr().get(j - 1 - AnalysisObjectConstant.tStick);
                        // val2 = traceList[lead].arr[j] -
                        // traceList[lead].arr[j-moduleexportsInterpretation1.constant.TSTICK];
                        val2 = traceList.get(lead).getArr().get(j) - traceList.get(lead).getArr().get(j - AnalysisObjectConstant.tStick);

						/*if (val1 > moduleexportsInterpretation1.constant.TSLOPMIN
								&& val2 > moduleexportsInterpretation1.constant.TSLOPMIN)
*/
                        if (val1 > AnalysisObjectConstant.tSlopMin && val2 > AnalysisObjectConstant.tSlopMin) {
                            done = true;
                            //tanaDetails[lead].ttype = moduleexportsInterpretation1.constant.TUP;
                            tanaDetails.get(lead).setTType(AnalysisObjectConstant.tUp);
                        } else if (val1 < (-1 * AnalysisObjectConstant.tSlopMin) && val2 < (-1 * AnalysisObjectConstant.tSlopMin)) {
                            done = true;
                            //tanaDetails[lead].ttype = moduleexportsInterpretation1.constant.TINV;
                            tanaDetails.get(lead).setTType(AnalysisObjectConstant.tInv);
                        }
                    }
                }
            }
            if (tanaDetails.get(lead).getTType() == AnalysisObjectConstant.tUp) {
                //tanaDetails[lead].tapos = tval;
                tanaDetails.get(lead).setTaPos(tval);
            } else if (tanaDetails.get(lead).getTType() == AnalysisObjectConstant.tInv) {
                //tanaDetails[lead].taneg = -1 * tval;
                tanaDetails.get(lead).setTaNeg(-1 * tval);
            }

            //tanaDetails[lead].len = (qons[qcnt - 1] - qons[0]) / (qcnt - 1);
            tanaDetails.get(lead).setLen((qons[qcnt - 1] - qons[0]) / (qcnt - 1));
            if (lenp1 >= 0) {
                //tanaDetails[lead].spt = lenp1 - 15;
                tanaDetails.get(lead).setSPt(lenp1 - 15);
            } else {
				/*tanaDetails[lead].spt = qons[1]
						- (tanaDetails[lead].len * 3 / 10);*/
                tanaDetails.get(lead).setSPt(qons[1] - tanaDetails.get(lead).getLen() * 3 / 10);
            }

            if (lenp2 >= 0 && (lenp2 - tanaDetails.get(lead).getSPt() + 10) > tanaDetails.get(lead).getLen()) {
                //	tanaDetails[lead].len = lenp2 - tanaDetails[lead].spt + 5;
                tanaDetails.get(lead).setLen(lenp2 - tanaDetails.get(lead).getSPt() + 5);
            }
            if ((tanaDetails.get(lead).getSPt() + tanaDetails.get(lead).getLen()) > AnalysisObjectConstant.traceWid) {
                //tanaDetails[lead].len = moduleexportsInterpretation1.constant.TRACEWID- tanaDetails[lead].spt;
                tanaDetails.get(lead).setLen(AnalysisObjectConstant.traceWid - tanaDetails.get(lead).getSPt());
            }

            // calculation of st(mm) & stslop(mv/s)

            if (tanaDetails.get(lead).isQrsOk()) {
                //valst = traceList[lead].arr[ptst] - traceList[lead].arr[ptq];
                valst = traceList.get(lead).getArr().get(ptSt) - traceList.get(lead).getArr().get(ptQ);
                //	tanaDetails[lead].st = ((valst * 500) / 4096) / 10;
                tanaDetails.get(lead).setST(((valst * 500) / 4096) / 10);
                // 100lL

			/*	if (tanaDetails[lead].st < -5 || tanaDetails[lead].st > 7)
					tanaDetails[lead].st = 0;
				*/
                if (tanaDetails.get(lead).getST() < -5 || tanaDetails.get(lead).getST() > 7)
                    //tanaDetails[lead].st = 0;
                    tanaDetails.get(lead).setST(0);

                center = (ptJ + 9);
                if (giLog) {
                    //	console.log("\ncenter=" + center + " ptj=" + ptj + "");
                    System.out.println(AppLog.appLogTag+ "\ncenter=" + center + " ptj=" + ptJ);
                }
                off = (20 * AnalysisObjectConstant.TICKPERSEC / 1000) + 1; // 20MS
                if ((center + off) < AnalysisObjectConstant.traceWid && (center - off) > 0) {
					/*vall = traceList[lead].arr[parseInt(center + off)]
							- traceList[lead].arr[parseInt(center - off)];*/

                    vall = traceList.get(lead).getArr().get(center + off) - traceList.get(lead).getArr().get(center - off);

                    vall = vall * 1000 / 40;
                    //tanaDetails[lead].stslop = ((vall * 50) / 4096) / 10; // mV/s
                    // with
                    // 10x
                    tanaDetails.get(lead).setStSlop(((vall * 50) / 4096) / 10);
                    if (giLog) {
						/*console.log("\ntana[" + lead + "].sts ="
								+ tanaDetails[lead].stslop + " ");*/
                        System.out.println(AppLog.appLogTag+ "\ntana[" + lead + "].sts =" + tanaDetails.get(lead).getStSlop() + " ");
                    }
                }

            }


        } // end of else loop

    }

    public void isT(int lead, int i) {
        giLog = false;
        int j, k;
        int jmin, jmax, slope, vmin, vmax;
        boolean done, gotit;
        jmin = i + AnalysisObjectConstant.tSearchL;   // todo not found in file
        jmax = i + AnalysisObjectConstant.tSearchR;    // todo not found in file
        //System.out.println(AppLog.appLogTag+"Jmin???????"+jmin+" Jmax?????"+jmax);
		/*for( k = i; k < (moduleexportsInterpretation1.constant.TRACEWID-moduleexportsInterpretation1.constant.TSTICKL) &&
		 * tanaDetails[lead].pts[k] != moduleexportsInterpretation1.constant.PON &&
		     tanaDetails[lead].pts[k] != moduleexportsInterpretation1.constant.QON; k++)
			;*/
        for (k = i; k < (AnalysisObjectConstant.traceWid - AnalysisObjectConstant.tStickL) && tanaDetails.get(lead).getPts().get(k) != AnalysisObjectConstant.PON && tanaDetails.get(lead).getPts().get(k) != AnalysisObjectConstant.QON; k++)
            ;

        if (jmax > k) {
            jmax = k;
        }
        slope = 0;
        for (j = jmin; j < jmax; j++) {
            //if( Math.abs(tv1[j]) > slope)
            if (Math.abs(tV1.get(j)) > slope) {
                slope = Math.abs(tV1.get(j));
            }
        }
        slope = slope / AnalysisObjectConstant.tSlopDiv;

        if (slope < AnalysisObjectConstant.tSlopMin) {
            slope = AnalysisObjectConstant.tSlopMin;
        }
        if (slope > AnalysisObjectConstant.tSlopMax) {
            slope = AnalysisObjectConstant.tSlopMax;
        }
        for (done = false, j = jmin; !done && j < jmax; j++) {
            for (gotit = true, k = 0; gotit && k < AnalysisObjectConstant.tStickL; k++) {
                //if( Math.abs(tv1[j+k]) > slope)
                if (Math.abs(tV1.get(j + k)) > slope) {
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
            if ((j - i) > AnalysisObjectConstant.tWidMin && (j - i) < AnalysisObjectConstant.tWidMax && (vmax - vmin) > AnalysisObjectConstant.tHitMin) {
                tanaDetails.get(lead).getPts().set(j, AnalysisObjectConstant.TEND);
                ptTEnd = j;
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
        iValII = (tanaDetails.get(iLeadII).getPaPos() + tanaDetails.get(iLeadII).getPaNeg()) * 1000;
        valaVFp = (tanaDetails.get(leadaVF).getPaPos() + tanaDetails.get(leadaVF).getPaNeg()) * 1000;
        valIp = (tanaDetails.get(leadI).getPaPos() + tanaDetails.get(leadI).getPaNeg()) * 1000;

        if (valaVFp == 0 && valIp == 0) {
            tanaDetails.get(0).setPOk(false);
            tanaDetails.get(5).setPOk(false);
        } else {
            tanaDetails.get(0).setPOk(true);
            tanaDetails.get(5).setPOk(true);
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
            tanaDetails.get(0).setTOk(false);
            tanaDetails.get(5).setTOk(false);

        } else {
            //tanaDetails[0].tok = tanaDetails[5].tok = true;
            tanaDetails.get(0).setTOk(true);
            tanaDetails.get(5).setTOk(true);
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
        //System.out.println(AppLog.appLogTag+"valIpvalIpvalIpvalIpvalIpvalIpvalIp::::::::: "+aftercalculetedObject.get(leadI).getValqrs() +"hhhhhh    "+aftercalculetedObject.get(leadaVF).getValqrs());
        uanarObject.setPaxis(anaaxiscal(valIp, valaVFp));
        //System.out.println(AppLog.appLogTag+"anaaxiscal( valIp, valaVFp)::"+valIp);
        uanarObject.setQaxis(anaaxiscal(aftercalculetedObject.get(leadI).getValQrs(), aftercalculetedObject.get(leadaVF).getValQrs()));
        uanarObject.setTaxis(anaaxiscal(aftercalculetedObject.get(leadI).getValT(), aftercalculetedObject.get(leadaVF).getValT()));
        if (false) {
            System.out.println(AppLog.appLogTag+ "\nPaxis= " + uanarObject.getPaxis() + ", Qaxis=" + uanarObject.getQaxis() + ", Taxis=" + uanarObject.getTaxis() + "\n");
        }
        //	fprintf( fp_ana,"Interpretation1 Paxis= %d, Qaxis=%d, Taxis=%d\n", uanarObject.paxis, uanarObject.qaxis, uanarObject.taxis, deb4, deb5);

        //	poAxis->SetPAxis(short int(uanarObject.paxis));
        //	poAxis->SetQAxis(short int(uanarObject.qaxis));
        //	poAxis->SetTAxis(short int(uanarObject.taxis));
        System.out.println(AppLog.appLogTag+ "\nPaxis= " + uanarObject.getPaxis() + ", Qaxis=" + uanarObject.getQaxis() + ", Taxis=" + uanarObject.getTaxis() + "\n");

        //return true;
//	}
    }

    //done.......................................
    public CalculetedObject anaaxisval(int lead, double valqrs, double valt) {
        giLog = false;
        int i = 0;
        double imax = 0, ptqon = 0, ptj = 0, ptst = 0, pttend = 0, valmin = 0, valmax = 0;

        imax = tanaDetails.get(lead).getSPt() + tanaDetails.get(lead).getLen();
        ptqon = ptj = ptst = pttend = -1;
        if (giLog) {
            System.out.println(AppLog.appLogTag+ "imax =" + imax + " tana[" + lead + "].spt =" + tanaDetails.get(lead).getSPt() + "  tana[" + lead + "].len =" + tanaDetails.get(lead).getLen());
        }
        for (i = Math.round(tanaDetails.get(lead).getSPt()); i < imax; i++) {
            //System.out.println(AppLog.appLogTag+"In anaaxisval  tana["+lead+"].pts["+i+"] ="+tanaDetails[lead].pts[i]+"");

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
            //System.out.println(AppLog.appLogTag+"valqrsvalqrsvalqrs::: "+valqrs);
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
            System.out.println(AppLog.appLogTag+ "lead=" + lead + "imax=" + imax + " ptqon=" + ptqon + " ptj=" + ptj + " ptst=" + ptst + " pttend=" + pttend + " valmin=" + valmin + " valmax=" + valmax + "  valt =" + valt + "  valqrs=" + valqrs);
        }
        //TODOCONSOLE
        //System.out.println(AppLog.appLogTag+"lead="+lead+"imax="+imax+" ptqon="+ptqon+" ptj="+ptj+" ptst="+ptst+" pttend="+pttend+" valmin="+valmin+" valmax="+valmax+"  valt ="+valt+"  valqrs="+valqrs+"");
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
//	System.out.println(AppLog.appLogTag+"Gaurav patel::: qtccnt :: "+qtccnt+" ::qtcnt:::"+qtccnt );
        giLog = false;
        if (hrAtCount > 0) {
            uanarObject.setHr(hrAt / hrAtCount);
            if (giLog) {
                System.out.println(AppLog.appLogTag+ "\nuana.hr=" + uanarObject.getHr() + " hrat=" + hrAt + "  hratcnt=" + hrAtCount);
            }
        }
        if (prCount > 0) {
            uanarObject.setPr(pRInterval / prCount);
            if (giLog) {
                System.out.println(AppLog.appLogTag+ "\nuana.pr=" + uanarObject.getPr() + " pr=" + pRInterval + " prcnt = " + prCount);
            }
        }
        if (pdCount > 0) {
            uanarObject.setPd(pDuration / pdCount);
            if (giLog) {
                System.out.println(AppLog.appLogTag+ "\nuana.pd=" + uanarObject.getPd() + " pd=" + pDuration + " pdcnt = " + pdCount);
            }
        }
        if (rrCount > 0) {
            uanarObject.setRr(rRInterval / rrCount);
            if (giLog) {
                System.out.println(AppLog.appLogTag+ "\nuana.rr=" + uanarObject.getRr() + " rr=" + rRInterval + " rrcnt = " + rrCount);
            }
        }
        if (qrsCount > 0) {
            uanarObject.setQrs(qrsInterval / qrsCount);
            if (giLog) {
                System.out.println(AppLog.appLogTag+ "\nuana.qrs=" + uanarObject.getQrs() + " qrs=" + qrsInterval + " qrscnt = " + qrsCount);
            }

        }
        if (qtCount > 0) {//System.out.println(AppLog.appLogTag+"qt:::"+qt);
            uanarObject.setQt((double) (qTInterval / qtCount));
            if (giLog) {
                System.out.println(AppLog.appLogTag+ "\nuana.qt=" + uanarObject.getQt() + " qt=" + qTInterval + " qtcnt = " + qtCount);
            }
        }
        if (qtcCount > 0) {
            //System.out.println(AppLog.appLogTag+"qtc:::"+qtc);
            uanarObject.setQtc((qTcInterval / qtcCount));
            if (giLog) {
                System.out.println(AppLog.appLogTag+ "\nuana.qt=" + uanarObject.getQtc() + " qt=" + qTcInterval + " qtcnt = " + qtcCount);
            }
        }

//	fprintf( fp_ana,"Interpretation1 uanarObject.pr= %.2f\tuanarObject.qrs=%.2f\tuanarObject.qt=%.2f\tuanarObject.qtc=%.2f\tuanarObject.pd=%.2f\n",
//			uanarObject.pr, uanarObject.qrs, uanarObject.qt, uanarObject.qtc,uanarObject.pd);
        //EDSTrace3("upuanarObject\n",0,0,0,0,0);


        //System.out.println(AppLog.appLogTag+"hr:"+tanaDetails.get(lead).getHeartRate()+"\nPR:"+tanaDetails.get(lead).getPr()+"\nST:"+tanaDetails.get(lead).getSt()+"\nR-R"+tanaDetails.get(lead).getRr()+"\nQT:"+tanaDetails.get(lead).getQt()+"\nQTc:"+tanaDetails.get(lead).getQtc()+"\nQRS:"+tanaDetails.get(lead).getQrs()+"\nP:"+tanaDetails.get(lead).getPaneg()+"\nT:"+tanaDetails.get(lead).getTaneg());
        //System.out.println(AppLog.appLogTag+"Lead "+lead+"Interpretation1 uana.pr= "+uanarObject.getPr()+"\tuana.qrs="+uanarObject.getQrs()+"\tuana.qt="+uanarObject.getQt()+"\tuana.qtc="+uanarObject.getQtc()+"\tuana.pd="+uanarObject.getPd()+"\tuana.hr="+uanarObject.getHr()+"\t T:"+uanarObject.getTaxis()+"\tP:"+uanarObject.getPaxis()+"\t R-R:"+uanarObject.getRr());
        //TODOCONSOLE
        //System.out.println(AppLog.appLogTag+"iLead="+lead+" uana.pr= "+uanarObject.getPr()+"\tuana.qrs="+uanarObject.getQrs()+"\tuana.qt="+uanarObject.getQt()+"\tuana.qtc="+uanarObject.getQtc()+"\tuana.pd="+uanarObject.getPd()+"\n");




	/*for(var iLeadIndex=0;iLeadIndex<moduleexportsInterpretation1.constant.TOTAL_LEADS;iLeadIndex++)
	{
	//	poGlobIntervals[iLeadIndex]->SetPRInterval(uana.pr);
	//	poGlobIntervals[iLeadIndex]->SetQRSInterval(uana.qrs);
	//	poGlobIntervals[iLeadIndex]->SetQTInterval(uana.qt);
	//	poGlobIntervals[iLeadIndex]->SetQTCInterval(uana.qtc);

	//	poGlobDurations[iLeadIndex]->SetPduration(uana.pd);
//		EDSTrace3("Set Duration Value%f\n",uana.pd,0,0,0,0);
	System.out.println(AppLog.appLogTag+"Set Duration Value "+uanarObject.pd);
	}*/

    }
}

