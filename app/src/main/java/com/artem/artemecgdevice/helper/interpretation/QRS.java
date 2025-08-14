package com.artem.artemecgdevice.helper.interpretation;



import java.util.ArrayList;


public class QRS {
    public static int msTotalQrsComplex = 0;
    int counter = 0;
    double commonHrEt;
    int val = 0, historyDataSize = 0, positiveAt = 0, negativeAt = 0, posQrsCount = 0;
    float count = 0f;
    int negQrsCount = 0, totalPosQrs = 0, totalNegQrs = 0;
    ArrayList<Integer> posQrsLead = new ArrayList<>();
    ArrayList<Integer> negQrsLead = new ArrayList<>();
    ArrayList<Integer> qrsLead = new ArrayList<>();
    ArrayList<EcgsLeadData> anaDataDifference = new ArrayList<>();
    boolean done;
    ArrayList<NegativelPositiveQrs> npArray = new ArrayList<>();
    ArrayList<Integer> traceRhythmLeads = new ArrayList<>();
    ArrayList<Boolean> traceQrs = new ArrayList<>();
    boolean monoPhasicLeads = true;
    ArrayList<Double> absoluteAnaDataDifference = new ArrayList<>();
    ArrayList<Double> anaPoints = new ArrayList<>();
    ArrayList<Double> anaRhythmCheck = new ArrayList<>();
    int traceAllQrsT;
    ArrayList<Double> medDataSummation = new ArrayList<>();
    double fault;
    double width;
    double middlePoint;
    float rrInterval;
    double stAmplitude;
    double stSlope;
    ArrayList<Double> medData = new ArrayList<>();
    ArrayList<Double> cPoints = new ArrayList<>();
    ArrayList<Double> qPoint = new ArrayList<>();
    ArrayList<Double> maximumPoint = new ArrayList<>();
    ArrayList<Double> posPoint = new ArrayList<>();
    ArrayList<Double> negPoint = new ArrayList<>();
    ArrayList<Boolean> qrsCheck = new ArrayList<>();
    boolean logEnabled = false;
    AnalysisSetup anaSetup;
    boolean qrsDet = false;
    ArrayList<MedianDataDetails> medDataDetails = new ArrayList<>();
    int minRrInterval;
    int maxRrInterval;
    float heartRate, totalPvc, qrsWidth, startOfQrsComplex;
    Axis opAxis = new Axis(0, 0, 0);
    String logTag = "QRS_LOGS";
    EcgsLeadData[] samples2400;

    public EcgsLeadData[] convert5000To2400(EcgsLeadData[] data10sec) {
        EcgsLeadData[] outputArray = new EcgsLeadData[2400];
        if (data10sec.length != 0) {
            for (int i = 0; i < data10sec.length; i++) {
                if (i % 2 != 0) {
                    if (i % 25 != 0) {
                        outputArray[counter++] = data10sec[i];
                    }
                }
            }
        }
        return outputArray;
    }


    public void init(EcgsLeadData[] leadArray5000) throws Exception {
        samples2400 = convert5000To2400(leadArray5000);
        historyDataSize = samples2400.length;
        fault = 0;
        width = 0;
        middlePoint = 0;
        rrInterval = 0;
        stAmplitude = 0;
        stSlope = 0;
        for (int i = 0; i < Constant.maxMedWidth; i++) {
            medData.add(0d);
            cPoints.add(0d);
        }
        for (int i = 0; i < historyDataSize; i++) {
            anaPoints.add(0d);
            anaRhythmCheck.add(0d);
            absoluteAnaDataDifference.add(0d);
            qPoint.add(0d);
        }
        for (int i = 0; i < Constant.maxMedWidth; i++) {
            medDataSummation.add(0d);
        }
        for (int i = 0; i < Constant.totalLeads; i++) {
            traceQrs.add(false);
        }
        for (int i = 0; i < Constant.totalLeads; i++) {
            medDataDetails.add(new MedianDataDetails(0, 0, 0, 0, 0, false, 0));
        }
        for (int i = 0; i < Constant.totalRhythmLeads; i++) {
            traceRhythmLeads.add(0);
        }
        for (int i = 0; i < Constant.maxQrsCount; i++) {
            maximumPoint.add(0d);
            qPoint.add(0d);
            posPoint.add(0d);
            negPoint.add(0d);
            qrsCheck.add(false);
        }
    }

    public InterpretationResult findPositiveNegativeQrs() {
        EcgsLeadData[] analysisArray = samples2400;
        int i;
        anaDataDifference.add(new EcgsLeadData(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0));
        anaSetup = new AnalysisSetup(Constant.postjPoint);
        for (int j = 1; j < historyDataSize; j++) {
            EcgsLeadData a = analysisArray[j];
            EcgsLeadData b = analysisArray[j - 1];
            anaDataDifference.add(getDiff(a, b));
        }
        for (i = 0; i < Constant.totalLeads; i++) {
            int lead = (i + 1);
            NegativelPositiveQrs npObject = qrsDetection(anaDataDifference, lead);
            npArray.add(npObject);
        }
        qrsDet = true;
        rsQsWaveDetectionAuto(analysisArray);
        findQrsComplex(analysisArray);
        for (i = 0; i < Constant.totalLeads; i++) {
            int lead = i + 1;
            if (logEnabled) {
                System.out.println(logTag+ String.valueOf('L' + lead));
            }
            findMedianData(lead, analysisArray, i);
        }
        dynamicMedianSelection();
        return detailedAnalysis(analysisArray);
    }

    public NegativelPositiveQrs qrsDetection(ArrayList<EcgsLeadData> anaDataDifference, int lNo) {
        count = 0;
        ArrayList<Float> positiveQrs = new ArrayList<>();
        ArrayList<Float> negativeQrs = new ArrayList<>();
        int k, l;
        positiveQrs.add(0F);
        negativeQrs.add(0F);
        for (int j = 0; j < historyDataSize; j++) {
            if (Math.abs(anaDataDifference.get(j).getValueByLeadName(lNo)) >= Constant.aQrsThresh) {
                done = false;
                for (k = j; !done && k < (historyDataSize - Constant.aqrsPause); k++) {
                    for (l = 0; l < Constant.aqrsPause && Math.abs(anaDataDifference.get(k + l).getValueByLeadName(lNo)) < Constant.aQrsThresh; l++) {
                    }
                    if (l == Constant.aqrsPause) {
                        done = true;
                    }
                }
                if (done && (k - j) > Constant.aQrsWidMin && (k - j) < Constant.aQrsWidMax) {
                    positiveAt = negativeAt = j;
                    for (l = j + 1; l < k; l++) {
                        if (anaDataDifference.get(positiveAt).getValueByLeadName(lNo) < anaDataDifference.get(l).getValueByLeadName(lNo)) {
                            positiveAt = l;
                        }
                        if (anaDataDifference.get(negativeAt).getValueByLeadName(lNo) > anaDataDifference.get(l).getValueByLeadName(lNo)) {
                            negativeAt = l;
                        }
                    }
                    if (positiveAt < negativeAt) {
                        positiveQrs.set(0, positiveQrs.get(0) + anaDataDifference.get(positiveAt).getValueByLeadName(lNo));
                    } else {
                        negativeQrs.set(0, negativeQrs.get(0) + Math.abs(anaDataDifference.get(negativeAt).getValueByLeadName(lNo)));
                    }
                    count++;
                    j = k + Constant.aqrsPause - 1;
                } else {
                    j = k;
                }
            }
        }
        if (count != 0) {
            positiveQrs.set(0, positiveQrs.get(0) / count);
            negativeQrs.set(0, negativeQrs.get(0) / count);
        }
        return new NegativelPositiveQrs(negativeQrs.get(0), positiveQrs.get(0));
    }

    public EcgsLeadData getDiff(EcgsLeadData a, EcgsLeadData b) {
        return new EcgsLeadData(getAbsValue(a.getLead1() - b.getLead1()), getAbsValue(a.getLead2() - b.getLead2()), getAbsValue(a.getLead3() - b.getLead3()), getAbsValue(a.getLead4() - b.getLead4()), getAbsValue(a.getLead5() - b.getLead5()), getAbsValue(a.getLead6() - b.getLead6()), getAbsValue(a.getLead7() - b.getLead7()), getAbsValue(a.getLead8() - b.getLead8()), getAbsValue(a.getLead9() - b.getLead9()), getAbsValue(a.getLead10() - b.getLead10()), getAbsValue(a.getLead11() - b.getLead11()), getAbsValue(a.getLead12() - b.getLead12()));
    }

    public int getAbsValue(int value) {
        return  Math.abs(value) < Constant.aQrsThresh ? 0 : value;
    }

    public void rsQsWaveDetectionAuto(EcgsLeadData[] analysisArray) {
        logEnabled = false;
        totalPosQrs = 0;
        posQrsCount = 0;
        System.out.println(logTag+ ": rs_qs_wave_detection_auto");
        for (int i = 0; i < Constant.totalRhythmLeads; i++) {
            posQrsLead.add(-1);
            val = 0;
            for (int j = 0; j < Constant.totalLeads; j++) {
                NegativelPositiveQrs npArrayObject = npArray.get(j);
                if (logEnabled) {
                    System.out.println(logTag+ " RS wave positiveQrs['" + j + "']='" + npArrayObject.getPositiveQrs() + "'");
                }
                if (val < npArrayObject.getPositiveQrs()) {
                    val = (int) npArrayObject.getPositiveQrs();
                    posQrsLead.set(i, j);
                }
            }
            if (logEnabled) {
                System.out.println(logTag+ " RS wave val= '" + val + "'");
            }
            if (val > 0) {
                if (logEnabled) {
                    System.out.println(logTag+ "Found '" + posQrsLead.get(i) + "', PositiveQRS is '" + val + "'");
                }
                totalPosQrs += val;
                npArray.get(posQrsLead.get(i)).setPositiveQrs(0);
                posQrsCount++;
            }
        }
        if (logEnabled) {
            System.out.println(logTag+ "TotalPosQRS '" + totalPosQrs + "' PosQRSCount '" + posQrsCount + "'");
        }
        System.out.println(logTag+ "QS wave detection");
        totalNegQrs = 0;
        negQrsCount = 0;
        for (int i = 0; i < Constant.totalRhythmLeads; i++) {
            negQrsLead.add(i, -1);
            val = 0;
            for (int j = 0; j < Constant.totalLeads; j++) {
                NegativelPositiveQrs nObject = npArray.get(j);
                if (logEnabled) {
                    System.out.println(logTag+ "QS wave negativeQrs['" + j + "']='" + nObject.getNegativeQrs() + "'");
                }
                if (val < nObject.getNegativeQrs()) {
                    val = (int) nObject.getNegativeQrs();
                    negQrsLead.set(i, j);
                }
            }
            if (logEnabled) {
                System.out.println(logTag+ "QS wave val='" + val + "'");
            }
            if (val > 0) {
                if (logEnabled) {
                    System.out.println(logTag+ "Found '" + negQrsLead.get(i) + "' NegativeQRS is '" + val + "'");
                }
                totalNegQrs += val;
                npArray.get(negQrsLead.get(i)).setNegativeQrs(0);
                negQrsCount++;
            }
        }
        if (logEnabled) {
            System.out.println(logTag+ "TotalNegQRS '" + totalNegQrs + "' NegQRSCount '" + negQrsCount + "'");
        }
        if (posQrsCount == Constant.totalRhythmLeads && negQrsCount == Constant.totalRhythmLeads) {
            if (logEnabled) {
                System.out.println(logTag+ "(1) iPosQrsCount= '" + posQrsCount + "' iNegQrsCount= '" + negQrsCount + "'");
            }
            if (totalPosQrs > totalNegQrs) {
                if (logEnabled) {
                    System.out.println(logTag+ "(1-1) lTotalPosQrs='" + totalPosQrs + "'\tlTotalNegQrs='" + totalNegQrs + "'");
                    System.out.println(logTag+ "Equal count, RS wins");
                }
                for (int i = 0; i < Constant.totalRhythmLeads; i++) {
                    //iQrsLead[i] = iPosQrsLead[i];
                    qrsLead.add(posQrsLead.get(i));
                }
                traceAllQrsT = ((totalPosQrs > Constant.aQrsTall) ? totalPosQrs : 0);
            } else {
                if (logEnabled) {
                    System.out.println(logTag+ "(1-2) lTotalPosQrs='" + totalPosQrs + "'\tlTotalNegQrs='" + totalNegQrs + "'");
                    System.out.println(logTag+ "Equal count, QS wins");
                }
                for (int i = 0; i < Constant.totalRhythmLeads; i++) {
                    //iQrsLead[i] = iNegQrsLead[i];
                    qrsLead.add(negQrsLead.get(i));
                }
                traceAllQrsT =  ((totalNegQrs > Constant.aQrsTall) ? totalNegQrs : 0);
            }
        } else if (posQrsCount == Constant.totalRhythmLeads && negQrsCount < Constant.totalRhythmLeads) {
            if (logEnabled) {
                System.out.println(logTag+ "(2) iPosQrsCount='" + posQrsCount + "'\tiNegQrsCount='" + negQrsCount + "'");
                System.out.println(logTag+ "RS wins");
            }

            for (int i = 0; i < Constant.totalRhythmLeads; i++) {
                //qrsLead[i] = iPosQrsLead[i];
                qrsLead.add(posQrsLead.get(i));
            }
            traceAllQrsT = ((totalPosQrs > Constant.aQrsTall) ? totalPosQrs : 0);
        } else if (posQrsCount < Constant.totalRhythmLeads && negQrsCount == Constant.totalRhythmLeads) {
            if (logEnabled) {
                System.out.println(logTag+ "(3) iPosQrsCount='" + posQrsCount + "'\tiNegQrsCount='" + negQrsCount + "'");
                System.out.println(logTag+ "QS wins");
            }
            for (int i = 0; i < Constant.totalRhythmLeads; i++) {
                //qrsLead[i] = iNegQrsLead[i];
                qrsLead.add(negQrsLead.get(i));
            }
            traceAllQrsT =  ((totalNegQrs > Constant.aQrsTall) ? totalNegQrs : 0);
        } else {
            if (logEnabled) {
                System.out.println(logTag+ "(4) iPosQrsCount='" + posQrsCount + "'\tiNegQrsCount='" + negQrsCount + "'");
                System.out.println(logTag+ "No luck, default Rhythm leads selected");
            }
            for (int i = 0; i < Constant.totalRhythmLeads; i++) {
                //qrsLead[i] = msTraceRhythmLeads[i];
                qrsLead.add(Integer.parseInt(traceRhythmLeads.get(i).toString()));
            }
            traceAllQrsT = 0;
        }
        int iAnaLeads = Constant.totalRhythmLeads;
        for (int i = 1; i < historyDataSize; i++) {
            val = 0;
            for (int j = 0; j < Constant.totalRhythmLeads; j++) {
                int LNumber = (qrsLead.get(j) + 1);

                val += analysisArray[i].getValueByLeadName(LNumber) - analysisArray[i - 1].getValueByLeadName(LNumber);
                //val += msAnalysisArray[i]["L"+LNumber] - msAnalysisArray[i-1]["L"+LNumber]; //TODO vipul need to define
                if (j == 1) {

                }
            }
            anaDataDifference.get(i).setLead1(val / iAnaLeads);
            anaDataDifference.get(i).setLead2(val / iAnaLeads);
            anaDataDifference.get(i).setLead3(val / iAnaLeads);
            anaDataDifference.get(i).setLead4(val / iAnaLeads);
            anaDataDifference.get(i).setLead5(val / iAnaLeads);
            anaDataDifference.get(i).setLead6(val / iAnaLeads);
            anaDataDifference.get(i).setLead7(val / iAnaLeads);
            anaDataDifference.get(i).setLead8(val / iAnaLeads);
            anaDataDifference.get(i).setLead9(val / iAnaLeads);
            anaDataDifference.get(i).setLead10(val / iAnaLeads);
            anaDataDifference.get(i).setLead11(val / iAnaLeads);
            anaDataDifference.get(i).setLead12(val / iAnaLeads);
        }


        for (int i = 0; i < Constant.totalLeads; i++) {
            traceQrs.add(false);

        }
        for (int i = 0; i < Constant.totalRhythmLeads; i++) {
            traceQrs.add(qrsLead.get(i), true);
        }
    }


    public void findQrsComplex(EcgsLeadData[] analysisArray) {
        int i = 0, j = 0, k = 0, iEndPoint = 0, a = 0;
        int iCuts = 0;
        int iMaximumValue = 0, iMaximumValueAt = 0, iQpointAt = 0, iJpointAt = 0, iAverageQpointAt = 0, iAverageJpointAt = 0, iCount = 0, minflatv = 0;
        int iFirst_Q_Point = 0, iLast_Q_Point = 0, iHeartRateCount = 0, iPVC_Count = 0, iRegular_Rhythm = 0, iIrregular_Rhythm = 0;
        int iCurrent_Q_Point = 0, iPrevious_Q_Point = 0, iRR_Interval_Summation = 0, iTotal_RR_Intervals = 0;
        int iPosition1 = 0, iPosition2 = 0, iPosition3 = 0;
        int iDifferenceValue = 0;
        ArrayList<Float> iQRS_Points = new ArrayList<Float>();
        int iHistoryDataSize = 2400;//not define_vipul
        minflatv = (traceAllQrsT != 0) ? traceAllQrsT / 30 : Constant.minFlatV;    // MODI//MINFLATV=28 _vipul
        int iThresholdQRSValue = Constant.thresholdQrsValue;//THRESHOLD_QRS_VALUE=51_vipul
        boolean giLog = false;
        int iTotal_QRS_Complexes = 0;
        iHistoryDataSize = analysisArray.length;
        minflatv = (iThresholdQRSValue / 2);
        if (minflatv < Constant.minFlatV) {
            minflatv = Constant.minFlatV;
        }
        if (minflatv > Constant.maxFlatV) {
            minflatv = Constant.maxFlatV;
        }
        if (giLog) {
            System.out.println(logTag+ "traceAllQrsT='" + traceAllQrsT + "'\tminflatv='" + minflatv + "'");
        }
        if (giLog) {
            System.out.println(logTag+ "Original iThresholdQRSValue='" + iThresholdQRSValue + "'");
        }
        if (giLog) {
            if (monoPhasicLeads) {
                System.out.println(logTag+ "Monophasic rhythm leads");
            } else {
                System.out.println(logTag+ "Biphasic rhythm leads");
            }
        }
        do {
            iCuts = 0;
            for (i = 0; i < iHistoryDataSize; i++) {
                if (monoPhasicLeads) {

                    iDifferenceValue = anaDataDifference.get(i).getLead1();


                } else {
                    iDifferenceValue = Integer.parseInt(absoluteAnaDataDifference.get(i).toString());
                }
                if (iDifferenceValue > iThresholdQRSValue) {
                    iCuts++;
                    i = i + Constant.maximumQrsWidth;//maximumQrsWidth=40 _vipul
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
                System.out.println(logTag+ "Number of cuts='" + iCuts + "'");
            }
        } while (iCuts < 5 && iThresholdQRSValue > 30);//End of do andwhile_vipul
        if (iCuts >= 5) {
            minflatv = (iThresholdQRSValue / 2);
            if (minflatv < Constant.minFlatV) {
                minflatv = Constant.minFlatV;
            }
            if (minflatv > Constant.maxFlatV) {
                minflatv = Constant.maxFlatV;
            }
            if (giLog) {
                System.out.println(logTag+ "\n(1) Final iThresholdQRSValue='" + iThresholdQRSValue + "'\n");
            }
            iThresholdQRSValue = (int) ((iThresholdQRSValue) * (0.9));
            if (iThresholdQRSValue <= minflatv) {
                iThresholdQRSValue = minflatv + 1;
            }
            if (giLog) {
                System.out.println(logTag+ "\n(2) Final iThresholdQRSValue='" + iThresholdQRSValue + "'\n");
            }
            iAverageQpointAt = iAverageJpointAt = iCount = 0;
            iRegular_Rhythm = iIrregular_Rhythm = 0;
            msTotalQrsComplex = 0;
            iCurrent_Q_Point = -1;
            iFirst_Q_Point = iLast_Q_Point = -1;
            minRrInterval = iHistoryDataSize;
            maxRrInterval = 0;
            iHeartRateCount = iPVC_Count = 0;
            iRR_Interval_Summation = 0;
            iTotal_RR_Intervals = 0;
            iPosition1 = 0;
            iPosition2 = 0;
            iPosition3 = 0;
            for (i = 0; i < iHistoryDataSize; i++) {
                anaPoints.set(i, 0d);
                anaRhythmCheck.set(i, 0d);
            }
            for (i = 0; i < Constant.maxQrsCount; i++) {
                qPoint.add(0d);
            }
            for (i = 0; i < iHistoryDataSize; i++) {
                if (monoPhasicLeads) {
                    iDifferenceValue = anaDataDifference.get(i).getLead1();
                } else {
                    iDifferenceValue = Integer.parseInt(absoluteAnaDataDifference.get(i).toString());
                }
                if (iDifferenceValue > iThresholdQRSValue) {
                    iMaximumValue = iDifferenceValue;
                    iMaximumValueAt = i;
                    if (giLog) {
                        System.out.println(logTag+ "\nOld Maximum value='" + iMaximumValue + "'\tMaximum Value At='" + iMaximumValueAt + "'\n");
                    }
                    iEndPoint = i + Constant.maximumQrsWidth;
                    if (anaDataDifference.get(i).getValueByLeadName(i) >= 0) {
                        for (j = i + 1; j < iHistoryDataSize && j < iEndPoint && anaDataDifference.get(j).getValueByLeadName(j) > iThresholdQRSValue; j++) {
                            if (monoPhasicLeads) {
                                iDifferenceValue = anaDataDifference.get(j).getValueByLeadName(j);
                            } else    //indicates biphasic rhythm leads
                            {
                                iDifferenceValue = absoluteAnaDataDifference.get(j).intValue();
                            }
                            if (iMaximumValue < iDifferenceValue) {
                                //iMaximumValue = absoluteAnaDataDifference[j];
                                iMaximumValue = iDifferenceValue;
                                iMaximumValueAt = j;
                            }
                        }
                    } else {
                        for (j = i + 1; j < iHistoryDataSize && j < iEndPoint && anaDataDifference.get(j).getValueByLeadName(j) < (-1 * iThresholdQRSValue); j++) {
                            if (monoPhasicLeads) {
                                iDifferenceValue = anaDataDifference.get(j).getValueByLeadName(j);
                            } else {
                                iDifferenceValue = (absoluteAnaDataDifference.get(j).intValue());
                            }
                            if (iMaximumValue < iDifferenceValue) {
                                iMaximumValue = iDifferenceValue;
                                iMaximumValueAt = j;
                            }
                        }
                    }
                    if (giLog) {
                        System.out.println(logTag+ "\nNew Maximum value='" + iMaximumValue + "'\tMaximum Value At='" + iMaximumValueAt + "'\n");
                    }
                    iQpointAt = iJpointAt = -1;
                    iEndPoint = iMaximumValueAt - Constant.maximumQrsWidth;
                    if (iEndPoint < Constant.minFlatH) {
                        iEndPoint = Constant.minFlatH;
                    }
                    for (j = iMaximumValueAt; j > iEndPoint && iQpointAt < 0; j--) {
                        for (k = 0; k < Constant.minFlatH && (a = Math.abs(anaDataDifference.get(j - k).getLead1())) < minflatv; k++)//TODO Change by Vipul
                        {
                        }
                        if (k == Constant.minFlatH) {
                            iQpointAt = j;
                        } else {
                        }
                    }
                    if (giLog) {
                        System.out.println(logTag+ "\nGot the Q point At='" + iQpointAt + "'\n");
                    }
                    if (iQpointAt >= 0) {
                        iJpointAt = -1;
                        iEndPoint = iMaximumValueAt + Constant.maximumQrsWidth;//MAXIMUM_QRS_WIDTH=40
                        if (iEndPoint > (iHistoryDataSize - Constant.minFlatH)) {
                            iEndPoint = iHistoryDataSize - Constant.minFlatH;
                        }
                        for (j = iMaximumValueAt; j < iEndPoint && iJpointAt < 0; j++) {
                            for (k = 0; k < Constant.minFlatH && (a = Math.abs(anaDataDifference.get(j + k).getLead1())) < minflatv; k++) { //TODO Change by Vipul
                                //for( var k = 0; k < Constant.MINFLATH && absoluteAnaDataDifference[j+k] < minflatv; k++){
                            }
                            if (k == Constant.minFlatH) {
                                iJpointAt = j;
                            } else {
                            }
                        }
                        if (giLog) {
                            System.out.println(logTag+ "\nGot the J point At='" + iJpointAt + "'\n");
                        }
                    }
                    if (iQpointAt >= 0 && iJpointAt >= 0 && (iJpointAt - iQpointAt) > Constant.minimumQrsWidth) {
                        anaPoints.set(iMaximumValueAt, (double) Constant.maximumPoint);//MAXIMUM_POINT=2 _vipul
                        if ((iJpointAt - iQpointAt) < Constant.normalQrsWidth) {
                            iAverageQpointAt += iMaximumValueAt - iQpointAt;
                            iAverageJpointAt += iJpointAt - iMaximumValueAt;
                            iCount++;
                            anaRhythmCheck.set(i, 1d);
                        } else if ((iJpointAt - iQpointAt) < Constant.maximumQrsWidth) {
                            anaRhythmCheck.set(i, 2d);
                            iPVC_Count++;
                        } else {
                            anaRhythmCheck.set(i, 1d);
                        }
                        if (iPrevious_Q_Point > 0) {
                            iCurrent_Q_Point = iQpointAt;
                            if (giLog) {
                                System.out.println(logTag+ "\nFirst iCurrent_Q_Point ='" + iCurrent_Q_Point + "'\tiPrevious_Q_Point='" + iPrevious_Q_Point + "'\tdifference='" + (iCurrent_Q_Point - iPrevious_Q_Point) + "'\n");
                            }
                            if ((iCurrent_Q_Point - iPrevious_Q_Point) < Constant.maximumRrInterval && (iCurrent_Q_Point - iPrevious_Q_Point) > Constant.minimumRrInterval) {
                                iRR_Interval_Summation += (iCurrent_Q_Point - iPrevious_Q_Point);
                                iTotal_RR_Intervals++;
                                if (giLog) {
                                    System.out.println(logTag+ "\nsecond iCurrent_Q_Point ='" + iCurrent_Q_Point + "'\tiPrevious_Q_Point='" + iPrevious_Q_Point + "'\tdifference='" + (iCurrent_Q_Point - iPrevious_Q_Point) + "'\tiRR_Interval_Summation='" + iRR_Interval_Summation + "'\tiTotal_RR_Intervals='" + iTotal_RR_Intervals + "'\n");
                                }
                            }
                            iPrevious_Q_Point = iCurrent_Q_Point;
                        } else {
                            iPrevious_Q_Point = iQpointAt;
                        }
                        i = iJpointAt + (Constant.maximumQrsWidth / 2);  // Put i ahead of current QRS
                        // Also skip T wave.
                        if (giLog) {
                            System.out.println(logTag+ "\n\n New value of i ='" + i + "'\tiJpointAt = '" + iJpointAt + "'\n\n");
                        }

                    }
                }
            }
        } else {
            heartRate = totalPvc = 0;
            rrInterval = 0;
        }
        if (giLog) {
            System.out.println(logTag+ "\n\nNow calculating msTotalQRSComplex\n\n");
        }
        if (iCount > 0) {
            iAverageQpointAt = ((iAverageQpointAt / iCount) + 1) + 3;
            iAverageJpointAt = (iAverageJpointAt / iCount + 1) + 3;
            qrsWidth = iAverageQpointAt + iAverageJpointAt;
            startOfQrsComplex = iAverageQpointAt;
            int val = Constant.minimumRrInterval; //minimumRrInterval=56_vipul

            for (i = 0; i < 50; i++) {
                iQRS_Points.add(0f);
            }
            if (giLog) {
                System.out.println(logTag+ "\n\nOriginal Peak points\n\n");
                giLog = false;
                for (i = 0; i < iHistoryDataSize; i++) {
                    if (anaPoints.get(i) == Constant.maximumPoint) {
                    } else {
                    }
                }
            }
            for (i = 0; i < iHistoryDataSize; i++) {

                if (anaPoints.get(i) == Constant.maximumPoint) {
                    iQRS_Points.set(iTotal_QRS_Complexes, (float) i);

                    iTotal_QRS_Complexes++;
                }
            }
            if (giLog) {
                System.out.println(logTag+ "\nFinal iTotal_QRS_Complexes ='" + iTotal_QRS_Complexes + "'\n");
            }
            iTotal_QRS_Complexes = 0;
            for (i = 0; i < iHistoryDataSize; i++) {
                if (anaPoints.get(i) == Constant.maximumPoint) {
                    if (iTotal_QRS_Complexes != 0) {
                        if ((iQRS_Points.get(iTotal_QRS_Complexes) - iQRS_Points.get(iTotal_QRS_Complexes - 1)) > val) {
                            if ((i - iAverageQpointAt) >= 0 && (i + iAverageJpointAt) < iHistoryDataSize && msTotalQrsComplex < Constant.maxQrsCount) {

                                anaPoints.set(i - iAverageQpointAt, (double) Constant.pointQ);
                                anaPoints.set(i + iAverageJpointAt, (double) Constant.pointJ);
                                qPoint.set(msTotalQrsComplex, (double) (i - iAverageQpointAt));
                                if (giLog) {
                                    System.out.println(logTag+ "\n(1) iQRS_Points['" + iTotal_QRS_Complexes + "'] = '" + iQRS_Points.get(iTotal_QRS_Complexes) + "'\tiQRS_Points['" + (iTotal_QRS_Complexes - 1) + "'] = '" + iQRS_Points.get(iTotal_QRS_Complexes - 1) + "'\tand their difference='" + (iQRS_Points.get(iTotal_QRS_Complexes) - iQRS_Points.get(iTotal_QRS_Complexes - 1)) + "'\n");
                                }
                                if (giLog) {
                                    System.out.println(logTag+ "\nFirst (i-iAverageQpointAt) = '" + (i - iAverageQpointAt) + "," + (i + iAverageJpointAt) + "'\t(i+iAverageJpointAt) = %d\n");
                                }
                                msTotalQrsComplex++;
                                if (giLog) {
                                    System.out.println(logTag+ "\nFirst msTotalQRSComplex = '" + msTotalQrsComplex + "'\n");
                                }
                            } else {
                                if (giLog) {
                                    System.out.println(logTag+ "\nsecond (i-iAverageQpointAt) = '" + (i - iAverageQpointAt) + "'\t(i+iAverageJpointAt) = '" + (i + iAverageJpointAt) + "'\n");
                                }
                                anaPoints.set(i, 0d);
                            }
                        } else {
                            anaPoints.set(i, 0d);
                        }
                    } else {
                        if ((i - iAverageQpointAt) >= 0 && (i + iAverageJpointAt) < iHistoryDataSize && msTotalQrsComplex < Constant.maxQrsCount) {


                            anaPoints.set(i - iAverageQpointAt, (double) Constant.pointQ);
                            anaPoints.set(i + iAverageJpointAt, (double) Constant.pointJ);
                            qPoint.set(msTotalQrsComplex, (double) (i - iAverageQpointAt));

                            msTotalQrsComplex++;
                            if (giLog) {
                                System.out.println(logTag+ "\nSecond msTotalQRSComplex = '" + msTotalQrsComplex + "'\n");
                            }
                        } else {
                            anaPoints.set(i, 0d);
                        }
                    }
                    iTotal_QRS_Complexes++;
                }
            }
        }
        if (iTotal_RR_Intervals >= 1) {
            rrInterval = (float) iRR_Interval_Summation / (float) iTotal_RR_Intervals;
            if (rrInterval < Constant.maxMedWidth) {
                ////////// Formula of calculation of Heart Rate.////////////

                heartRate = 60 * Constant.teakPerSecond / rrInterval;
                totalPvc = iPVC_Count * (60 / Constant.totalAnalysisTime);

                System.out.println(logTag+ "\n\nrrInterval = '" + rrInterval + "'\tiRR_Interval_Summation = '" + iRR_Interval_Summation + "'\tiTotal_RR_Intervals = '" + iTotal_RR_Intervals + "'\tmsTotalQRSComplex = '" + msTotalQrsComplex + "'\n\n");

            } else {
                heartRate = totalPvc = 0;
                rrInterval = 0;
            }
        } else {
            heartRate = totalPvc = 0;
            rrInterval = 0;
        }
        if (giLog) {
            System.out.println(logTag+ "\nanaPoints are as follows\n");
            for (i = 0; i < iHistoryDataSize; i++) {
                if (anaPoints.get(i) == Constant.pointQ) {
                    System.out.println(logTag+ "Q point at '" + i + "'\n\n");
                }
                if (anaPoints.get(i) == Constant.maximumPoint) {
                    System.out.println(logTag+ "Maximum point at '" + i + "'\n\n");
                }
                if (anaPoints.get(i) == Constant.pointJ) {
                    System.out.println(logTag+ "J point at '" + i + "'\n\n");
                }
            }
            for (i = 0; i < iHistoryDataSize; i++) {
                if (anaPoints.get(i) == Constant.maximumPoint) {
                    System.out.println(logTag+ "'" + anaPoints.get(i) * 20 + "'\n");
                } else {
                    System.out.println(logTag+ "'" + anaPoints.get(i) * 10 + "'\n");
                }
            }
        }
        commonHrEt = heartRate;

        System.out.println(logTag+ "heartRate= " + heartRate + " iTotal_QRS_Complexes = " + iTotal_QRS_Complexes + " totalPvc= " + totalPvc + " iTotal_RR_Intervals= " + iTotal_RR_Intervals + " msRRIntervalmsRRInterval= " + rrInterval);


    }

    public void findMedianData(int iLeadName, EcgsLeadData[] analysisArray, int iLeadNamei) {
        logEnabled = false;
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
        int iHistoryDataSize = analysisArray.length;
        int miRpoint;
        // added by ekta
        if (logEnabled) {
            System.out.println(logTag+ "In FindMedianData for lead " + iLeadName);
        }
        iMedianData.add(0d);
        for (i = 0; i < Constant.maxMedWidth; i++) {
            medDataDetails.get(iLeadNamei).addMedianPoints(0f);
            iMedianData.add(0d);
        }
        //done
        lPositive = lNegative = 0;
        for (i = 0; i < msTotalQrsComplex; i++) {
            iPositivePeakPoint = iNegativePeakPoint = 0;
            for (j = (int) (qPoint.get(i) + 1), iEndPoint = (int) (qPoint.get(i) + qrsWidth); j <= iEndPoint; j++) {
                iMedDataDifference = analysisArray[j].getValueByLeadName(iLeadName) - analysisArray[(int) (qPoint.get(i).intValue())].getValueByLeadName(iLeadName);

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
            posPoint.set(i, (double) iPositivePeakPoint);
            negPoint.set(i, (double) iNegativePeakPoint);
            lPositive += iPositivePeakPoint;
            lNegative += iNegativePeakPoint;
        }

        if (msTotalQrsComplex == 0) {
            lPositive = lPositive;
            lNegative = lNegative;
        } else {
            lPositive = lPositive / msTotalQrsComplex;
            lNegative = lNegative / msTotalQrsComplex;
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
        iMedianWidth = (Constant.minMedWidth > rrInterval) ? Constant.minMedWidth : rrInterval;

        for (i = 0; i < msTotalQrsComplex; i++) {
            if ((qPoint.get(i) - Constant.leftOfQPoint) >= 0 && (qPoint.get(i) - Constant.leftOfQPoint + iMedianWidth) < iHistoryDataSize) {

                qrsCheck.set(i, true);
            } else {
                qrsCheck.set(i, false);
            }
        }
        for (i = 0; i < Constant.maxMedWidth; i++) {
            medDataSummation.set(i, 0d);
        }
        iQrsCount = 0;
        if (logEnabled) {
            System.out.println(logTag+ "\n\nmsTotalQRSComplex='" + msTotalQrsComplex + "'\tIn actual analysis\n\n");
        }

        for (i = 0; i < msTotalQrsComplex; i++) {
            if (qrsCheck.get(i)) {
                iIndex = (int) ((qPoint.get(i)) - Constant.leftOfQPoint);
                iMedDataDifference = analysisArray[(int) (qPoint.get(i) + 0)].getValueByLeadName(iLeadName);

                for (j = 0; j < iMedianWidth; iIndex++, j++) {
                    // TODO casting By vipul solanki
                    iIndex = (iIndex);
                    //	todo gaurav	//	medDataSummation.get(j) += parseInt(msAnalysisArray[iIndex][iLeadName])+parseInt(iMedDataDifference);
                    medDataSummation.set(j, medDataSummation.get(j) + (analysisArray[iIndex].getValueByLeadName(iLeadName) + iMedDataDifference));
                    if (iLeadNamei == 7) { // Lead I

                    }
                }
                if (logEnabled) {
                    System.out.println(logTag+ "\nData end\n");
                }
                iQrsCount++;
            }
        }

        if (iQrsCount > 0) {
            Double iDisplayOffset;
            for (i = 0; i < iMedianWidth; i++) {

                iMedianData.set(i, (medDataSummation.get(i) / iQrsCount));


            }
            //
            iDisplayOffset = iMedianData.get(Constant.leftOfQPoint);//-(int)0x07FF ;
            dGrad = (double) (iMedianData.get(Math.round((rrInterval == 0 ? 1 : rrInterval)) - 1) - (double) iMedianData.get(0)) / (double) rrInterval;


            iMedianData.set(0, iMedianData.get(0) - iDisplayOffset);

            for (i = 1; i < iMedianWidth; i++) {

                iMedianData.set(i, iMedianData.get(i) - (int) (dGrad * i));

                iMedianData.set(i, iMedianData.get(i) - iDisplayOffset);

            }

            for (i = Math.round(iMedianWidth); i < Constant.maxMedWidth; i++) {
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
            sPostJpoint = anaSetup.getMsPostJPoint();
            iPosition = Constant.leftOfQPoint;
            medDataDetails.get(iLeadNamei).SetMedianPoints(iPosition, (float) Constant.pointQ);
            iPosition = Math.round(Constant.leftOfQPoint + startOfQrsComplex);
            miRpoint = iPosition;
            medDataDetails.get(iLeadNamei).SetMedianPoints(iPosition, (float) Constant.maximumPoint);
            iPosition = Math.round(Constant.leftOfQPoint + qrsWidth);
            medDataDetails.get(iLeadNamei).SetMedianPoints(iPosition, (float) Constant.pointJ);
            logEnabled = false;
            if (logEnabled) {
                System.out.println(logTag+ "POINT_J set at '" + (iPosition) + "'\n");
            }
            iMedDataDifference = (sPostJpoint + 1) * 10 * Constant.teakPerSecond / 1000;
            iPosition = Math.round(Constant.leftOfQPoint + qrsWidth + iMedDataDifference);
            medDataDetails.get(iLeadNamei).SetMedianPoints(iPosition, (float) Constant.pointSt);
            anaPoints.set(iPosition, (double) Constant.pointSt);//added newly to store POINT_ST value
            lSTvalue = (float) (iMedianData.get(Math.round(Constant.leftOfQPoint + qrsWidth + iMedDataDifference)) - iMedianData.get(Constant.leftOfQPoint)); // value in mm with 10x
            medDataDetails.get(iLeadNamei).setMsStAmplitude((lSTvalue * 500 / 4096));
            if (sPostJpoint > 3) {
                iCenterPoint = Math.round(Constant.leftOfQPoint + qrsWidth + (iMedDataDifference / 2));
                iOffSet = (20 * Constant.teakPerSecond / 1000) + 1;    // 20 msec
                lSTvalue = (float) (iMedianData.get(iCenterPoint + iOffSet) - iMedianData.get(iCenterPoint - iOffSet));
                lSTvalue = lSTvalue * 1000 / 40;
                medDataDetails.get(iLeadNamei).setMsStSlope((lSTvalue * 50 / 4096));                    // value in mV/s with 10x
            } else {
                lSTvalue = (float) (iMedianData.get(Math.round(Constant.leftOfQPoint + qrsWidth + iMedDataDifference)) - iMedianData.get(Math.round(Constant.leftOfQPoint + qrsWidth)));
                lSTvalue = (int) (lSTvalue * 1000 / (long) ((sPostJpoint + 1) * 10L));
                medDataDetails.get(iLeadNamei).setMsStSlope((lSTvalue * 50 / 4096));    // value in mV/s with 10x
            }
            //All Set methods for class CMedianDataDetails
            medDataDetails.get(iLeadNamei).setMbOk(true);
            medDataDetails.get(iLeadNamei).setMsFault(0);
            medDataDetails.get(iLeadNamei).setMsWidth(iMedianWidth);
            medDataDetails.get(iLeadNamei).setMsMiddlePoint((iPositivePeakPoint + iNegativePeakPoint) / 2);
            medDataDetails.get(iLeadNamei).setMsRRInterval(rrInterval);
            medDataDetails.get(iLeadNamei).SetMedianData(iMedianData);
        } else if ((sMedianFault = Math.round(medDataDetails.get(iLeadNamei).getMsFault())) < Constant.maxFault) {
            Double iDisplayOffset;
            iDisplayOffset = iMedianData.get(Constant.leftOfQPoint); // -(int)0x07FF ;
            if (Math.round(rrInterval) != 0) {
                dGrad = ((iMedianData.get(Math.round(rrInterval) - 1) - iMedianData.get(0)) / rrInterval);
            } else {
                dGrad = ((iMedianData.get(Math.round(rrInterval)) - iMedianData.get(0)) / rrInterval);
            }

            iMedianData.set(0, (iMedianData.get(0) - iDisplayOffset));
            for (i = 1, dDiff = (float) dGrad; i < iMedianWidth; i++, dDiff += dGrad) {

                iMedianData.set(i, (iMedianData.get(i) - dDiff));
                iMedianData.set(i, iMedianData.get(i) - iDisplayOffset);

            }

            for (i = Math.round(iMedianWidth); i < Constant.maxMedWidth; i++) {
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
            medDataDetails.get(iLeadNamei).setMbOk(true);
            sMedianFault++;
            medDataDetails.get(iLeadNamei).setMsWidth(iMedianWidth);
            medDataDetails.get(iLeadNamei).setMsRRInterval(rrInterval);
        } else {
            medDataDetails.get(iLeadNamei).setMbOk(false);
        }

    }

    public void dynamicMedianSelection() {
        logEnabled = false;
        int i, iDynamicLead;
        ArrayList<Float> iStAmplitude = new ArrayList<Float>();
        ArrayList<Boolean> bDynamicOk = new ArrayList<Boolean>();
        for (i = 0; i < Constant.totalLeads; i++) {
            bDynamicOk.add(medDataDetails.get(i).isMbOk());
            if (logEnabled) {
                System.out.println(logTag+ "medDataDetails[i].GetMedDataCheck();" + medDataDetails.get(i).isMbOk());
            }
            iStAmplitude.add(medDataDetails.get(i).getMsStAmplitude());
            if (i == 3) {
                iStAmplitude.set(i, (iStAmplitude.get(i) * -1));
            } else {
                iStAmplitude.set(i, iStAmplitude.get(i));
                //iStAmplitude[i] = iStAmplitude[i];
                //todo log
                if (logEnabled) {
                    System.out.println(logTag+ "iStAmplitude[i]" + iStAmplitude.get(i));
                }
            }
        }
        for (i = 0; i < Constant.totalLeads && !(bDynamicOk.get(i)); i++) {
            if (i < Constant.totalLeads) {
                for (iDynamicLead = i, i = i + 1; i < Constant.totalLeads; i++) {
                    if (bDynamicOk.get(i) && iStAmplitude.get(i) < iStAmplitude.get(iDynamicLead)) {
                        iDynamicLead = i;
                        if (logEnabled) {
                            System.out.println(logTag+ "iDynamicLead" + iDynamicLead);
                        }

                    } else {
                    }
                }
            } else {
            }
        }

    }

    public InterpretationResult detailedAnalysis(EcgsLeadData[] msAnalysisArray) {
        logEnabled = false;
        int iYY = 0, iDD = 0, iMM = 0;
        int siPostJpoint = anaSetup.getMsPostJPoint();
        Interpretation1 obj = new Interpretation1();
        obj.initializeAnalysis(commonHrEt);
        if (logEnabled) {
            System.out.println(logTag+ "siPostJpoint" + siPostJpoint);
        }

        obj.FillInputData(msAnalysisArray, anaPoints, siPostJpoint, iYY);

        return obj.analyse(opAxis);

    }
}
