package com.artem.artemecgdevice.helper.interpretation_unoptimized;

import android.util.Log;

import java.util.ArrayList;


public class QRSUnOptimized {
    public static int msTotalQRSComplex = 0;
    int counter = 0;
    double commonhret;
    int val = 0, iHistoryDataSize = 0, iDone0, iPositiveAt = 0, iNegativeAt = 0, iPosQrsCount = 0;
    float iCount = 0f;
    int iNegQrsCount = 0, lTotalPosQrs = 0, lTotalNegQrs = 0;
    ArrayList<Integer> iPosQrsLead = new ArrayList<Integer>();
    ArrayList<Integer> iNegQrsLead = new ArrayList<Integer>();
    ArrayList<Integer> iQrsLead = new ArrayList<Integer>();
    ArrayList<EcgsLeadDataOld> msAnaDataDifference = new ArrayList<EcgsLeadDataOld>();
    boolean iDone;
    int TOTAL_lEADS = 12;
    ArrayList<NegativelPositiveQrs> NParray = new ArrayList<NegativelPositiveQrs>();
    ArrayList<Integer> msTraceRhythmLeads = new ArrayList<Integer>();
    double[] msAnalysisArray;
    ArrayList<Boolean> msTraceQrs = new ArrayList<Boolean>();
    boolean mbMonoPhasicLeads = true;
    ArrayList<Double> msAbsoluteAnaDataDifference = new ArrayList<Double>();
    ArrayList<Double> msAnaPoints = new ArrayList<Double>();
    ArrayList<Double> msAnaRhythmCheck = new ArrayList<Double>();
    double minflatv;
    int msTraceAllQrst;
    ArrayList<Double> mlMedDataSummation = new ArrayList<Double>();
    double msFault;
    double msWidth;
    double msMiddlePoint;
    float msRRInterval;
    double msStAmplitude;
    double msStSlope;
    ArrayList<Double> miMedData = new ArrayList<Double>();
    ArrayList<Double> mcPoints = new ArrayList<Double>();
    ArrayList<Double> msQPoint = new ArrayList<Double>();
    ArrayList<Double> msMaximumPoint = new ArrayList<Double>();
    ArrayList<Double> msPosPoint = new ArrayList<Double>();
    ArrayList<Double> msNegPoint = new ArrayList<Double>();
    ArrayList<Boolean> msQrsCheck = new ArrayList<Boolean>();
    double[] MedianDataDetailsObject;
    boolean giLog = false;
    AnalysisSetup moAnaSetup;
    boolean iQrsDet = false;
    ArrayList<MedianDataDetails> moMedDataDetails = new ArrayList<MedianDataDetails>();
    int msPostJpoint;
    boolean mbOk = false;
    int msMinRRInterval;
    int msMaxRRInterval;
    float msHeartRate, msTotalPVC, msQRSWidth, msStartOfQRSComplex;
    Axis opAxis = new Axis(0, 0, 0);
    String LOG_TAG = "QRS_LOGS";
    EcgsLeadDataOld[] samples2400;

    public EcgsLeadDataOld[] _5000TO2400(EcgsLeadDataOld[] data10sec) throws Exception {
        EcgsLeadDataOld[] Outputarray = new EcgsLeadDataOld[2400];
        if (data10sec.length != 0) {
            for (int i = 0; i < data10sec.length; i++) {
                if (i % 2 != 0) {
                    if (i % 25 != 0) {
                        Outputarray[counter++] = data10sec[i];
                    }
                }
            }

        }
        return Outputarray;
    }

    public ArrayList<EcgsLeadDataOld> _2400TO800(EcgsLeadDataOld[] data10sec) throws Exception {
        ArrayList<EcgsLeadDataOld> Outputarray = new ArrayList<EcgsLeadDataOld>();
        if (data10sec.length != 0) {
            for (int i = 0; i <= data10sec.length; i++) {
                if (i % 2 != 0) {
                    if (i % 3 != 0) {
                        if (i % 20 != 0) {
                            Outputarray.add(data10sec[i]);
                        }
                    }
                }
            }

        }
        return Outputarray;
    }

    public void _init(EcgsLeadDataOld[] _12leadArray5000) throws Exception {
        samples2400 = _5000TO2400(_12leadArray5000);
        iHistoryDataSize = samples2400.length;
        msFault = 0;
        msWidth = 0;
        msMiddlePoint = 0;
        msRRInterval = 0;
        msStAmplitude = 0;
        msStSlope = 0;
        for (int i = 0; i < Constant.MAX_MED_WIDTH; i++) {

            miMedData.add((double) 0);
            mcPoints.add((double) 0);
        }
        for (int i = 0; i < iHistoryDataSize; i++) {

            msAnaPoints.add((double) 0);
            msAnaRhythmCheck.add((double) 0);
            msAbsoluteAnaDataDifference.add((double) 0);
            msQPoint.add((double) 0);
        }
        for (int i = 0; i < Constant.MAX_MED_WIDTH; i++) {
            //mlMedDataSummation[i] = 0;
            mlMedDataSummation.add(0d);
        }
        for (int i = 0; i < Constant.TOTAL_LEADS; i++) {
            msTraceQrs.add(false);
        }
        for (int i = 0; i < Constant.TOTAL_LEADS; i++) {
            moMedDataDetails.add(new MedianDataDetails(0, 0, 0, 0, 0, false, 0));
        }
        for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
            msTraceRhythmLeads.add(0);

        }
        for (int i = 0; i < Constant.MAX_QRS_COUNT; i++) {
            msMaximumPoint.add((double) 0);
            msQPoint.add((double) 0);
            msPosPoint.add((double) 0);
            msNegPoint.add((double) 0);
            msQrsCheck.add(false);
        }

    }

    public InterpretationResultOld findPositiveNegativeQrs() {
        EcgsLeadDataOld[] msAnalysisArray = samples2400;
        int i;
        msAnaDataDifference.add(new EcgsLeadDataOld(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0));
        moAnaSetup = new AnalysisSetup(Constant.POSTJ_POINT);
        for (int j = 1; j < iHistoryDataSize; j++) {
            EcgsLeadDataOld a = msAnalysisArray[j];
            EcgsLeadDataOld b = msAnalysisArray[j - 1];
            msAnaDataDifference.add(getdiff(a, b));

        }
        for (i = 0; i < Constant.TOTAL_LEADS; i++) {
            int Lead = (i + 1);
            NegativelPositiveQrs nPObject = QRSdetection(msAnaDataDifference, Lead, i);
            NParray.add(nPObject);
        }
        iQrsDet = true; // put is daynamic when you select rehem or Auto
        if (iQrsDet) {
            rs_qs_wave_detection_auto(msAnalysisArray, i);
        }
        if (iQrsDet = false) {
            //module.exports.qs_wave_detection_RHYTHM(i);
        }
        FindQRSComplex(msAnalysisArray);
        for (i = 0; i < Constant.TOTAL_LEADS; i++) {
            int Lead = i + 1;
            if (giLog) {
                Log.d(LOG_TAG, String.valueOf('L' + Lead));
            }
            findMedianData(Lead, msAnalysisArray, i);

        }
        dynamicMedianSelection();
        return DetailedAnalysis(msAnalysisArray);

    }

    public NegativelPositiveQrs QRSdetection(ArrayList<EcgsLeadDataOld> msAnaDataDifference, int LNo, int i) {
        boolean giLog = false;
        iCount = 0;
        ArrayList<Float> lPositiveQrs = new ArrayList<Float>();
        ArrayList<Float> lNegativeQrs = new ArrayList<Float>();
        int k = 0, l = 0;
        lPositiveQrs.add(0F);
        lNegativeQrs.add(0F);
        for (int j = 0; j < iHistoryDataSize; j++) {
            if (Math.abs(msAnaDataDifference.get(j).getvalueByLeadname(LNo)) >= Constant.AQRSTHRESH) {     //AQRSTHRESH=102
                iDone = false;
                for (k = j; !iDone && k < (iHistoryDataSize - Constant.AQRSPAUSE); k++) { //AQRSPAUSE=40
                    for (l = 0; l < Constant.AQRSPAUSE && Math.abs(msAnaDataDifference.get(k + l).getvalueByLeadname(LNo)) < Constant.AQRSTHRESH; l++) {    //AQRSTHRESH=102
                    }
                    if (l == Constant.AQRSPAUSE) { //AQRSPAUSE=40
                        iDone = true;
                    }
                }
                if (giLog) {
                    Log.d(LOG_TAG, "Found AQRSTHRESH at '" + j + "' Width  '" + (k - j) + "'");
                }
                //AQRSWIDMIN=10  AQRSWIDMAX=40
                if (iDone && (k - j) > Constant.AQRSWIDMIN && (k - j) < Constant.AQRSWIDMAX) {
                    //AQRSWIDMIN=10  AQRSWIDMAX= 40
                    if (giLog) {
                        Log.d(LOG_TAG, "Width Criteria Satisfied");
                    }
                    iPositiveAt = iNegativeAt = j;
                    for (l = j + 1; l < k; l++) {
                        if (msAnaDataDifference.get(iPositiveAt).getvalueByLeadname(LNo) < msAnaDataDifference.get(l).getvalueByLeadname(LNo)) {
                            iPositiveAt = l;
                        }
                        if (msAnaDataDifference.get(iNegativeAt).getvalueByLeadname(LNo) > msAnaDataDifference.get(l).getvalueByLeadname(LNo)) {
                            iNegativeAt = l;
                        }
                    }
                    if (giLog) {

                        Log.d(LOG_TAG, "PostiveAt '" + iPositiveAt + "' NegativeAt '" + iNegativeAt + "'");
                    }
                    if (iPositiveAt < iNegativeAt) {
                        lPositiveQrs.set(0, lPositiveQrs.get(0) + msAnaDataDifference.get(iPositiveAt).getvalueByLeadname(LNo));

                    } else {
                        lNegativeQrs.set(0, lNegativeQrs.get(0) + Math.abs(msAnaDataDifference.get(iNegativeAt).getvalueByLeadname(LNo)));
                    }
                    iCount++;
                    j = k + Constant.AQRSPAUSE - 1;
                } else {
                    j = k;
                }
            }
        }
        if (iCount != 0) {
            lPositiveQrs.set(0, lPositiveQrs.get(0) / iCount);
            lNegativeQrs.set(0, lNegativeQrs.get(0) / iCount);

            if (giLog) {
                Log.d(LOG_TAG, String.valueOf(iCount));
            }
        } else {
        }
        if (giLog) {
            Log.d(LOG_TAG, "Count '" + iCount + "' lPositiveQrs '" + lPositiveQrs.get(0) + "' lNegativeQrs '" + lNegativeQrs.get(0) + "'");
        }
        return new NegativelPositiveQrs(lNegativeQrs.get(0), lPositiveQrs.get(0));
    }

    public EcgsLeadDataOld getdiff(EcgsLeadDataOld a, EcgsLeadDataOld b) {
        return new EcgsLeadDataOld(getabsvalue(a.getL1() - b.getL1()), getabsvalue(a.getL2() - b.getL2()), getabsvalue(a.getL3() - b.getL3()), getabsvalue(a.getL4() - b.getL4()), getabsvalue(a.getL5() - b.getL5()), getabsvalue(a.getL6() - b.getL6()), getabsvalue(a.getL7() - b.getL7()), getabsvalue(a.getL8() - b.getL8()), getabsvalue(a.getL9() - b.getL9()), getabsvalue(a.getL10() - b.getL10()), getabsvalue(a.getL11() - b.getL11()), getabsvalue(a.getL12() - b.getL12()));
    }

    public int getabsvalue(int value) {
        int returnval = Math.abs(value) < Constant.AQRSTHRESH ? 0 : value;
        return returnval;
    }


    public void rs_qs_wave_detection_auto(EcgsLeadDataOld[] msAnalysisArray, int k) {
        giLog = false;
        lTotalPosQrs = 0;
        iPosQrsCount = 0;
        Log.d(LOG_TAG, "rs_qs_wave_detection_auto");
        for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
            iPosQrsLead.add(-1);
            val = 0;
            for (int j = 0; j < Constant.TOTAL_LEADS; j++) {
                NegativelPositiveQrs NParrayObject = NParray.get(j);
                if (giLog) {
                    Log.d(LOG_TAG, "RS wave lPositiveQrs['" + j + "']='" + NParrayObject.getP() + "'");
                }
                if (val < NParrayObject.getP()) {

                    val = (int) NParrayObject.getP();
                    iPosQrsLead.set(i, j);
                }
            }
            if (giLog) {
                Log.d(LOG_TAG, "RS wave val= '" + val + "'");
            }
            if (val > 0) {
                if (giLog) {
                    Log.d(LOG_TAG, "Found '" + iPosQrsLead.get(i) + "', PositiveQRS is '" + val + "'");
                }
                lTotalPosQrs += val;
                NParray.get(iPosQrsLead.get(i)).setP(0);
                iPosQrsCount++;
            }
        }
        if (giLog) {
            Log.d(LOG_TAG, "TotalPosQRS '" + lTotalPosQrs + "' PosQRSCount '" + iPosQrsCount + "'");
        }
        Log.d(LOG_TAG, "QS wave detection");
        lTotalNegQrs = 0;
        iNegQrsCount = 0;
        for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
            iNegQrsLead.add(i, -1);
            val = 0;
            for (int j = 0; j < Constant.TOTAL_LEADS; j++) {
                NegativelPositiveQrs nObject = NParray.get(j);
                if (giLog) {
                    Log.d(LOG_TAG, "QS wave lNegativeQrs['" + j + "']='" + nObject.getN() + "'");
                }
                if (val < nObject.getN()) {
                    val = (int) nObject.getN();
                    //iNegQrsLead[i] = j;
                    iNegQrsLead.set(i, j);
                }
            }
            if (giLog) {
                Log.d(LOG_TAG, "QS wave val='" + val + "'");
            }
            if (val > 0) {
                if (giLog) {
                    Log.d(LOG_TAG, "Found '" + iNegQrsLead.get(i) + "' NegativeQRS is '" + val + "'");
                }
                lTotalNegQrs += val;
                NParray.get(iNegQrsLead.get(i)).setN(0);
                iNegQrsCount++;
            }
        }
        if (giLog) {
            Log.d(LOG_TAG, "TotalNegQRS '" + lTotalNegQrs + "' NegQRSCount '" + iNegQrsCount + "'");
        }
        if (iPosQrsCount == Constant.TOTAL_RHYTHM_LEADS && iNegQrsCount == Constant.TOTAL_RHYTHM_LEADS) {
            if (giLog) {
                Log.d(LOG_TAG, "(1) iPosQrsCount= '" + iPosQrsCount + "' iNegQrsCount= '" + iNegQrsCount + "'");
            }
            if (lTotalPosQrs > lTotalNegQrs) {
                if (giLog) {
                    Log.d(LOG_TAG, "(1-1) lTotalPosQrs='" + lTotalPosQrs + "'\tlTotalNegQrs='" + lTotalNegQrs + "'");
                    Log.d(LOG_TAG, "Equal count, RS wins");
                }
                for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
                    //iQrsLead[i] = iPosQrsLead[i];
                    iQrsLead.add(iPosQrsLead.get(i));
                }
                msTraceAllQrst = (int) ((lTotalPosQrs > Constant.AQRSTALL) ? lTotalPosQrs : 0);
            } else {
                if (giLog) {
                    Log.d(LOG_TAG, "(1-2) lTotalPosQrs='" + lTotalPosQrs + "'\tlTotalNegQrs='" + lTotalNegQrs + "'");
                    Log.d(LOG_TAG, "Equal count, QS wins");
                }
                for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
                    //iQrsLead[i] = iNegQrsLead[i];
                    iQrsLead.add(iNegQrsLead.get(i));
                }
                msTraceAllQrst = (int) ((lTotalNegQrs > Constant.AQRSTALL) ? lTotalNegQrs : 0);
            }
        } else if (iPosQrsCount == Constant.TOTAL_RHYTHM_LEADS && iNegQrsCount < Constant.TOTAL_RHYTHM_LEADS) {
            if (giLog) {
                Log.d(LOG_TAG, "(2) iPosQrsCount='" + iPosQrsCount + "'\tiNegQrsCount='" + iNegQrsCount + "'");
                Log.d(LOG_TAG, "RS wins");
            }

            for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
                //iQrsLead[i] = iPosQrsLead[i];
                iQrsLead.add(iPosQrsLead.get(i));
            }
            msTraceAllQrst = (int) ((lTotalPosQrs > Constant.AQRSTALL) ? lTotalPosQrs : 0);
        } else if (iPosQrsCount < Constant.TOTAL_RHYTHM_LEADS && iNegQrsCount == Constant.TOTAL_RHYTHM_LEADS) {
            if (giLog) {
                Log.d(LOG_TAG, "(3) iPosQrsCount='" + iPosQrsCount + "'\tiNegQrsCount='" + iNegQrsCount + "'");
                Log.d(LOG_TAG, "QS wins");
            }
            for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
                //iQrsLead[i] = iNegQrsLead[i];
                iQrsLead.add(iNegQrsLead.get(i));
            }
            msTraceAllQrst = (int) ((lTotalNegQrs > Constant.AQRSTALL) ? lTotalNegQrs : 0);
        } else {
            if (giLog) {
                Log.d(LOG_TAG, "(4) iPosQrsCount='" + iPosQrsCount + "'\tiNegQrsCount='" + iNegQrsCount + "'");
                Log.d(LOG_TAG, "No luck, default Rhythm leads selected");
            }
            for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
                //iQrsLead[i] = msTraceRhythmLeads[i];
                iQrsLead.add(Integer.parseInt(msTraceRhythmLeads.get(i).toString()));
            }
            msTraceAllQrst = 0;
        }
        int iAnaLeads = Constant.TOTAL_RHYTHM_LEADS;
        for (int i = 1; i < iHistoryDataSize; i++) {
            val = 0;
            for (int j = 0; j < Constant.TOTAL_RHYTHM_LEADS; j++) {
                int LNumber = (iQrsLead.get(j) + 1);

                val += msAnalysisArray[i].getvalueByLeadname(LNumber) - msAnalysisArray[i - 1].getvalueByLeadname(LNumber);
                //val += msAnalysisArray[i]["L"+LNumber] - msAnalysisArray[i-1]["L"+LNumber]; //TODO vipul need to define
                if (j == 1) {

                }
            }
            msAnaDataDifference.get(i).setL1(val / iAnaLeads);
            msAnaDataDifference.get(i).setL2(val / iAnaLeads);
            msAnaDataDifference.get(i).setL3(val / iAnaLeads);
            msAnaDataDifference.get(i).setL4(val / iAnaLeads);
            msAnaDataDifference.get(i).setL5(val / iAnaLeads);
            msAnaDataDifference.get(i).setL6(val / iAnaLeads);
            msAnaDataDifference.get(i).setL7(val / iAnaLeads);
            msAnaDataDifference.get(i).setL8(val / iAnaLeads);
            msAnaDataDifference.get(i).setL9(val / iAnaLeads);
            msAnaDataDifference.get(i).setL10(val / iAnaLeads);
            msAnaDataDifference.get(i).setL11(val / iAnaLeads);
            msAnaDataDifference.get(i).setL12(val / iAnaLeads);


        }


        for (int i = 0; i < Constant.TOTAL_LEADS; i++) {
            msTraceQrs.add(false);

        }
        for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
            msTraceQrs.add((int) iQrsLead.get(i), true);
        }
    }


    public void FindQRSComplex(EcgsLeadDataOld[] msAnalysisArray) {
        int i = 0, j = 0, k = 0, iEndPoint = 0, a = 0;
        int iCuts = 0;
        int iMaximumValue = 0, iMaximumValueAt = 0, iQpointAt = 0, iJpointAt = 0, iAverageQpointAt = 0, iAverageJpointAt = 0, iCount = 0, minflatv = 0;
        int iFirst_Q_Point = 0, iLast_Q_Point = 0, iHeartRateCount = 0, iPVC_Count = 0, iRegular_Rhythm = 0, iIrregular_Rhythm = 0;
        int iCurrent_Q_Point = 0, iPrevious_Q_Point = 0, iRR_Interval_Summation = 0, iTotal_RR_Intervals = 0;
        int iPosition1 = 0, iPosition2 = 0, iPosition3 = 0;
        int iDifferenceValue = 0;
        ArrayList<Float> iQRS_Points = new ArrayList<Float>();
        int iHistoryDataSize = 2400;//not define_vipul
        minflatv = (msTraceAllQrst != 0) ? msTraceAllQrst / 30 : Constant.MINFLATV;    // MODI//MINFLATV=28 _vipul
        int iThresholdQRSValue = Constant.THRESHOLD_QRS_VALUE;//THRESHOLD_QRS_VALUE=51_vipul
        boolean giLog = false;
        int iTotal_QRS_Complexes = 0;
        iHistoryDataSize = msAnalysisArray.length;
        minflatv = (iThresholdQRSValue / 2);
        if (minflatv < Constant.MINFLATV) {
            minflatv = Constant.MINFLATV;
        }
        if (minflatv > Constant.MAXFLATV) {
            minflatv = Constant.MAXFLATV;
        }
        if (giLog) {
            Log.d(LOG_TAG, "msTraceAllQrst='" + msTraceAllQrst + "'\tminflatv='" + minflatv + "'");
        }
        if (giLog) {
            Log.d(LOG_TAG, "Original iThresholdQRSValue='" + iThresholdQRSValue + "'");
        }
        if (giLog) {
            if (mbMonoPhasicLeads) {
                Log.d(LOG_TAG, "Monophasic rhythm leads");
            } else {
                Log.d(LOG_TAG, "Biphasic rhythm leads");
            }
        }
        do {
            iCuts = 0;
            for (i = 0; i < iHistoryDataSize; i++) {
                if (mbMonoPhasicLeads) {

                    iDifferenceValue = msAnaDataDifference.get(i).getL1();


                } else {
                    iDifferenceValue = Integer.parseInt(msAbsoluteAnaDataDifference.get(i).toString());
                }
                if (iDifferenceValue > iThresholdQRSValue) {
                    iCuts++;
                    i = i + Constant.MAXIMUM_QRS_WIDTH;//MAXIMUM_QRS_WIDTH=40 _vipul
                }


            }
            if (iThresholdQRSValue > 100) {
                iThresholdQRSValue -= 20;
            } else if (iThresholdQRSValue <= 100 && iThresholdQRSValue > 50) {
                iThresholdQRSValue -= 15;
            } else {
                iThresholdQRSValue -= 10;
            }
            if (giLog) {
                Log.d(LOG_TAG, "Number of cuts='" + iCuts + "'");
            }
        } while (iCuts < 5 && iThresholdQRSValue > 30);//End of do andwhile_vipul
        if (iCuts >= 5) {
            minflatv = (iThresholdQRSValue / 2);
            if (minflatv < Constant.MINFLATV) {
                minflatv = Constant.MINFLATV;
            }
            if (minflatv > Constant.MAXFLATV) {
                minflatv = Constant.MAXFLATV;
            }
            if (giLog) {
                Log.d(LOG_TAG, "\n(1) Final iThresholdQRSValue='" + iThresholdQRSValue + "'\n");
            }
            iThresholdQRSValue = (int) ((iThresholdQRSValue) * (0.9));
            if (iThresholdQRSValue <= minflatv) {
                iThresholdQRSValue = minflatv + 1;
            }
            if (giLog) {
                Log.d(LOG_TAG, "\n(2) Final iThresholdQRSValue='" + iThresholdQRSValue + "'\n");
            }
            iAverageQpointAt = iAverageJpointAt = iCount = 0;
            iRegular_Rhythm = iIrregular_Rhythm = 0;
            msTotalQRSComplex = 0;
            iCurrent_Q_Point = -1;
            iFirst_Q_Point = iLast_Q_Point = -1;
            msMinRRInterval = iHistoryDataSize;
            msMaxRRInterval = 0;
            iHeartRateCount = iPVC_Count = 0;
            iRR_Interval_Summation = 0;
            iTotal_RR_Intervals = 0;
            iPosition1 = 0;
            iPosition2 = 0;
            iPosition3 = 0;
            for (i = 0; i < iHistoryDataSize; i++) {
                msAnaPoints.set(i, 0d);
                msAnaRhythmCheck.set(i, 0d);
            }
            for (i = 0; i < Constant.MAX_QRS_COUNT; i++) {
                msQPoint.add(0d);
            }
            for (i = 0; i < iHistoryDataSize; i++) {
                if (mbMonoPhasicLeads) {
                    iDifferenceValue = msAnaDataDifference.get(i).getL1();
                } else {
                    iDifferenceValue = Integer.parseInt(msAbsoluteAnaDataDifference.get(i).toString());
                }
                if (iDifferenceValue > iThresholdQRSValue) {
                    iMaximumValue = iDifferenceValue;
                    iMaximumValueAt = i;
                    if (giLog) {
                        Log.d(LOG_TAG, "\nOld Maximum value='" + iMaximumValue + "'\tMaximum Value At='" + iMaximumValueAt + "'\n");
                    }
                    iEndPoint = i + Constant.MAXIMUM_QRS_WIDTH;
                    if (msAnaDataDifference.get(i).getvalueByLeadname(i) >= 0) {
                        for (j = i + 1; j < iHistoryDataSize && j < iEndPoint && msAnaDataDifference.get(j).getvalueByLeadname(j) > iThresholdQRSValue; j++) {
                            if (mbMonoPhasicLeads) {
                                iDifferenceValue = msAnaDataDifference.get(j).getvalueByLeadname(j);
                            } else    //indicates biphasic rhythm leads
                            {
                                iDifferenceValue = msAbsoluteAnaDataDifference.get(j).intValue();
                            }
                            if (iMaximumValue < iDifferenceValue) {
                                //iMaximumValue = msAbsoluteAnaDataDifference[j];
                                iMaximumValue = iDifferenceValue;
                                iMaximumValueAt = j;
                            }
                        }
                    } else {
                        for (j = i + 1; j < iHistoryDataSize && j < iEndPoint && msAnaDataDifference.get(j).getvalueByLeadname(j) < (-1 * iThresholdQRSValue); j++) {
                            if (mbMonoPhasicLeads) {
                                iDifferenceValue = msAnaDataDifference.get(j).getvalueByLeadname(j);
                            } else {
                                iDifferenceValue = (msAbsoluteAnaDataDifference.get(j).intValue());
                            }
                            if (iMaximumValue < iDifferenceValue) {
                                iMaximumValue = iDifferenceValue;
                                iMaximumValueAt = j;
                            }
                        }
                    }
                    if (giLog) {
                        Log.d(LOG_TAG, "\nNew Maximum value='" + iMaximumValue + "'\tMaximum Value At='" + iMaximumValueAt + "'\n");
                    }
                    iQpointAt = iJpointAt = -1;
                    iEndPoint = iMaximumValueAt - Constant.MAXIMUM_QRS_WIDTH;
                    if (iEndPoint < Constant.MINFLATH) {
                        iEndPoint = Constant.MINFLATH;
                    }
                    for (j = iMaximumValueAt; j > iEndPoint && iQpointAt < 0; j--) {
                        for (k = 0; k < Constant.MINFLATH && (a = Math.abs(msAnaDataDifference.get(j - k).getL1())) < minflatv; k++)//TODO Change by Vipul
                        {
                        }
                        if (k == Constant.MINFLATH) {
                            iQpointAt = j;
                        } else {
                        }
                    }
                    if (giLog) {
                        Log.d(LOG_TAG, "\nGot the Q point At='" + iQpointAt + "'\n");
                    }
                    if (iQpointAt >= 0) {
                        iJpointAt = -1;
                        iEndPoint = iMaximumValueAt + Constant.MAXIMUM_QRS_WIDTH;//MAXIMUM_QRS_WIDTH=40
                        if (iEndPoint > (iHistoryDataSize - Constant.MINFLATH)) {
                            iEndPoint = iHistoryDataSize - Constant.MINFLATH;
                        }
                        for (j = iMaximumValueAt; j < iEndPoint && iJpointAt < 0; j++) {
                            for (k = 0; k < Constant.MINFLATH && (a = Math.abs(msAnaDataDifference.get(j + k).getL1())) < minflatv; k++) { //TODO Change by Vipul
                                //for( var k = 0; k < Constant.MINFLATH && msAbsoluteAnaDataDifference[j+k] < minflatv; k++){
                            }
                            if (k == Constant.MINFLATH) {
                                iJpointAt = j;
                            } else {
                            }
                        }
                        if (giLog) {
                            Log.d(LOG_TAG, "\nGot the J point At='" + iJpointAt + "'\n");
                        }
                    }
                    if (iQpointAt >= 0 && iJpointAt >= 0 && (iJpointAt - iQpointAt) > Constant.MINIMUM_QRS_WIDTH) {
                        msAnaPoints.set(iMaximumValueAt, (double) Constant.MAXIMUM_POINT);//MAXIMUM_POINT=2 _vipul
                        if ((iJpointAt - iQpointAt) < Constant.NORMAL_QRS_WIDTH) {
                            iAverageQpointAt += iMaximumValueAt - iQpointAt;
                            iAverageJpointAt += iJpointAt - iMaximumValueAt;
                            iCount++;
                            msAnaRhythmCheck.set(i, 1d);
                        } else if ((iJpointAt - iQpointAt) < Constant.MAXIMUM_QRS_WIDTH) {
                            msAnaRhythmCheck.set(i, 2d);
                            iPVC_Count++;
                        } else {
                            msAnaRhythmCheck.set(i, 1d);
                        }
                        if (iPrevious_Q_Point > 0) {
                            iCurrent_Q_Point = iQpointAt;
                            if (giLog) {
                                Log.d(LOG_TAG, "\nFirst iCurrent_Q_Point ='" + iCurrent_Q_Point + "'\tiPrevious_Q_Point='" + iPrevious_Q_Point + "'\tdifference='" + (iCurrent_Q_Point - iPrevious_Q_Point) + "'\n");
                            }
                            if ((iCurrent_Q_Point - iPrevious_Q_Point) < Constant.MAXIMUM_RR_INTERVAL && (iCurrent_Q_Point - iPrevious_Q_Point) > Constant.MINIMUM_RR_INTERVAL) {
                                iRR_Interval_Summation += (iCurrent_Q_Point - iPrevious_Q_Point);
                                iTotal_RR_Intervals++;
                                if (giLog) {
                                    Log.d(LOG_TAG, "\nsecond iCurrent_Q_Point ='" + iCurrent_Q_Point + "'\tiPrevious_Q_Point='" + iPrevious_Q_Point + "'\tdifference='" + (iCurrent_Q_Point - iPrevious_Q_Point) + "'\tiRR_Interval_Summation='" + iRR_Interval_Summation + "'\tiTotal_RR_Intervals='" + iTotal_RR_Intervals + "'\n");
                                }
                            }
                            iPrevious_Q_Point = iCurrent_Q_Point;
                        } else {
                            iPrevious_Q_Point = iQpointAt;
                        }
                        i = iJpointAt + (Constant.MAXIMUM_QRS_WIDTH / 2);  // Put i ahead of current QRS
                        // Also skip T wave.
                        if (giLog) {
                            Log.d(LOG_TAG, "\n\n New value of i ='" + i + "'\tiJpointAt = '" + iJpointAt + "'\n\n");
                        }

                    }
                }
            }
        } else {
            msHeartRate = msTotalPVC = 0;
            msRRInterval = 0;
        }
        if (giLog) {
            Log.d(LOG_TAG, "\n\nNow calculating msTotalQRSComplex\n\n");
        }
        if (iCount > 0) {
            iAverageQpointAt = ((iAverageQpointAt / iCount) + 1) + 3;
            iAverageJpointAt = (iAverageJpointAt / iCount + 1) + 3;
            msQRSWidth = iAverageQpointAt + iAverageJpointAt;
            msStartOfQRSComplex = iAverageQpointAt;
            int val = Constant.MINIMUM_RR_INTERVAL; //MINIMUM_RR_INTERVAL=56_vipul

            for (i = 0; i < 50; i++) {
                iQRS_Points.add(0f);
            }
            if (giLog) {
                Log.d(LOG_TAG, "\n\nOriginal Peak points\n\n");
                giLog = false;
                for (i = 0; i < iHistoryDataSize; i++) {
                    if (msAnaPoints.get(i) == Constant.MAXIMUM_POINT) {
                    } else {
                    }
                }
            }
            for (i = 0; i < iHistoryDataSize; i++) {

                if (msAnaPoints.get(i) == Constant.MAXIMUM_POINT) {
                    iQRS_Points.set(iTotal_QRS_Complexes, (float) i);

                    iTotal_QRS_Complexes++;
                }
            }
            if (giLog) {
                Log.d(LOG_TAG, "\nFinal iTotal_QRS_Complexes ='" + iTotal_QRS_Complexes + "'\n");
            }
            iTotal_QRS_Complexes = 0;
            for (i = 0; i < iHistoryDataSize; i++) {
                if (msAnaPoints.get(i) == Constant.MAXIMUM_POINT) {
                    if (iTotal_QRS_Complexes != 0) {
                        if ((iQRS_Points.get(iTotal_QRS_Complexes) - iQRS_Points.get(iTotal_QRS_Complexes - 1)) > val) {
                            if ((i - iAverageQpointAt) >= 0 && (i + iAverageJpointAt) < iHistoryDataSize && msTotalQRSComplex < Constant.MAX_QRS_COUNT) {

                                msAnaPoints.set(i - iAverageQpointAt, (double) Constant.POINT_Q);
                                msAnaPoints.set(i + iAverageJpointAt, (double) Constant.POINT_J);
                                msQPoint.set(msTotalQRSComplex, (double) (i - iAverageQpointAt));
                                if (giLog) {
                                    Log.d(LOG_TAG, "\n(1) iQRS_Points['" + iTotal_QRS_Complexes + "'] = '" + iQRS_Points.get(iTotal_QRS_Complexes) + "'\tiQRS_Points['" + (iTotal_QRS_Complexes - 1) + "'] = '" + iQRS_Points.get(iTotal_QRS_Complexes - 1) + "'\tand their difference='" + (iQRS_Points.get(iTotal_QRS_Complexes) - iQRS_Points.get(iTotal_QRS_Complexes - 1)) + "'\n");
                                }
                                if (giLog) {
                                    Log.d(LOG_TAG, "\nFirst (i-iAverageQpointAt) = '" + (i - iAverageQpointAt) + "," + (i + iAverageJpointAt) + "'\t(i+iAverageJpointAt) = %d\n");
                                }
                                msTotalQRSComplex++;
                                if (giLog) {
                                    Log.d(LOG_TAG, "\nFirst msTotalQRSComplex = '" + msTotalQRSComplex + "'\n");
                                }
                            } else {
                                if (giLog) {
                                    Log.d(LOG_TAG, "\nsecond (i-iAverageQpointAt) = '" + (i - iAverageQpointAt) + "'\t(i+iAverageJpointAt) = '" + (i + iAverageJpointAt) + "'\n");
                                }
                                msAnaPoints.set(i, 0d);
                            }
                        } else {
                            msAnaPoints.set(i, 0d);
                        }
                    } else {
                        if ((i - iAverageQpointAt) >= 0 && (i + iAverageJpointAt) < iHistoryDataSize && msTotalQRSComplex < Constant.MAX_QRS_COUNT) {


                            msAnaPoints.set(i - iAverageQpointAt, (double) Constant.POINT_Q);
                            msAnaPoints.set(i + iAverageJpointAt, (double) Constant.POINT_J);
                            msQPoint.set(msTotalQRSComplex, (double) (i - iAverageQpointAt));

                            msTotalQRSComplex++;
                            if (giLog) {
                                Log.d(LOG_TAG, "\nSecond msTotalQRSComplex = '" + msTotalQRSComplex + "'\n");
                            }
                        } else {
                            msAnaPoints.set(i, 0d);
                        }
                    }
                    iTotal_QRS_Complexes++;
                }
            }
        }
        if (iTotal_RR_Intervals >= 1) {
            msRRInterval = (float) iRR_Interval_Summation / (float) iTotal_RR_Intervals;
            if (msRRInterval < Constant.MAX_MED_WIDTH) {
                ////////// Formula of calculation of Heart Rate.////////////

                msHeartRate = 60 * Constant.TEAK_PER_SECOND / msRRInterval;
                msTotalPVC = iPVC_Count * (60 / Constant.TOTAL_ANALYSIS_TIME);

                Log.d(LOG_TAG, "\n\nmsRRInterval = '" + msRRInterval + "'\tiRR_Interval_Summation = '" + iRR_Interval_Summation + "'\tiTotal_RR_Intervals = '" + iTotal_RR_Intervals + "'\tmsTotalQRSComplex = '" + msTotalQRSComplex + "'\n\n");

            } else {
                msHeartRate = msTotalPVC = 0;
                msRRInterval = 0;
            }
        } else {
            msHeartRate = msTotalPVC = 0;
            msRRInterval = 0;
        }
        if (giLog) {
            Log.d(LOG_TAG, "\nmsAnaPoints are as follows\n");
            for (i = 0; i < iHistoryDataSize; i++) {
                if (msAnaPoints.get(i) == Constant.POINT_Q) {
                    Log.d(LOG_TAG, "Q point at '" + i + "'\n\n");
                }
                if (msAnaPoints.get(i) == Constant.MAXIMUM_POINT) {
                    Log.d(LOG_TAG, "Maximum point at '" + i + "'\n\n");
                }
                if (msAnaPoints.get(i) == Constant.POINT_J) {
                    Log.d(LOG_TAG, "J point at '" + i + "'\n\n");
                }
            }
            for (i = 0; i < iHistoryDataSize; i++) {
                if (msAnaPoints.get(i) == Constant.MAXIMUM_POINT) {
                    Log.d(LOG_TAG, "'" + msAnaPoints.get(i) * 20 + "'\n");
                } else {
                    Log.d(LOG_TAG, "'" + msAnaPoints.get(i) * 10 + "'\n");
                }
            }
        }
        commonhret = msHeartRate;

        Log.d(LOG_TAG, "msHeartRate= " + msHeartRate + " iTotal_QRS_Complexes = " + iTotal_QRS_Complexes + " msTotalPVC= " + msTotalPVC + " iTotal_RR_Intervals= " + iTotal_RR_Intervals + " msRRIntervalmsRRInterval= " + msRRInterval);


    }

    public void findMedianData(int iLeadName, EcgsLeadDataOld[] msAnalysisArray, int iLeadNamei) {
        giLog = false;
        int iEndPoint = 0, iMedDataDifference = 0, iPositivePeakPoint = 0, iNegativePeakPoint = 0;
        int iPositiveMinimum = 0, iPositiveMaximum = 0, iNegativeMinimum = 0, iNegativeMaximum = 0;
        int i = 0, j = 0, iIndex = 0, iQrsCount = 0, iCenterPoint = 0, iOffSet = 0;
        int lPositive = 0, lNegative = 0;
        float lSTvalue = 0;
        double dGrad = 0;
        float dDiff = 0, iMedianWidth = 0;
        int iPosition = 0;
        ArrayList<Double> iMedianData = new ArrayList<Double>();
        int sMedianFault = 0;
        int sPostJpoint = 0;
        int s;
        int iHistoryDataSize = msAnalysisArray.length;
        int miRpoint;
        // added by ekta
        if (giLog) {
            Log.d(LOG_TAG, "In FindMedianData for lead " + iLeadName);
        }
        iMedianData.add(0d);
        for (i = 0; i < Constant.MAX_MED_WIDTH; i++) {
            moMedDataDetails.get(iLeadNamei).addMedianPoints(0f);
            iMedianData.add(0d);
        }
        //done
        lPositive = lNegative = 0;
        for (i = 0; i < msTotalQRSComplex; i++) {
            iPositivePeakPoint = iNegativePeakPoint = 0;
            for (j = (int) (msQPoint.get(i) + 1), iEndPoint = (int) (msQPoint.get(i) + msQRSWidth); j <= iEndPoint; j++) {
                iMedDataDifference = msAnalysisArray[j].getvalueByLeadname(iLeadName) - msAnalysisArray[(int) (msQPoint.get(i).intValue())].getvalueByLeadname(iLeadName);

                if (iMedDataDifference > 0) {
                    if (iMedDataDifference > iPositivePeakPoint) {
                        iPositivePeakPoint = iMedDataDifference;
                    }
                } else if (iMedDataDifference < 0) {
                    if (iMedDataDifference < iNegativePeakPoint) {
                        iNegativePeakPoint = iMedDataDifference;
                    }
                } else {
                }
            }
            msPosPoint.set(i, (double) iPositivePeakPoint);
            msNegPoint.set(i, (double) iNegativePeakPoint);
            lPositive += iPositivePeakPoint;
            lNegative += iNegativePeakPoint;
        }

        if (msTotalQRSComplex == 0) {
            lPositive = lPositive;
            lNegative = lNegative;
        } else {
            lPositive = lPositive / msTotalQRSComplex;
            lNegative = lNegative / msTotalQRSComplex;
        }
        iMedDataDifference = lPositive * 2 / 10;
        if (iMedDataDifference < 82) {
            iMedDataDifference = 82; // i.e. 0.1 mV
        }
        iPositiveMinimum = lPositive - iMedDataDifference;
        iPositiveMaximum = lPositive + iMedDataDifference;
        iMedDataDifference = lNegative * 2 / 10;
        if (iMedDataDifference > (-82)) {
            iMedDataDifference = (-82); // i.e. 0.1 mV
        }
        iNegativeMinimum = lNegative + iMedDataDifference;
        iNegativeMaximum = lNegative - iMedDataDifference;
        iMedianWidth = (Constant.MIN_MED_WIDTH > msRRInterval) ? Constant.MIN_MED_WIDTH : msRRInterval;

        for (i = 0; i < msTotalQRSComplex; i++) {
            if ((msQPoint.get(i) - Constant.LEFT_OF_Q_POINT) >= 0 && (msQPoint.get(i) - Constant.LEFT_OF_Q_POINT + iMedianWidth) < iHistoryDataSize) {

                msQrsCheck.set(i, true);
            } else {
                msQrsCheck.set(i, false);
            }
        }
        for (i = 0; i < Constant.MAX_MED_WIDTH; i++) {
            mlMedDataSummation.set(i, 0d);
        }
        iQrsCount = 0;
        if (giLog) {
            Log.d(LOG_TAG, "\n\nmsTotalQRSComplex='" + msTotalQRSComplex + "'\tIn actual analysis\n\n");
        }

        for (i = 0; i < msTotalQRSComplex; i++) {
            if (msQrsCheck.get(i)) {
                iIndex = (int) ((msQPoint.get(i)) - Constant.LEFT_OF_Q_POINT);
                iMedDataDifference = msAnalysisArray[(int) (msQPoint.get(i) + 0)].getvalueByLeadname(iLeadName);

                for (j = 0; j < iMedianWidth; iIndex++, j++) {
                    // TODO casting By vipul solanki
                    iIndex = (iIndex);
                    //	todo gaurav	//	mlMedDataSummation.get(j) += parseInt(msAnalysisArray[iIndex][iLeadName])+parseInt(iMedDataDifference);
                    mlMedDataSummation.set(j, mlMedDataSummation.get(j) + (msAnalysisArray[iIndex].getvalueByLeadname(iLeadName) + iMedDataDifference));
                    if (iLeadNamei == 7) { // Lead I

                    }
                }
                if (giLog) {
                    Log.d(LOG_TAG, "\nData end\n");
                }
                iQrsCount++;
            }
        }

        if (iQrsCount > 0) {
            Double iDisplayOffset;
            for (i = 0; i < iMedianWidth; i++) {

                iMedianData.set(i, (mlMedDataSummation.get(i) / iQrsCount));


            }
            //
            iDisplayOffset = iMedianData.get(Constant.LEFT_OF_Q_POINT);//-(int)0x07FF ;
            dGrad = (double) (iMedianData.get(Math.round((msRRInterval == 0 ? 1 : msRRInterval)) - 1) - (double) iMedianData.get(0)) / (double) msRRInterval;


            iMedianData.set(0, iMedianData.get(0) - iDisplayOffset);

            for (i = 1; i < iMedianWidth; i++) {

                iMedianData.set(i, iMedianData.get(i) - (int) (dGrad * i));

                iMedianData.set(i, iMedianData.get(i) - iDisplayOffset);

            }

            for (i = Math.round(iMedianWidth); i < Constant.MAX_MED_WIDTH; i++) {
                iMedianData.set(i, iMedianData.get(Math.round(iMedianWidth) - 1));

            }
            iPositivePeakPoint = iNegativePeakPoint = (int) Math.round(iMedianData.get(0));
            for (i = 1; i < iMedianWidth; i++) {
                if (iPositivePeakPoint < iMedianData.get(i).intValue()) {
                    iPositivePeakPoint = (int) Math.round(iMedianData.get(i));
                }
                if (iNegativePeakPoint > iMedianData.get(i).intValue()) {
                    iNegativePeakPoint = (int) Math.round(iMedianData.get(i));
                }
            }
            sPostJpoint = moAnaSetup.getMsPostJpoint();
            iPosition = Constant.LEFT_OF_Q_POINT;
            moMedDataDetails.get(iLeadNamei).SetMedianPoints(iPosition, (float) Constant.POINT_Q);
            iPosition = Math.round(Constant.LEFT_OF_Q_POINT + msStartOfQRSComplex);
            miRpoint = iPosition;
            moMedDataDetails.get(iLeadNamei).SetMedianPoints(iPosition, (float) Constant.MAXIMUM_POINT);
            iPosition = Math.round(Constant.LEFT_OF_Q_POINT + msQRSWidth);
            moMedDataDetails.get(iLeadNamei).SetMedianPoints(iPosition, (float) Constant.POINT_J);
            giLog = false;
            if (giLog) {
                Log.d(LOG_TAG, "POINT_J set at '" + (iPosition) + "'\n");
            }
            iMedDataDifference = (sPostJpoint + 1) * 10 * Constant.TEAK_PER_SECOND / 1000;
            iPosition = Math.round(Constant.LEFT_OF_Q_POINT + msQRSWidth + iMedDataDifference);
            moMedDataDetails.get(iLeadNamei).SetMedianPoints(iPosition, (float) Constant.POINT_ST);
            msAnaPoints.set(iPosition, (double) Constant.POINT_ST);//added newly to store POINT_ST value
            lSTvalue = (float) (iMedianData.get(Math.round(Constant.LEFT_OF_Q_POINT + msQRSWidth + iMedDataDifference)) - iMedianData.get(Constant.LEFT_OF_Q_POINT)); // value in mm with 10x
            moMedDataDetails.get(iLeadNamei).setMsStAmplitude((lSTvalue * 500 / 4096));
            if (sPostJpoint > 3) {
                iCenterPoint = Math.round(Constant.LEFT_OF_Q_POINT + msQRSWidth + (iMedDataDifference / 2));
                iOffSet = (20 * Constant.TEAK_PER_SECOND / 1000) + 1;    // 20 msec
                lSTvalue = (float) (iMedianData.get(iCenterPoint + iOffSet) - iMedianData.get(iCenterPoint - iOffSet));
                lSTvalue = lSTvalue * 1000 / 40;
                moMedDataDetails.get(iLeadNamei).setMsStSlope((lSTvalue * 50 / 4096));                    // value in mV/s with 10x
            } else {
                lSTvalue = (float) (iMedianData.get(Math.round(Constant.LEFT_OF_Q_POINT + msQRSWidth + iMedDataDifference)) - iMedianData.get(Math.round(Constant.LEFT_OF_Q_POINT + msQRSWidth)));
                lSTvalue = (int) (lSTvalue * 1000 / (long) ((sPostJpoint + 1) * 10L));
                moMedDataDetails.get(iLeadNamei).setMsStSlope((lSTvalue * 50 / 4096));    // value in mV/s with 10x
            }
            //All Set methods for class CMedianDataDetails
            moMedDataDetails.get(iLeadNamei).setMbOk(true);
            moMedDataDetails.get(iLeadNamei).setMsFault(0);
            moMedDataDetails.get(iLeadNamei).setMsWidth(iMedianWidth);
            moMedDataDetails.get(iLeadNamei).setMsMiddlePoint((iPositivePeakPoint + iNegativePeakPoint) / 2);
            moMedDataDetails.get(iLeadNamei).setMsRRInterval(msRRInterval);
            moMedDataDetails.get(iLeadNamei).SetMedianData(iMedianData);
        } else if ((sMedianFault = Math.round(moMedDataDetails.get(iLeadNamei).getMsFault())) < Constant.MAXFAULT) {
            Double iDisplayOffset;
            iDisplayOffset = iMedianData.get(Constant.LEFT_OF_Q_POINT); // -(int)0x07FF ;
            if (Math.round(msRRInterval) != 0) {
                dGrad = ((iMedianData.get(Math.round(msRRInterval) - 1) - iMedianData.get(0)) / msRRInterval);
            } else {
                dGrad = ((iMedianData.get(Math.round(msRRInterval)) - iMedianData.get(0)) / msRRInterval);
            }

            iMedianData.set(0, (iMedianData.get(0) - iDisplayOffset));
            for (i = 1, dDiff = (float) dGrad; i < iMedianWidth; i++, dDiff += dGrad) {

                iMedianData.set(i, (iMedianData.get(i) - dDiff));
                iMedianData.set(i, iMedianData.get(i) - iDisplayOffset);

            }

            for (i = Math.round(iMedianWidth); i < Constant.MAX_MED_WIDTH; i++) {
                iMedianData.set(i, iMedianData.get((int) (iMedianWidth) - 1));
            }
            iPositivePeakPoint = iNegativePeakPoint = (int) Math.round(iMedianData.get(0));
            for (i = 1; i < iMedianWidth; i++) {
                if (iPositivePeakPoint < iMedianData.get(i)) {
                    iPositivePeakPoint = (int) Math.round(iMedianData.get(i));
                }
                if (iNegativePeakPoint > iMedianData.get(i)) {
                    iNegativePeakPoint = (int) Math.round(iMedianData.get(i));
                }
            }
            moMedDataDetails.get(iLeadNamei).setMbOk(true);
            sMedianFault++;
            moMedDataDetails.get(iLeadNamei).setMsWidth(iMedianWidth);
            moMedDataDetails.get(iLeadNamei).setMsRRInterval(msRRInterval);
        } else {
            moMedDataDetails.get(iLeadNamei).setMbOk(false);
        }

    }

    public void dynamicMedianSelection() {
        giLog = false;
        int i, iDynamicLead;
        ArrayList<Float> iStAmplitude = new ArrayList<Float>();
        ArrayList<Boolean> bDynamicOk = new ArrayList<Boolean>();
        for (i = 0; i < Constant.TOTAL_LEADS; i++) {
            bDynamicOk.add(moMedDataDetails.get(i).isMbOk());
            if (giLog) {
                Log.d(LOG_TAG, "moMedDataDetails[i].GetMedDataCheck();" + moMedDataDetails.get(i).isMbOk());
            }
            iStAmplitude.add(moMedDataDetails.get(i).getMsStAmplitude());
            if (i == 3) {
                iStAmplitude.set(i, (iStAmplitude.get(i) * -1));
            } else {
                iStAmplitude.set(i, iStAmplitude.get(i));
                //iStAmplitude[i] = iStAmplitude[i];
                //todo log
                if (giLog) {
                    Log.d(LOG_TAG, "iStAmplitude[i]" + iStAmplitude.get(i));
                }
            }
        }
        for (i = 0; i < Constant.TOTAL_LEADS && !(bDynamicOk.get(i)); i++) {
            if (i < Constant.TOTAL_LEADS) {
                for (iDynamicLead = i, i = i + 1; i < Constant.TOTAL_LEADS; i++) {
                    if (bDynamicOk.get(i) && iStAmplitude.get(i) < iStAmplitude.get(iDynamicLead)) {
                        iDynamicLead = i;
                        if (giLog) {
                            Log.d(LOG_TAG, "iDynamicLead" + iDynamicLead);
                        }

                    } else {
                    }
                }
            } else {
            }
        }

    }

    public InterpretationResultOld DetailedAnalysis(EcgsLeadDataOld[] msAnalysisArray) {
        giLog = false;
        int iYY = 0, iDD = 0, iMM = 0;
        int siPostJpoint = moAnaSetup.getMsPostJpoint();
        Interpretation1 obj = new Interpretation1();
        obj.InitializeAnalysis(commonhret);
        if (giLog) {
            Log.d(LOG_TAG, "siPostJpoint" + siPostJpoint);
        }

        obj.FillInputData(msAnalysisArray, msAnaPoints, siPostJpoint, iYY);

        return obj.analyse(opAxis);


    }
}
