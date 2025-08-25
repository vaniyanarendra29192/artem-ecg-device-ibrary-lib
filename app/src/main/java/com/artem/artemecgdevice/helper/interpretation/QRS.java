package com.artem.artemecgdevice.helper.interpretation;

import android.util.Log;

import java.util.ArrayList;
import java.util.Arrays;

public class QRS {


    String LOG_TAG = "QRS_LOGS";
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


    public InterpretationResult findPositiveNegativeQrs(EcgsLeadData[] _12leadArray5000) throws Exception {
        qrsResultData.setSamples2400(_5000TO2400(_12leadArray5000));
        EcgsLeadData[] msAnalysisArray = qrsResultData.getSamples2400();
        NegativelPositiveQrs[] negativePositiveQrs = qrsResultData.getNegativePositiveQrs();
        EcgsLeadData[] analysisDifference = qrsResultData.getAnalysisDifference();

        for (int j = 1; j < qrsResultData.getSamples2400().length; j++) {
            analysisDifference[j] = getdiff(msAnalysisArray[j], msAnalysisArray[j - 1]);
        }
// QRS detection loop
        for (int i = 0; i < Constant.TOTAL_LEADS; i++) {
            negativePositiveQrs[i] = QRSdetection(analysisDifference, i + 1, i);
        }

        rs_qs_wave_detection_auto(msAnalysisArray, negativePositiveQrs, analysisDifference);
        FindQRSComplex(msAnalysisArray, analysisDifference);
        return DetailedAnalysis(msAnalysisArray, qrsResultData);

    }

    public NegativelPositiveQrs QRSdetection(EcgsLeadData[] msAnaDataDifference, int LNo, int i) {
        boolean giLog = false;
        int iPositiveAt = 0, iNegativeAt = 0, iCount = 0;
        ArrayList<Float> lPositiveQrs = new ArrayList<Float>();
        ArrayList<Float> lNegativeQrs = new ArrayList<Float>();
        int k = 0, l = 0;
        lPositiveQrs.add(0F);
        lNegativeQrs.add(0F);
        boolean iDone;
        for (int j = 0; j < qrsResultData.getSamples2400().length; j++) {
            if (Math.abs(msAnaDataDifference[j].getvalueByLeadname(LNo)) >= Constant.AQRSTHRESH) {     //AQRSTHRESH=102
                iDone = false;
                for (k = j; !iDone && k < (qrsResultData.getSamples2400().length - Constant.AQRSPAUSE); k++) { //AQRSPAUSE=40
                    for (l = 0; l < Constant.AQRSPAUSE && Math.abs(msAnaDataDifference[k + l].getvalueByLeadname(LNo)) < Constant.AQRSTHRESH; l++) {    //AQRSTHRESH=102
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
                        if (msAnaDataDifference[iPositiveAt].getvalueByLeadname(LNo) < msAnaDataDifference[l].getvalueByLeadname(LNo)) {
                            iPositiveAt = l;
                        }
                        if (msAnaDataDifference[iNegativeAt].getvalueByLeadname(LNo) > msAnaDataDifference[l].getvalueByLeadname(LNo)) {
                            iNegativeAt = l;
                        }
                    }
                    if (giLog) {

                        Log.d(LOG_TAG, "PostiveAt '" + iPositiveAt + "' NegativeAt '" + iNegativeAt + "'");
                    }
                    if (iPositiveAt < iNegativeAt) {
                        lPositiveQrs.set(0, lPositiveQrs.get(0) + msAnaDataDifference[iPositiveAt].getvalueByLeadname(LNo));

                    } else {
                        lNegativeQrs.set(0, lNegativeQrs.get(0) + Math.abs(msAnaDataDifference[iNegativeAt].getvalueByLeadname(LNo)));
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

    private EcgsLeadData getdiff(EcgsLeadData a, EcgsLeadData b) {
        return new EcgsLeadData(getabsvalue(a.getL1() - b.getL1()), getabsvalue(a.getL2() - b.getL2()), getabsvalue(a.getL3() - b.getL3()), getabsvalue(a.getL4() - b.getL4()), getabsvalue(a.getL5() - b.getL5()), getabsvalue(a.getL6() - b.getL6()), getabsvalue(a.getL7() - b.getL7()), getabsvalue(a.getL8() - b.getL8()), getabsvalue(a.getL9() - b.getL9()), getabsvalue(a.getL10() - b.getL10()), getabsvalue(a.getL11() - b.getL11()), getabsvalue(a.getL12() - b.getL12()));
    }

    public int getabsvalue(int value) {
        int returnval = Math.abs(value) < Constant.AQRSTHRESH ? 0 : value;
        return returnval;
    }


    public void rs_qs_wave_detection_auto(EcgsLeadData[] msAnalysisArray, NegativelPositiveQrs[] negativePositiveQrs, EcgsLeadData[] msAnaDataDifference) {
        boolean giLog = false;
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
        Log.d(LOG_TAG, msg);
    }

    public void FindQRSComplex(EcgsLeadData[] msAnalysisArray, EcgsLeadData[] analysisDifference) {
        if (msAnalysisArray == null || analysisDifference == null || msAnalysisArray.length == 0) {
            return;
        }

        int historySize = msAnalysisArray.length;
        double[] msAnaPoints = new double[historySize];
        float[] qrsPoints = new float[Constant.MAX_QRS_COUNT];

        int threshold = Constant.THRESHOLD_QRS_VALUE;
        int cuts;
        int minFlatV = Constant.MINFLATV;

        // Step 1: Adaptive threshold tuning
        do {
            cuts = countCuts(analysisDifference, threshold, historySize);
            threshold = reduceThreshold(threshold);
        } while (cuts < 5 && threshold > 30);

        // Step 2: If enough QRS detected, refine threshold
        if (cuts >= 5) {
            threshold = refineThreshold(threshold);
            minFlatV = clamp(minFlatV, Constant.MINFLATV, Constant.MAXFLATV);

            // Detect QRS complexes
            QrsDetectionStats stats = detectQRS(analysisDifference, msAnaPoints, threshold, minFlatV);

            // Step 3: Calculate RR intervals and HR
            HeartRateResult hrResult = computeHeartRate(stats);

            // Save results
            qrsResultData.setMsAnaPoints(msAnaPoints);
            qrsResultData.setMsQPoint(msAnaPoints);
            qrsResultData.setHeartRate(hrResult.heartRate);

            Log.d(LOG_TAG, "msHeartRate= " + hrResult.heartRate +
                    " totalQRS= " + stats.totalQRS +
                    " PVC= " + stats.pvcCount +
                    " RRIntervals= " + stats.totalRRIntervals +
                    " RR= " + hrResult.rrInterval);
        } else {
            // Not enough QRS complexes
            qrsResultData.setHeartRate(0);
        }
    }
    private int countCuts(EcgsLeadData[] diff, int threshold, int size) {
        int cuts = 0;
        for (int i = 0; i < size; i++) {
            if (diff[i].getL1() > threshold) {
                cuts++;
                i += Constant.MAXIMUM_QRS_WIDTH; // skip window
            }
        }
        return cuts;
    }

    private int reduceThreshold(int threshold) {
        if (threshold > 100) return threshold - 20;
        if (threshold > 50) return threshold - 15;
        return threshold - 10;
    }

    private int refineThreshold(int threshold) {
        threshold = (int) (threshold * 0.9);
        return Math.max(threshold, Constant.MINFLATV + 1);
    }

    private int clamp(int val, int min, int max) {
        return Math.max(min, Math.min(val, max));
    }
    private HeartRateResult computeHeartRate(QrsDetectionStats stats) {
        HeartRateResult result = new HeartRateResult();
        if (stats.totalRRIntervals >= 1) {
            result.rrInterval = (float) stats.rrSummation / stats.totalRRIntervals;
            if (result.rrInterval < Constant.MAX_MED_WIDTH) {
                result.heartRate = 60f * Constant.TEAK_PER_SECOND / result.rrInterval;
            }
        }
        return result;
    }
    private QrsDetectionStats detectQRS(
            EcgsLeadData[] diff,
            double[] msAnaPoints,
            int threshold,
            int minFlatV
    ) {
        QrsDetectionStats stats = new QrsDetectionStats();
        int size = diff.length;

        int prevQRS = -1; // for RR interval calc

        for (int i = 0; i < size; i++) {
            // Peak detection
            if (diff[i].getL1() > threshold) {
                int qPoint = findQPoint(diff, i, minFlatV);
                int jPoint = findJPoint(diff, i, size, minFlatV);

                if (qPoint >= 0 && jPoint > qPoint) {
                    // Mark QRS
                    msAnaPoints[qPoint] = 1;  // Q
                    msAnaPoints[i] = 2;       // R
                    msAnaPoints[jPoint] = 3;  // S/J

                    stats.totalQRS++;

                    // RR interval
                    if (prevQRS > 0) {
                        int rr = i - prevQRS;
                        if (rr > 0) {
                            stats.totalRRIntervals++;
                            stats.rrSummation += rr;
                        }
                    }
                    prevQRS = i;

                    // PVC detection (simplified)
                    if (jPoint - qPoint > Constant.MAXIMUM_QRS_WIDTH) {
                        stats.pvcCount++;
                    }

                    // Skip ahead to avoid overlapping detection
                    i = jPoint + Constant.MINFLATV;
                }
            }
        }

        return stats;
    }

    private int findQPoint(EcgsLeadData[] diff, int rIndex, int minFlatV) {
        for (int i = rIndex; i >= Math.max(0, rIndex - Constant.MAXIMUM_QRS_WIDTH); i--) {
            if (isFlat(diff, i, minFlatV)) {
                return i;
            }
        }
        return -1;
    }

    private int findJPoint(EcgsLeadData[] diff, int rIndex, int size, int minFlatV) {
        for (int i = rIndex; i < Math.min(size, rIndex + Constant.MAXIMUM_QRS_WIDTH); i++) {
            if (isFlat(diff, i, minFlatV)) {
                return i;
            }
        }
        return size - 1;
    }

    private boolean isFlat(EcgsLeadData[] diff, int index, int minFlatV) {
        // Check small window around index is "flat"
        for (int k = 0; k < minFlatV && index + k < diff.length; k++) {
            if (diff[index + k].getL1() > minFlatV) {
                return false;
            }
        }
        return true;
    }


    public InterpretationResult DetailedAnalysis(EcgsLeadData[] msAnalysisArray, FindQRSResultData qrsResultData) {
        double[] msAnaPoints = qrsResultData.msAnaPoints;
        int iYY = 0, iDD = 0, iMM = 0;
        Interpretation1 obj = new Interpretation1();
        obj.InitializeAnalysis(qrsResultData.heartRate);
        obj.FillInputData(msAnalysisArray, msAnaPoints, iYY);
        return obj.analyse();
    }
}
  class QrsDetectionStats {
    int totalQRS;
    int pvcCount;
    int totalRRIntervals;
    int rrSummation;
}

  class HeartRateResult {
    float heartRate;
    float rrInterval;
}
