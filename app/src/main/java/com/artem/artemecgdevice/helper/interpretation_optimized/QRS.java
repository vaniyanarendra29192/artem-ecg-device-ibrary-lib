package com.artem.artemecgdevice.helper.interpretation_optimized;

import android.util.Log;

import java.util.Arrays;

public class QRS {
    FindQRSResultData qrsResultData = new FindQRSResultData();

    public EcgsLeadData[] _5000TO2400(EcgsLeadData[] data10sec) {
        if (data10sec == null || data10sec.length == 0) {
            return new EcgsLeadData[0];
        }
        EcgsLeadData[] output = new EcgsLeadData[2400];
        int counter = 0;
        // Start from 1 since even indices are skipped anyway
        for (int i = 1; i < data10sec.length && counter < 2400; i += 2) {
            // only check %25 for odd indices
            if (i % 25 != 0) {
                output[counter++] = data10sec[i];
            }
        }
        return output;
    }

    public InterpretationResult findInterpretationResult(EcgsLeadData[] _12leadArray5000) {
        qrsResultData.setSamples2400(_5000TO2400(_12leadArray5000));
        EcgsLeadData[] msAnalysisArray = qrsResultData.getSamples2400();
        NegativelPositiveQrs[] negativePositiveQrs = qrsResultData.getNegativePositiveQrs();
        EcgsLeadData[] analysisDifference = qrsResultData.getAnalysisDifference();
        for (int j = 1; j < qrsResultData.getSamples2400().length; j++) {
            analysisDifference[j] = getdiff(msAnalysisArray[j], msAnalysisArray[j - 1]);
        }
        for (int i = 0; i < Constant.TOTAL_LEADS; i++) {
            negativePositiveQrs[i] = calculateNegativelPositiveQrs(analysisDifference, i + 1);
        }
        rs_qs_wave_detection_auto(msAnalysisArray, negativePositiveQrs, analysisDifference);
        FindQRSComplex(msAnalysisArray, analysisDifference);
        return DetailedAnalysis(msAnalysisArray, qrsResultData);

    }

    public NegativelPositiveQrs calculateNegativelPositiveQrs(EcgsLeadData[] msAnaDataDifference, int LNo) {
        float positiveSum = 0f;
        float negativeSum = 0f;
        int qrsCount = 0;

        int length = qrsResultData.getSamples2400().length;

        for (int j = 0; j < length; j++) {
            float value = Math.abs(msAnaDataDifference[j].getvalueByLeadname(LNo));

            // Step 1: detect crossing threshold
            if (value >= Constant.AQRSTHRESH) {
                int k = j;

                // Step 2: advance k until pause satisfied
                while (k < length - Constant.AQRSPAUSE) {
                    int l = 0;
                    while (l < Constant.AQRSPAUSE && Math.abs(msAnaDataDifference[k + l].getvalueByLeadname(LNo)) < Constant.AQRSTHRESH) {
                        l++;
                    }
                    if (l == Constant.AQRSPAUSE) break; // valid QRS region found
                    k++;
                }

                int width = k - j;

                // Step 3: check width limits
                if (width > Constant.AQRSWIDMIN && width < Constant.AQRSWIDMAX) {
                    // Step 4: find peak positive and negative indices
                    int iPositiveAt = j;
                    int iNegativeAt = j;

                    for (int l = j + 1; l < k; l++) {
                        float v = msAnaDataDifference[l].getvalueByLeadname(LNo);
                        if (msAnaDataDifference[iPositiveAt].getvalueByLeadname(LNo) < v) {
                            iPositiveAt = l;
                        }
                        if (msAnaDataDifference[iNegativeAt].getvalueByLeadname(LNo) > v) {
                            iNegativeAt = l;
                        }
                    }
                    // Step 5: accumulate QRS amplitude
                    if (iPositiveAt < iNegativeAt) {
                        positiveSum += msAnaDataDifference[iPositiveAt].getvalueByLeadname(LNo);
                    } else {
                        negativeSum += Math.abs(msAnaDataDifference[iNegativeAt].getvalueByLeadname(LNo));
                    }

                    qrsCount++;
                    j = k + Constant.AQRSPAUSE - 1; // skip ahead to avoid re-detecting
                } else {
                    j = k; // skip invalid
                }
            }
        }

        // Step 6: average values
        float avgPositive = qrsCount > 0 ? positiveSum / qrsCount : 0f;
        float avgNegative = qrsCount > 0 ? negativeSum / qrsCount : 0f;
        return new NegativelPositiveQrs(avgNegative, avgPositive);
    }

    private EcgsLeadData getdiff(EcgsLeadData a, EcgsLeadData b) {
        return new EcgsLeadData(getabsvalue(a.getL1() - b.getL1()), getabsvalue(a.getL2() - b.getL2()), getabsvalue(a.getL3() - b.getL3()), getabsvalue(a.getL4() - b.getL4()), getabsvalue(a.getL5() - b.getL5()), getabsvalue(a.getL6() - b.getL6()), getabsvalue(a.getL7() - b.getL7()), getabsvalue(a.getL8() - b.getL8()), getabsvalue(a.getL9() - b.getL9()), getabsvalue(a.getL10() - b.getL10()), getabsvalue(a.getL11() - b.getL11()), getabsvalue(a.getL12() - b.getL12()));
    }

    public int getabsvalue(int value) {
        return Math.abs(value) < Constant.AQRSTHRESH ? 0 : value;
    }


    public void rs_qs_wave_detection_auto(EcgsLeadData[] msAnalysisArray, NegativelPositiveQrs[] negativePositiveQrs, EcgsLeadData[] msAnaDataDifference) {
        int iNegQrsCount = 0, lTotalPosQrs = 0, lTotalNegQrs = 0, val, iPosQrsCount = 0;
        log("rs_qs_wave_detection_auto");

        int[] iPosQrsLead = new int[Constant.TOTAL_RHYTHM_LEADS];
        int[] iNegQrsLead = new int[Constant.TOTAL_RHYTHM_LEADS];
        int[] iQrsLead = new int[Constant.TOTAL_RHYTHM_LEADS];


        // --- RS wave detection (Positive QRS) ---
        for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
            int[] result = findMaxQrsLead(true, negativePositiveQrs); // returns {leadIndex, maxValue}
            iPosQrsLead[i] = result[0];
            val = result[1];

            if (val > 0) {
                lTotalPosQrs += val;
                negativePositiveQrs[iPosQrsLead[i]].setP(0);
                iPosQrsCount++;
            }
        }
        log("TotalPosQRS = " + lTotalPosQrs + " PosQRSCount = " + iPosQrsCount);
        // --- QS wave detection (Negative QRS) ---
        for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
            int[] result = findMaxQrsLead(false, negativePositiveQrs); // returns {leadIndex, maxValue}
            iNegQrsLead[i] = result[0];
            val = result[1];

            if (val > 0) {
                lTotalNegQrs += val;
                negativePositiveQrs[iNegQrsLead[i]].setN(0);
                iNegQrsCount++;
            }
        }
        log("TotalNegQRS = " + lTotalNegQrs + " NegQRSCount = " + iNegQrsCount);
        // --- Decision Logic ---
        if (iPosQrsCount == Constant.TOTAL_RHYTHM_LEADS && iNegQrsCount == Constant.TOTAL_RHYTHM_LEADS) {
            if (lTotalPosQrs >= lTotalNegQrs) {
                log("Equal count, RS wins");
                iQrsLead = Arrays.copyOf(iPosQrsLead, Constant.TOTAL_RHYTHM_LEADS);
            } else {
                log("Equal count, QS wins");
                iQrsLead = Arrays.copyOf(iNegQrsLead, Constant.TOTAL_RHYTHM_LEADS);
            }
        } else if (iPosQrsCount == Constant.TOTAL_RHYTHM_LEADS) {
            log("RS wins");
            iQrsLead = Arrays.copyOf(iPosQrsLead, Constant.TOTAL_RHYTHM_LEADS);

        } else if (iNegQrsCount == Constant.TOTAL_RHYTHM_LEADS) {
            log("QS wins");
            iQrsLead = Arrays.copyOf(iNegQrsLead, Constant.TOTAL_RHYTHM_LEADS);
        }
        // --- Compute Analysis Differences ---
        int iAnaLeads = Constant.TOTAL_RHYTHM_LEADS;
        for (int i = 1; i < qrsResultData.getSamples2400().length; i++) {
            int diff = 0;
            for (int lead : iQrsLead) {
                int LNumber = lead + 1;
                diff += msAnalysisArray[i].getvalueByLeadname(LNumber) - msAnalysisArray[i - 1].getvalueByLeadname(LNumber);
            }
            msAnaDataDifference[i].setAllLeads(diff / iAnaLeads);
        }
    }

    /**
     * Helper method to find max positive or negative QRS value.
     *
     * @param positive true for Positive QRS, false for Negative QRS
     * @return {leadIndex, maxValue}
     */
    private int[] findMaxQrsLead(boolean positive, NegativelPositiveQrs[] negativePositiveQrs) {
        int leadIndex = -1;
        int maxVal = 0;

        for (int j = 0; j < Constant.TOTAL_LEADS; j++) {
            NegativelPositiveQrs obj = negativePositiveQrs[j];
            int val = positive ? (int) obj.getP() : (int) obj.getN();

            if (val > maxVal) {
                maxVal = val;
                leadIndex = j;
            }
        }
        return new int[]{leadIndex, maxVal};
    }

    /**
     * Logging wrapper
     */
    private void log(String msg) {
        System.out.println("ORS Log : " + msg);
    }

    public void FindQRSComplex(EcgsLeadData[] msAnalysisArray, EcgsLeadData[] analysisDifference) {
        double[] msAnaPoints = new double[qrsResultData.getSamples2400().length];

        float[] iQRS_Points = new float[50];
        float msHeartRate, msTotalPVC, msRRInterval;
        int msTotalQRSComplex = 0;
        int k = 0, iEndPoint = 0, a = 0;
        int iCuts = 0;
        int iMaximumValue = 0, iMaximumValueAt = 0, iQpointAt = 0, iJpointAt = 0, iAverageQpointAt = 0, iAverageJpointAt = 0, iCount = 0, minflatv = 0;
        int iPVC_Count = 0;
        int iCurrent_Q_Point = 0, iPrevious_Q_Point = 0, iRR_Interval_Summation = 0, iTotal_RR_Intervals = 0;
        int iDifferenceValue = 0;

        int iHistoryDataSize = 2400;//not define_vipul
        int iThresholdQRSValue = Constant.THRESHOLD_QRS_VALUE;//THRESHOLD_QRS_VALUE=51_vipul
        int iTotal_QRS_Complexes = 0;
        iHistoryDataSize = msAnalysisArray.length;
        minflatv = Constant.MINFLATV;

        do {
            iCuts = 0;
            for (int i = 0; i < iHistoryDataSize; i++) {
                iDifferenceValue = analysisDifference[i].getL1();

                if (iDifferenceValue > iThresholdQRSValue) {
                    iCuts++;
                    i = i + Constant.MAXIMUM_QRS_WIDTH;//MAXIMUM_QRS_WIDTH=40 _vipul
                }


            }
            if (iThresholdQRSValue > 100) {
                iThresholdQRSValue -= 20;
            } else if (iThresholdQRSValue > 50) {
                iThresholdQRSValue -= 15;
            } else {
                iThresholdQRSValue -= 10;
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

            iThresholdQRSValue = (int) ((iThresholdQRSValue) * (0.9));
            if (iThresholdQRSValue <= minflatv) {
                iThresholdQRSValue = minflatv + 1;
            }

            for (int i = 0; i < iHistoryDataSize; i++) {

                iDifferenceValue = analysisDifference[i].getL1();

                if (iDifferenceValue > iThresholdQRSValue) {
                    iMaximumValue = iDifferenceValue;
                    iMaximumValueAt = i;
                    iEndPoint = i + Constant.MAXIMUM_QRS_WIDTH;
                    if (analysisDifference[i].getvalueByLeadname(i) >= 0) {
                        for (int j = i + 1; j < iHistoryDataSize && j < iEndPoint && analysisDifference[j].getvalueByLeadname(j) > iThresholdQRSValue; j++) {
                            iDifferenceValue = analysisDifference[j].getvalueByLeadname(j);
                            if (iMaximumValue < iDifferenceValue) {
                                iMaximumValue = iDifferenceValue;
                                iMaximumValueAt = j;
                            }
                        }
                    } else {
                        for (int j = i + 1; j < iHistoryDataSize && j < iEndPoint && analysisDifference[j].getvalueByLeadname(j) < (-1 * iThresholdQRSValue); j++) {
                            iDifferenceValue = analysisDifference[j].getvalueByLeadname(j);

                            if (iMaximumValue < iDifferenceValue) {
                                iMaximumValue = iDifferenceValue;
                                iMaximumValueAt = j;
                            }
                        }
                    }
                    iQpointAt = iJpointAt = -1;
                    iEndPoint = iMaximumValueAt - Constant.MAXIMUM_QRS_WIDTH;
                    if (iEndPoint < Constant.MINFLATH) {
                        iEndPoint = Constant.MINFLATH;
                    }
                    for (int j = iMaximumValueAt; j > iEndPoint && iQpointAt < 0; j--) {
                        for (k = 0; k < Constant.MINFLATH && (a = Math.abs(analysisDifference[j - k].getL1())) < minflatv; k++)//TODO Change by Vipul
                        {
                        }
                        if (k == Constant.MINFLATH) {
                            iQpointAt = j;
                        }
                    }
                    if (iQpointAt >= 0) {
                        iEndPoint = iMaximumValueAt + Constant.MAXIMUM_QRS_WIDTH;//MAXIMUM_QRS_WIDTH=40
                        if (iEndPoint > (iHistoryDataSize - Constant.MINFLATH)) {
                            iEndPoint = iHistoryDataSize - Constant.MINFLATH;
                        }
                        for (int j = iMaximumValueAt; j < iEndPoint && iJpointAt < 0; j++) {
                            for (k = 0; k < Constant.MINFLATH && (a = Math.abs(analysisDifference[j + k].getL1())) < minflatv; k++) { //TODO Change by Vipul
                                //for( var k = 0; k < Constant.MINFLATH && msAbsoluteAnaDataDifference[j+k] < minflatv; k++){
                            }
                            if (k == Constant.MINFLATH) {
                                iJpointAt = j;
                            }
                        }

                    }
                    if (iQpointAt >= 0 && iJpointAt >= 0 && (iJpointAt - iQpointAt) > Constant.MINIMUM_QRS_WIDTH) {

                        msAnaPoints[iMaximumValueAt] = Constant.MAXIMUM_POINT;
                        if ((iJpointAt - iQpointAt) < Constant.NORMAL_QRS_WIDTH) {
                            iAverageQpointAt += iMaximumValueAt - iQpointAt;
                            iAverageJpointAt += iJpointAt - iMaximumValueAt;
                            iCount++;
                        } else if ((iJpointAt - iQpointAt) < Constant.MAXIMUM_QRS_WIDTH) {
                            iPVC_Count++;
                        }
                        if (iPrevious_Q_Point > 0) {
                            iCurrent_Q_Point = iQpointAt;
                            if ((iCurrent_Q_Point - iPrevious_Q_Point) < Constant.MAXIMUM_RR_INTERVAL && (iCurrent_Q_Point - iPrevious_Q_Point) > Constant.MINIMUM_RR_INTERVAL) {
                                iRR_Interval_Summation += (iCurrent_Q_Point - iPrevious_Q_Point);
                                iTotal_RR_Intervals++;
                            }
                            iPrevious_Q_Point = iCurrent_Q_Point;
                        } else {
                            iPrevious_Q_Point = iQpointAt;
                        }
                        i = iJpointAt + (Constant.MAXIMUM_QRS_WIDTH / 2);  // Put i ahead of current QRS

                    }
                }
            }
        } else {
            msHeartRate = msTotalPVC = 0;
            msRRInterval = 0;
        }
        if (iCount > 0) {
            iAverageQpointAt = ((iAverageQpointAt / iCount) + 1) + 3;
            iAverageJpointAt = (iAverageJpointAt / iCount + 1) + 3;
            int val = Constant.MINIMUM_RR_INTERVAL; //MINIMUM_RR_INTERVAL=56_vipul


            for (int i = 0; i < iHistoryDataSize; i++) {

                if (msAnaPoints[i] == Constant.MAXIMUM_POINT) {
                    iQRS_Points[iTotal_QRS_Complexes] = (float) i;
                    iTotal_QRS_Complexes++;
                }
            }
            iTotal_QRS_Complexes = 0;
            for (int i = 0; i < iHistoryDataSize; i++) {
                if (msAnaPoints[i] == Constant.MAXIMUM_POINT) {
                    if (iTotal_QRS_Complexes != 0) {
                        if ((iQRS_Points[iTotal_QRS_Complexes] - iQRS_Points[iTotal_QRS_Complexes - 1]) > val) {
                            if ((i - iAverageQpointAt) >= 0 && (i + iAverageJpointAt) < iHistoryDataSize && msTotalQRSComplex < Constant.MAX_QRS_COUNT) {

                                msAnaPoints[i - iAverageQpointAt] = Constant.POINT_Q;
                                msAnaPoints[i + iAverageJpointAt] = Constant.POINT_J;

                                msTotalQRSComplex++;
                            } else {
                                msAnaPoints[i] = 0d;
                            }
                        } else {
                            msAnaPoints[i] = 0d;

                        }
                    } else {
                        if ((i - iAverageQpointAt) >= 0 && (i + iAverageJpointAt) < iHistoryDataSize && msTotalQRSComplex < Constant.MAX_QRS_COUNT) {
                            msAnaPoints[i - iAverageQpointAt] = Constant.POINT_Q;
                            msAnaPoints[i + iAverageJpointAt] = Constant.POINT_J;
                            msTotalQRSComplex++;

                        } else {
                            msAnaPoints[i] = 0d;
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
                msTotalPVC = iPVC_Count * ((float) 60 / Constant.TOTAL_ANALYSIS_TIME);


            } else {
                msHeartRate = msTotalPVC = 0;
                msRRInterval = 0;
            }
        } else {
            msHeartRate = msTotalPVC = 0;
            msRRInterval = 0;
        }
        Log.d("Log : ", "msHeartRate= " + msHeartRate + " iTotal_QRS_Complexes = " + iTotal_QRS_Complexes + " msTotalPVC= " + msTotalPVC + " iTotal_RR_Intervals= " + iTotal_RR_Intervals + " msRRIntervalmsRRInterval= " + msRRInterval);
        qrsResultData.setMsAnaPoints(msAnaPoints);
        qrsResultData.setMsQPoint(msAnaPoints);
        qrsResultData.setHeartRate(msHeartRate);
    }

    private int findQPoint(EcgsLeadData[] diff, int rIndex, int minFlatV) {
        int endPoint = rIndex - Constant.MAXIMUM_QRS_WIDTH;
        if (endPoint < Constant.MINFLATH) {
            endPoint = Constant.MINFLATH;
        }

        for (int j = rIndex; j > endPoint; j--) {
            boolean isFlat = true;
            for (int k = 0; k < Constant.MINFLATH && (j - k) >= 0; k++) {
                int value = Math.abs(diff[j - k].getL1());
                if (value >= minFlatV) {
                    isFlat = false;
                    break;
                }
            }
            if (isFlat) {
                return j;
            }
        }
        return -1;
    }

    public InterpretationResult DetailedAnalysis(EcgsLeadData[] msAnalysisArray, FindQRSResultData qrsResultData) {
        double[] msAnaPoints = qrsResultData.msAnaPoints;
        Interpretation1 obj = new Interpretation1();
        obj.initializeAnalysis();
        obj.fillInputData(msAnalysisArray, msAnaPoints, 0);
        return obj.analyse(qrsResultData.heartRate);
    }
}

