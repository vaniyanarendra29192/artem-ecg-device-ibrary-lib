package com.artem.artemecgdevice.helper.interpretation;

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
        if (msAnalysisArray == null || analysisDifference == null || msAnalysisArray.length == 0) {
            return;
        }

        int historySize = msAnalysisArray.length;
        double[] msAnaPoints = new double[historySize];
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
            minFlatV = (threshold / 2);
            if (minFlatV < Constant.MINFLATV) {
                minFlatV = Constant.MINFLATV;
            }
            if (minFlatV > Constant.MAXFLATV) {
                minFlatV = Constant.MAXFLATV;
            }
            threshold = refineThreshold(threshold);
            minFlatV = clamp(minFlatV);

            // Detect QRS complexes
            QrsDetectionStats stats = detectQRS(analysisDifference, msAnaPoints, threshold, minFlatV);

            // Step 3: Calculate RR intervals and HR
            HeartRateResult hrResult = computeHeartRate(stats);

            // Save results
            qrsResultData.setMsAnaPoints(msAnaPoints);
            qrsResultData.setMsQPoint(msAnaPoints);
            qrsResultData.setHeartRate(hrResult.heartRate);

            System.out.println("ORS Log : " + "msHeartRate= " + hrResult.heartRate + " totalQRS= " + stats.totalQRS + " PVC= " + stats.pvcCount + " RRIntervals= " + stats.totalRRIntervals + " RR= " + hrResult.rrInterval);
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

    private int clamp(int val) {
        return Math.max(Constant.MINFLATV, Math.min(val, Constant.MAXFLATV));
    }

    private HeartRateResult computeHeartRate(QrsDetectionStats stats) {
        HeartRateResult result = new HeartRateResult();

        if (stats.totalRRIntervals >= 1) {
            result.rrInterval = (float) stats.rrSummation / (float) stats.totalRRIntervals;
            if (result.rrInterval < Constant.MAX_MED_WIDTH) {
                // Formula matching the OLD method
                result.heartRate = 60 * Constant.TEAK_PER_SECOND / result.rrInterval;
            } else {
                result.heartRate = 0;
                result.rrInterval = 0;
            }
        } else {
            result.heartRate = 0;
            result.rrInterval = 0;
        }

        return result;
    }

    private QrsDetectionStats detectQRS(EcgsLeadData[] diff, double[] msAnaPoints, int threshold, int minFlatV) {
        QrsDetectionStats stats = new QrsDetectionStats();
        int size = diff.length;
        int prevQPoint = 0;
        int totalQRSComplex = 0;
        int pvcCount = 0;
        int rrSummation = 0;
        int totalRRIntervals = 0;
        int averageQpointAt = 0, averageJpointAt = 0, count = 0;

        for (int i = 0; i < size; i++) {
            int differenceValue = diff[i].getL1();

            if (differenceValue > threshold) {
                // Find maximum value in QRS window
                int maximumValue = differenceValue;
                int maximumValueAt = i;
                int endPoint = i + Constant.MAXIMUM_QRS_WIDTH;

                // Search for peak within window
                if (differenceValue >= 0) {
                    for (int j = i + 1; j < size && j < endPoint && diff[j].getL1() > threshold; j++) {
                        int currentValue = diff[j].getL1();
                        if (maximumValue < currentValue) {
                            maximumValue = currentValue;
                            maximumValueAt = j;
                        }
                    }
                } else {
                    for (int j = i + 1; j < size && j < endPoint && diff[j].getL1() < (-1 * threshold); j++) {
                        int currentValue = diff[j].getL1();
                        if (maximumValue < currentValue) {
                            maximumValue = currentValue;
                            maximumValueAt = j;
                        }
                    }
                }

                int qPoint = findQPoint(diff, maximumValueAt, minFlatV);
                int jPoint = findJPoint(diff, maximumValueAt, size, minFlatV);

                if (qPoint >= 0 && jPoint >= 0 && (jPoint - qPoint) > Constant.MINIMUM_QRS_WIDTH) {
                    msAnaPoints[maximumValueAt] = Constant.MAXIMUM_POINT;

                    if ((jPoint - qPoint) < Constant.NORMAL_QRS_WIDTH) {
                        averageQpointAt += maximumValueAt - qPoint;
                        averageJpointAt += jPoint - maximumValueAt;
                        count++;
                    } else if ((jPoint - qPoint) < Constant.MAXIMUM_QRS_WIDTH) {
                        pvcCount++;
                    }

                    // Calculate RR intervals
                    if (prevQPoint > 0) {
                        int currentQPoint = qPoint;
                        int rrInterval = currentQPoint - prevQPoint;
                        if (rrInterval < Constant.MAXIMUM_RR_INTERVAL && rrInterval > Constant.MINIMUM_RR_INTERVAL) {
                            rrSummation += rrInterval;
                            totalRRIntervals++;
                        }
                        prevQPoint = currentQPoint;
                    } else {
                        prevQPoint = qPoint;
                    }

                    // Skip ahead to avoid overlapping detection
                    i = jPoint + (Constant.MAXIMUM_QRS_WIDTH / 2);
                }
            }
        }

        // Second pass - refine QRS marking similar to OLD method
        if (count > 0) {
            averageQpointAt = ((averageQpointAt / count) + 1) + 3;
            averageJpointAt = (averageJpointAt / count + 1) + 3;

            float[] qrsPoints = new float[50];
            int totalQRSComplexes = 0;

            // Collect all QRS points
            for (int i = 0; i < size; i++) {
                if (msAnaPoints[i] == Constant.MAXIMUM_POINT) {
                    qrsPoints[totalQRSComplexes] = (float) i;
                    totalQRSComplexes++;
                }
            }

            // Refine QRS marking
            totalQRSComplexes = 0;
            for (int i = 0; i < size; i++) {
                if (msAnaPoints[i] == Constant.MAXIMUM_POINT) {
                    boolean validQRS = false;

                    if (totalQRSComplexes != 0) {
                        if ((qrsPoints[totalQRSComplexes] - qrsPoints[totalQRSComplexes - 1]) > Constant.MINIMUM_RR_INTERVAL) {
                            validQRS = true;
                        }
                    } else {
                        validQRS = true;
                    }

                    if (validQRS && (i - averageQpointAt) >= 0 && (i + averageJpointAt) < size && totalQRSComplex < Constant.MAX_QRS_COUNT) {
                        msAnaPoints[i - averageQpointAt] = Constant.POINT_Q;
                        msAnaPoints[i + averageJpointAt] = Constant.POINT_J;
                        totalQRSComplex++;
                    } else {
                        msAnaPoints[i] = 0d;
                    }
                    totalQRSComplexes++;
                }
            }
        }

        stats.totalQRS = totalQRSComplex;
        stats.pvcCount = pvcCount;
        stats.totalRRIntervals = totalRRIntervals;
        stats.rrSummation = rrSummation;

        return stats;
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

    private int findJPoint(EcgsLeadData[] diff, int rIndex, int size, int minFlatV) {
        int endPoint = rIndex + Constant.MAXIMUM_QRS_WIDTH;
        if (endPoint > (size - Constant.MINFLATH)) {
            endPoint = size - Constant.MINFLATH;
        }

        for (int j = rIndex; j < endPoint; j++) {
            boolean isFlat = true;
            for (int k = 0; k < Constant.MINFLATH && (j + k) < size; k++) {
                int value = Math.abs(diff[j + k].getL1());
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

