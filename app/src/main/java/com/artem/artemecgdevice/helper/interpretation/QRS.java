package com.artem.artemecgdevice.helper.interpretation;



import android.util.Log;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

public class QRS {
    String filename;
    File file1;
    FileWriter fw1;
    BufferedWriter bw1;
    PrintWriter out;
    int val = 0;
    int iHistoryDataSize = 0;
    int iDone0;
    int iPositiveAt = 0;
    int iNegativeAt = 0;
    int iPosQrsCount = 0;
    float iCount = 0.0F;
    int iNegQrsCount = 0;
    int lTotalPosQrs = 0;
    int lTotalNegQrs = 0;
    ArrayList<Integer> iPosQrsLead = new ArrayList();
    ArrayList<Integer> iNegQrsLead = new ArrayList();
    ArrayList<Integer> iQrsLead = new ArrayList();
    ArrayList<EcgsLeadData> msAnaDataDifference = new ArrayList();
    boolean iDone;
    int TOTAL_lEADS = 12;
    ArrayList<NegativelPositiveQrs> NParray = new ArrayList();
    ArrayList<Integer> msTraceRhythmLeads = new ArrayList();
    double[] msAnalysisArray;
    ArrayList<Boolean> msTraceQrs = new ArrayList();
    boolean mbMonoPhasicLeads = true;
    ArrayList<Double> msAbsoluteAnaDataDifference = new ArrayList();
    ArrayList<Double> msAnaPoints = new ArrayList();
    ArrayList<Double> msAnaRhythmCheck = new ArrayList();
    double minflatv;
    int msTraceAllQrst;
    ArrayList<Double> mlMedDataSummation = new ArrayList();
    double msFault;
    double msWidth;
    double msMiddlePoint;
    float msRRInterval;
    double msStAmplitude;
    double msStSlope;
    ArrayList<Double> miMedData = new ArrayList();
    ArrayList<Double> mcPoints = new ArrayList();
    ArrayList<Double> msQPoint = new ArrayList();
    ArrayList<Double> msMaximumPoint = new ArrayList();
    ArrayList<Double> msPosPoint = new ArrayList();
    ArrayList<Double> msNegPoint = new ArrayList();
    ArrayList<Boolean> msQrsCheck = new ArrayList();
    double[] MedianDataDetailsObject;
    boolean giLog = true;
    AnalysisSetup moAnaSetup;
    boolean iQrsDet = false;
    ArrayList<MedianDataDetails> moMedDataDetails = new ArrayList();
    int msPostJpoint;
    boolean mbOk = false;
    int msMinRRInterval;
    int msMaxRRInterval;
    float msHeartRate;
    float msTotalPVC;
    float msQRSWidth;
    float msStartOfQRSComplex;
    public static int msTotalQRSComplex = 0;
    Axis opAxis = new Axis(0, 0, 0);
    int counter = 0;



    public EcgsLeadData[] _5000TO2400(EcgsLeadData[] data10sec) throws Exception {
        EcgsLeadData[] Outputarray = new EcgsLeadData[2400];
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

    public ArrayList<EcgsLeadData> _2400TO800(EcgsLeadData[] data10sec) throws Exception {
        ArrayList<EcgsLeadData> Outputarray = new ArrayList();
        if (data10sec.length != 0) {
            for(int i = 0; i <= data10sec.length; ++i) {
                if (i % 2 != 0 && i % 3 != 0 && i % 20 != 0) {
                    Outputarray.add(data10sec[i]);
                }
            }
        }

        return Outputarray;
    }

    public void _init(EcgsLeadData[] _12leadarray) {
        this.iHistoryDataSize = _12leadarray.length;
        this.msFault = 0.0;
        this.msWidth = 0.0;
        this.msMiddlePoint = 0.0;
        this.msRRInterval = 0.0F;
        this.msStAmplitude = 0.0;
        this.msStSlope = 0.0;

        int i;
        for(i = 0; i < 360; ++i) {
            this.miMedData.add(0.0);
            this.mcPoints.add(0.0);
        }

        for(i = 0; i < this.iHistoryDataSize; ++i) {
            this.msAnaPoints.add(0.0);
            this.msAnaRhythmCheck.add(0.0);
            this.msAbsoluteAnaDataDifference.add(0.0);
            this.msQPoint.add(0.0);
        }

        for(i = 0; i < 360; ++i) {
            this.mlMedDataSummation.add(0.0);
        }

        for(i = 0; i < 12; ++i) {
            this.msTraceQrs.add(false);
        }

        for(i = 0; i < 12; ++i) {
            this.moMedDataDetails.add(new MedianDataDetails(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, false, 0.0F));
        }

        for(i = 0; i < 3; ++i) {
            this.msTraceRhythmLeads.add(0);
        }

        for(i = 0; i < 50; ++i) {
            this.msMaximumPoint.add(0.0);
            this.msQPoint.add(0.0);
            this.msPosPoint.add(0.0);
            this.msNegPoint.add(0.0);
            this.msQrsCheck.add(false);
        }

    }

    public InterpretationResult findPositiveNegativeQrs(EcgsLeadData[] msAnalysisArray) {
        this.msAnaDataDifference.add(new EcgsLeadData(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0));
        this.moAnaSetup = new AnalysisSetup(7);

        int Lead;
        for(Lead = 1; Lead < this.iHistoryDataSize; ++Lead) {
            EcgsLeadData a = msAnalysisArray[Lead];
            EcgsLeadData b = msAnalysisArray[Lead - 1];
            this.msAnaDataDifference.add(this.getdiff(a, b));
        }

        int i;
        for(i = 0; i < 12; ++i) {
            Lead = i + 1;
            NegativelPositiveQrs nPObject = this.QRSdetection(this.msAnaDataDifference, Lead, i);
            this.NParray.add(nPObject);
        }

        this.iQrsDet = true;
        if (this.iQrsDet) {
            this.rs_qs_wave_detection_auto(msAnalysisArray, i);
        }

        this.iQrsDet = false;
        this.FindQRSComplex(msAnalysisArray);

        for(i = 0; i < 12; ++i) {
            Lead = i + 1;
            if (this.giLog) {
                System.out.println(76 + Lead);
            }

            this.findMedianData(Lead, msAnalysisArray, i);
        }

        this.dynamicMedianSelection();

        return DetailedAnalysis(msAnalysisArray);
    }

    public NegativelPositiveQrs QRSdetection(ArrayList<EcgsLeadData> msAnaDataDifference, int LNo, int i) {
        boolean giLog = false;
        this.iCount = 0.0F;
        ArrayList<Float> lPositiveQrs = new ArrayList();
        ArrayList<Float> lNegativeQrs = new ArrayList();

        lPositiveQrs.add(0.0F);
        lNegativeQrs.add(0.0F);

        for(int j = 0; j < this.iHistoryDataSize; ++j) {
            if (Math.abs(((EcgsLeadData)msAnaDataDifference.get(j)).getvalueByLeadname(LNo)) >= 102) {
                this.iDone = false;

                int k;
                int l;
                for(k = j; !this.iDone && k < this.iHistoryDataSize - 40; ++k) {
                    for(l = 0; l < 40 && Math.abs(((EcgsLeadData)msAnaDataDifference.get(k + l)).getvalueByLeadname(LNo)) < 102; ++l) {
                    }

                    if (l == 40) {
                        this.iDone = true;
                    }
                }

                if (giLog) {
                    System.out.println("Found AQRSTHRESH at '" + j + "' Width  '" + (k - j) + "'");
                }

                if (this.iDone && k - j > 10 && k - j < 40) {
                    if (giLog) {
                        System.out.println("Width Criteria Satisfied");
                    }

                    this.iPositiveAt = this.iNegativeAt = j;

                    for(l = j + 1; l < k; ++l) {
                        if (((EcgsLeadData)msAnaDataDifference.get(this.iPositiveAt)).getvalueByLeadname(LNo) < ((EcgsLeadData)msAnaDataDifference.get(l)).getvalueByLeadname(LNo)) {
                            this.iPositiveAt = l;
                        }

                        if (((EcgsLeadData)msAnaDataDifference.get(this.iNegativeAt)).getvalueByLeadname(LNo) > ((EcgsLeadData)msAnaDataDifference.get(l)).getvalueByLeadname(LNo)) {
                            this.iNegativeAt = l;
                        }
                    }

                    if (giLog) {
                        System.out.println("PostiveAt '" + this.iPositiveAt + "' NegativeAt '" + this.iNegativeAt + "'");
                    }

                    if (this.iPositiveAt < this.iNegativeAt) {
                        lPositiveQrs.set(0, (Float)lPositiveQrs.get(0) + (float)((EcgsLeadData)msAnaDataDifference.get(this.iPositiveAt)).getvalueByLeadname(LNo));
                    } else {
                        lNegativeQrs.set(0, (Float)lNegativeQrs.get(0) + (float)Math.abs(((EcgsLeadData)msAnaDataDifference.get(this.iNegativeAt)).getvalueByLeadname(LNo)));
                    }

                    ++this.iCount;
                    j = k + 40 - 1;
                } else {
                    j = k;
                }
            }
        }

        if (this.iCount != 0.0F) {
            lPositiveQrs.set(0, (Float)lPositiveQrs.get(0) / this.iCount);
            lNegativeQrs.set(0, (Float)lNegativeQrs.get(0) / this.iCount);
            if (giLog) {
                System.out.println(this.iCount);
            }
        }

        if (giLog) {
            System.out.println("Count '" + this.iCount + "' lPositiveQrs '" + lPositiveQrs.get(0) + "' lNegativeQrs '" + lNegativeQrs.get(0) + "'");
        }

        return new NegativelPositiveQrs((Float)lNegativeQrs.get(0), (Float)lPositiveQrs.get(0));
    }

    public EcgsLeadData getdiff(EcgsLeadData a, EcgsLeadData b) {
        return new EcgsLeadData(this.getabsvalue(a.getL1() - b.getL1()), this.getabsvalue(a.getL2() - b.getL2()), this.getabsvalue(a.getL3() - b.getL3()), this.getabsvalue(a.getL4() - b.getL4()), this.getabsvalue(a.getL5() - b.getL5()), this.getabsvalue(a.getL6() - b.getL6()), this.getabsvalue(a.getL7() - b.getL7()), this.getabsvalue(a.getL8() - b.getL8()), this.getabsvalue(a.getL9() - b.getL9()), this.getabsvalue(a.getL10() - b.getL10()), this.getabsvalue(a.getL11() - b.getL11()), this.getabsvalue(a.getL12() - b.getL12()));
    }

    public int getabsvalue(int value) {
        int returnval = Math.abs(value) < 102 ? 0 : value;
        return returnval;
    }
    public void rs_qs_wave_detection_auto(EcgsLeadData[] msAnalysisArray, int k) {
        giLog = false;
        lTotalPosQrs = 0;
        iPosQrsCount = 0;
        Log.d("QRS :", "rs_qs_wave_detection_auto");
        for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
            iPosQrsLead.add(-1);
            val = 0;
            for (int j = 0; j < Constant.TOTAL_LEADS; j++) {
                NegativelPositiveQrs NParrayObject = NParray.get(j);
                if (giLog) {
                    Log.d("QRS :", "RS wave lPositiveQrs['" + j + "']='" + NParrayObject.getP() + "'");
                }
                if (val < NParrayObject.getP()) {

                    val = (int) NParrayObject.getP();
                    iPosQrsLead.set(i, j);
                }
            }
            if (giLog) {
                Log.d("QRS :", "RS wave val= '" + val + "'");
            }
            if (val > 0) {
                if (giLog) {
                    Log.d("QRS :", "Found '" + iPosQrsLead.get(i) + "', PositiveQRS is '" + val + "'");
                }
                lTotalPosQrs += val;
                NParray.get(iPosQrsLead.get(i)).setP(0);
                ++iPosQrsCount;
            }
        }
        if (giLog) {
            Log.d("QRS :", "TotalPosQRS '" + lTotalPosQrs + "' PosQRSCount '" + iPosQrsCount + "'");
        }
        Log.d("QRS :", "QS wave detection");
        lTotalNegQrs = 0;
        iNegQrsCount = 0;
        for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
            iNegQrsLead.add(i, -1);
            val = 0;
            for (int j = 0; j < Constant.TOTAL_LEADS; j++) {
                NegativelPositiveQrs nObject = NParray.get(j);
                if (giLog) {
                    Log.d("QRS :", "QS wave lNegativeQrs['" + j + "']='" + nObject.getN() + "'");
                }
                if (val < nObject.getN()) {
                    val = (int) nObject.getN();
                    //iNegQrsLead[i] = j;
                    iNegQrsLead.set(i, j);
                }
            }
            if (giLog) {
                Log.d("QRS :", "QS wave val='" + val + "'");
            }
            if (val > 0) {
                if (giLog) {
                    Log.d("QRS :", "Found '" + iNegQrsLead.get(i) + "' NegativeQRS is '" + val + "'");
                }
                lTotalNegQrs += val;
                NParray.get(iNegQrsLead.get(i)).setN(0);
                iNegQrsCount++;
            }
        }
        Log.d("QRS :", "QS wave detection: negative done");

        if (giLog) {
            Log.d("QRS :", "TotalNegQRS '" + lTotalNegQrs + "' NegQRSCount '" + iNegQrsCount + "'");
        }
        if (iPosQrsCount == Constant.TOTAL_RHYTHM_LEADS && iNegQrsCount == Constant.TOTAL_RHYTHM_LEADS) {
            if (giLog) {
                Log.d("QRS :", "(1) iPosQrsCount= '" + iPosQrsCount + "' iNegQrsCount= '" + iNegQrsCount + "'");
            }
            if (lTotalPosQrs > lTotalNegQrs) {
                if (giLog) {
                    Log.d("QRS :", "(1-1) lTotalPosQrs='" + lTotalPosQrs + "'\tlTotalNegQrs='" + lTotalNegQrs + "'");
                    Log.d("QRS :", "Equal count, RS wins");
                }
                for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
                    //iQrsLead[i] = iPosQrsLead[i];
                    iQrsLead.add(iPosQrsLead.get(i));
                }
                msTraceAllQrst = (int) ((lTotalPosQrs > Constant.AQRSTALL) ? lTotalPosQrs : 0);
            } else {
                if (giLog) {
                    Log.d("QRS :", "(1-2) lTotalPosQrs='" + lTotalPosQrs + "'\tlTotalNegQrs='" + lTotalNegQrs + "'");
                    Log.d("QRS :", "Equal count, QS wins");
                }
                for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
                    //iQrsLead[i] = iNegQrsLead[i];
                    iQrsLead.add(iNegQrsLead.get(i));
                }
                msTraceAllQrst = (int) ((lTotalNegQrs > Constant.AQRSTALL) ? lTotalNegQrs : 0);
            }
        } else if (iPosQrsCount == Constant.TOTAL_RHYTHM_LEADS && iNegQrsCount < Constant.TOTAL_RHYTHM_LEADS) {
            if (giLog) {
                Log.d("QRS :", "(2) iPosQrsCount='" + iPosQrsCount + "'\tiNegQrsCount='" + iNegQrsCount + "'");
                Log.d("QRS :", "RS wins");
            }

            for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
                //iQrsLead[i] = iPosQrsLead[i];
                iQrsLead.add(iPosQrsLead.get(i));
            }
            msTraceAllQrst = (int) ((lTotalPosQrs > Constant.AQRSTALL) ? lTotalPosQrs : 0);
        } else if (iPosQrsCount < Constant.TOTAL_RHYTHM_LEADS && iNegQrsCount == Constant.TOTAL_RHYTHM_LEADS) {
            if (giLog) {
                Log.d("QRS :", "(3) iPosQrsCount='" + iPosQrsCount + "'\tiNegQrsCount='" + iNegQrsCount + "'");
                Log.d("QRS :", "QS wins");
            }
            for (int i = 0; i < Constant.TOTAL_RHYTHM_LEADS; i++) {
                //iQrsLead[i] = iNegQrsLead[i];
                iQrsLead.add(iNegQrsLead.get(i));
            }
            msTraceAllQrst = (int) ((lTotalNegQrs > Constant.AQRSTALL) ? lTotalNegQrs : 0);
        } else {
            if (giLog) {
                Log.d("QRS :", "(4) iPosQrsCount='" + iPosQrsCount + "'\tiNegQrsCount='" + iNegQrsCount + "'");
                Log.d("QRS :", "No luck, default Rhythm leads selected");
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

 /*   public void rs_qs_wave_detection_auto(EcgsLeadData[] msAnalysisArray, int k) {
        this.giLog = false;
        this.lTotalPosQrs = 0;
        this.iPosQrsCount = 0;
        System.out.println("rs_qs_wave_detection_auto");


        int i;
        NegativelPositiveQrs nObject;
        for(i = 0; i < 3; ++i) {
            this.iPosQrsLead.add(-1);
            this.val = 0;

            for(i = 0; i < 12; ++i) {
                nObject = (NegativelPositiveQrs)this.NParray.get(i);
                if (this.giLog) {
                    System.out.println("RS wave lPositiveQrs['" + i + "']='" + nObject.getP() + "'");
                }

                if ((float)this.val < nObject.getP()) {
                    this.val = (int)nObject.getP();
                    this.iPosQrsLead.set(i, i);
                }
            }

            if (this.giLog) {
                System.out.println("RS wave val= '" + this.val + "'");
            }

            if (this.val > 0) {
                if (this.giLog) {
                    System.out.println("Found '" + this.iPosQrsLead.get(i) + "', PositiveQRS is '" + this.val + "'");
                }

                this.lTotalPosQrs += this.val;
                ((NegativelPositiveQrs)this.NParray.get((Integer)this.iPosQrsLead.get(i))).setP(0.0F);
                ++this.iPosQrsCount;
            }
        }

        if (this.giLog) {
            System.out.println("TotalPosQRS '" + this.lTotalPosQrs + "' PosQRSCount '" + this.iPosQrsCount + "'");
        }

        System.out.println("QS wave detection");
        this.lTotalNegQrs = 0;
        this.iNegQrsCount = 0;

        for(i = 0; i < 3; ++i) {
            this.iNegQrsLead.add(i, -1);
            this.val = 0;

            for(i = 0; i < 12; ++i) {
                nObject = (NegativelPositiveQrs)this.NParray.get(i);
                if (this.giLog) {
                    System.out.println("QS wave lNegativeQrs['" + i + "']='" + nObject.getN() + "'");
                }

                if ((float)this.val < nObject.getN()) {
                    this.val = (int)nObject.getN();
                    this.iNegQrsLead.set(i, i);
                }
            }

            if (this.giLog) {
                System.out.println("QS wave val='" + this.val + "'");
            }

            if (this.val > 0) {
                if (this.giLog) {
                    System.out.println("Found '" + this.iNegQrsLead.get(i) + "' NegativeQRS is '" + this.val + "'");
                }

                this.lTotalNegQrs += this.val;
                ((NegativelPositiveQrs)this.NParray.get((Integer)this.iNegQrsLead.get(i))).setN(0.0F);
                ++this.iNegQrsCount;
            }
        }

        if (this.giLog) {
            System.out.println("TotalNegQRS '" + this.lTotalNegQrs + "' NegQRSCount '" + this.iNegQrsCount + "'");
        }

        if (this.iPosQrsCount == 3 && this.iNegQrsCount == 3) {
            if (this.giLog) {
                System.out.println("(1) iPosQrsCount= '" + this.iPosQrsCount + "' iNegQrsCount= '" + this.iNegQrsCount + "'");
            }

            if (this.lTotalPosQrs > this.lTotalNegQrs) {
                if (this.giLog) {
                    System.out.println("(1-1) lTotalPosQrs='" + this.lTotalPosQrs + "'\tlTotalNegQrs='" + this.lTotalNegQrs + "'");
                    System.out.println("Equal count, RS wins");
                }

                for(i = 0; i < 3; ++i) {
                    this.iQrsLead.add((Integer)this.iPosQrsLead.get(i));
                }

                this.msTraceAllQrst = this.lTotalPosQrs > 800 ? this.lTotalPosQrs : 0;
            } else {
                if (this.giLog) {
                    System.out.println("(1-2) lTotalPosQrs='" + this.lTotalPosQrs + "'\tlTotalNegQrs='" + this.lTotalNegQrs + "'");
                    System.out.println("Equal count, QS wins");
                }

                for(i = 0; i < 3; ++i) {
                    this.iQrsLead.add((Integer)this.iNegQrsLead.get(i));
                }

                this.msTraceAllQrst = this.lTotalNegQrs > 800 ? this.lTotalNegQrs : 0;
            }
        } else if (this.iPosQrsCount == 3 && this.iNegQrsCount < 3) {
            if (this.giLog) {
                System.out.println("(2) iPosQrsCount='" + this.iPosQrsCount + "'\tiNegQrsCount='" + this.iNegQrsCount + "'");
                System.out.println("RS wins");
            }

            for(i = 0; i < 3; ++i) {
                this.iQrsLead.add((Integer)this.iPosQrsLead.get(i));
            }

            this.msTraceAllQrst = this.lTotalPosQrs > 800 ? this.lTotalPosQrs : 0;
        } else if (this.iPosQrsCount < 3 && this.iNegQrsCount == 3) {
            if (this.giLog) {
                System.out.println("(3) iPosQrsCount='" + this.iPosQrsCount + "'\tiNegQrsCount='" + this.iNegQrsCount + "'");
                System.out.println("QS wins");
            }

            for(i = 0; i < 3; ++i) {
                this.iQrsLead.add((Integer)this.iNegQrsLead.get(i));
            }

            this.msTraceAllQrst = this.lTotalNegQrs > 800 ? this.lTotalNegQrs : 0;
        } else {
            if (this.giLog) {
                System.out.println("(4) iPosQrsCount='" + this.iPosQrsCount + "'\tiNegQrsCount='" + this.iNegQrsCount + "'");
                System.out.println("No luck, default Rhythm leads selected");
            }

            for(i = 0; i < 3; ++i) {
                this.iQrsLead.add(Integer.parseInt(((Integer)this.msTraceRhythmLeads.get(i)).toString()));
            }

            this.msTraceAllQrst = 0;
        }

        int iAnaLeads = 3;

        for(i = 1; i < this.iHistoryDataSize; ++i) {
            this.val = 0;

            for(int j = 0; j < 3; ++j) {
                int LNumber = (Integer)this.iQrsLead.get(j) + 1;
                this.val += msAnalysisArray[i].getvalueByLeadname(LNumber) - msAnalysisArray[i - 1].getvalueByLeadname(LNumber);
                if (j == 1) {
                }
            }

            ((EcgsLeadData)this.msAnaDataDifference.get(i)).setL1(this.val / iAnaLeads);
            ((EcgsLeadData)this.msAnaDataDifference.get(i)).setL2(this.val / iAnaLeads);
            ((EcgsLeadData)this.msAnaDataDifference.get(i)).setL3(this.val / iAnaLeads);
            ((EcgsLeadData)this.msAnaDataDifference.get(i)).setL4(this.val / iAnaLeads);
            ((EcgsLeadData)this.msAnaDataDifference.get(i)).setL5(this.val / iAnaLeads);
            ((EcgsLeadData)this.msAnaDataDifference.get(i)).setL6(this.val / iAnaLeads);
            ((EcgsLeadData)this.msAnaDataDifference.get(i)).setL7(this.val / iAnaLeads);
            ((EcgsLeadData)this.msAnaDataDifference.get(i)).setL8(this.val / iAnaLeads);
            ((EcgsLeadData)this.msAnaDataDifference.get(i)).setL9(this.val / iAnaLeads);
            ((EcgsLeadData)this.msAnaDataDifference.get(i)).setL10(this.val / iAnaLeads);
            ((EcgsLeadData)this.msAnaDataDifference.get(i)).setL11(this.val / iAnaLeads);
            ((EcgsLeadData)this.msAnaDataDifference.get(i)).setL12(this.val / iAnaLeads);
        }

        for(i = 0; i < 12; ++i) {
            this.msTraceQrs.add(false);
        }

        for(i = 0; i < 3; ++i) {
            this.msTraceQrs.add((Integer)this.iQrsLead.get(i), true);
        }

    }*/

    public void FindQRSComplex(EcgsLeadData[] msAnalysisArray) {
       // boolean i = false;
       // boolean j = false;
       // boolean k = false;
       // boolean iEndPoint = false;
       // boolean a = false;
       // boolean iCuts = false;
       // boolean iMaximumValue = false;
       // boolean iMaximumValueAt = false;
       // boolean iQpointAt = false;
       // boolean iJpointAt = false;
        int iAverageQpointAt = 0;
        int iAverageJpointAt = 0;
        int iCount = 0;
     //   boolean minflatv = false;
        boolean iFirst_Q_Point = false;
        boolean iLast_Q_Point = false;
        boolean iHeartRateCount = false;
        int iPVC_Count = 0;
        boolean iRegular_Rhythm = false;
        boolean iIrregular_Rhythm = false;
        boolean iCurrent_Q_Point = false;
        int iPrevious_Q_Point = 0;
        int iRR_Interval_Summation = 0;
        int iTotal_RR_Intervals = 0;
        boolean iPosition1 = false;
        boolean iPosition2 = false;
        boolean iPosition3 = false;
       // boolean iDifferenceValue = false;
        ArrayList<Float> iQRS_Points = new ArrayList();
       // boolean iHistoryDataSize = true;
        if (this.msTraceAllQrst != 0) {
            int var10000 = this.msTraceAllQrst / 30;
        } else {
            boolean var49 = true;
        }

        int iThresholdQRSValue = 51;
        boolean giLog = false;
        int iTotal_QRS_Complexes = 0;
        int iHistoryDataSize = msAnalysisArray.length;
        int minflatv = iThresholdQRSValue / 2;
        if (minflatv < 28) {
            minflatv = 28;
        }

        if (minflatv > 75) {
            minflatv = 75;
        }

        if (giLog) {
            System.out.println("msTraceAllQrst='" + this.msTraceAllQrst + "'\tminflatv='" + minflatv + "'");
        }

        if (giLog) {
            System.out.println("Original iThresholdQRSValue='" + iThresholdQRSValue + "'");
        }

        if (giLog) {
            if (this.mbMonoPhasicLeads) {
                System.out.println("Monophasic rhythm leads");
            } else {
                System.out.println("Biphasic rhythm leads");
            }
        }

        int i;
        int iCuts;
        int iDifferenceValue;
        do {
            iCuts = 0;

            for(i = 0; i < iHistoryDataSize; ++i) {
                if (this.mbMonoPhasicLeads) {
                    iDifferenceValue = ((EcgsLeadData)this.msAnaDataDifference.get(i)).getL1();
                } else {
                    iDifferenceValue = Integer.parseInt(((Double)this.msAbsoluteAnaDataDifference.get(i)).toString());
                }

                if (iDifferenceValue > iThresholdQRSValue) {
                    ++iCuts;
                    i += 40;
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
                System.out.println("Number of cuts='" + iCuts + "'");
            }
        } while(iCuts < 5 && iThresholdQRSValue > 30);

        if (iCuts >= 5) {
            minflatv = iThresholdQRSValue / 2;
            if (minflatv < 28) {
                minflatv = 28;
            }

            if (minflatv > 75) {
                minflatv = 75;
            }

            if (giLog) {
                System.out.println("\n(1) Final iThresholdQRSValue='" + iThresholdQRSValue + "'\n");
            }

            iThresholdQRSValue = (int)((double)iThresholdQRSValue * 0.9);
            if (iThresholdQRSValue <= minflatv) {
                iThresholdQRSValue = minflatv + 1;
            }

            if (giLog) {
                System.out.println("\n(2) Final iThresholdQRSValue='" + iThresholdQRSValue + "'\n");
            }

            iCount = 0;
            iAverageJpointAt = 0;
            iAverageQpointAt = 0;
            iIrregular_Rhythm = false;
            iRegular_Rhythm = false;
            msTotalQRSComplex = 0;
            iCurrent_Q_Point = true;
            iLast_Q_Point = true;
            iFirst_Q_Point = true;
            this.msMinRRInterval = iHistoryDataSize;
            this.msMaxRRInterval = 0;
            iPVC_Count = 0;
            iHeartRateCount = false;
            iRR_Interval_Summation = 0;
            iTotal_RR_Intervals = 0;
            iPosition1 = false;
            iPosition2 = false;
            iPosition3 = false;

            for(i = 0; i < iHistoryDataSize; ++i) {
                this.msAnaPoints.set(i, 0.0);
                this.msAnaRhythmCheck.set(i, 0.0);
            }

            for(i = 0; i < 50; ++i) {
                this.msQPoint.add(0.0);
            }

            for(i = 0; i < iHistoryDataSize; ++i) {
                if (this.mbMonoPhasicLeads) {
                    iDifferenceValue = ((EcgsLeadData)this.msAnaDataDifference.get(i)).getL1();
                } else {
                    iDifferenceValue = Integer.parseInt(((Double)this.msAbsoluteAnaDataDifference.get(i)).toString());
                }

                if (iDifferenceValue > iThresholdQRSValue) {
                    int iMaximumValue = iDifferenceValue;
                    int iMaximumValueAt = i;
                    if (giLog) {
                        System.out.println("\nOld Maximum value='" + iDifferenceValue + "'\tMaximum Value At='" + i + "'\n");
                    }

                    int iEndPoint = i + 40;
                    int j;
                    if (((EcgsLeadData)this.msAnaDataDifference.get(i)).getvalueByLeadname(i) >= 0) {
                        for(j = i + 1; j < iHistoryDataSize && j < iEndPoint && ((EcgsLeadData)this.msAnaDataDifference.get(j)).getvalueByLeadname(j) > iThresholdQRSValue; ++j) {
                            if (this.mbMonoPhasicLeads) {
                                iDifferenceValue = ((EcgsLeadData)this.msAnaDataDifference.get(j)).getvalueByLeadname(j);
                            } else {
                                iDifferenceValue = ((Double)this.msAbsoluteAnaDataDifference.get(j)).intValue();
                            }

                            if (iMaximumValue < iDifferenceValue) {
                                iMaximumValue = iDifferenceValue;
                                iMaximumValueAt = j;
                            }
                        }
                    } else {
                        for(j = i + 1; j < iHistoryDataSize && j < iEndPoint && ((EcgsLeadData)this.msAnaDataDifference.get(j)).getvalueByLeadname(j) < -1 * iThresholdQRSValue; ++j) {
                            if (this.mbMonoPhasicLeads) {
                                iDifferenceValue = ((EcgsLeadData)this.msAnaDataDifference.get(j)).getvalueByLeadname(j);
                            } else {
                                iDifferenceValue = ((Double)this.msAbsoluteAnaDataDifference.get(j)).intValue();
                            }

                            if (iMaximumValue < iDifferenceValue) {
                                iMaximumValue = iDifferenceValue;
                                iMaximumValueAt = j;
                            }
                        }
                    }

                    if (giLog) {
                        System.out.println("\nNew Maximum value='" + iMaximumValue + "'\tMaximum Value At='" + iMaximumValueAt + "'\n");
                    }

                    int iJpointAt = -1;
                    int iQpointAt = -1;
                    iEndPoint = iMaximumValueAt - 40;
                    if (iEndPoint < 8) {
                        iEndPoint = 8;
                    }

                    int k;
                    for(j = iMaximumValueAt; j > iEndPoint && iQpointAt < 0; --j) {
                        for(k = 0; k < 8 && Math.abs(((EcgsLeadData)this.msAnaDataDifference.get(j - k)).getL1()) < minflatv; ++k) {
                        }

                        if (k == 8) {
                            iQpointAt = j;
                        }
                    }

                    if (giLog) {
                        System.out.println("\nGot the Q point At='" + iQpointAt + "'\n");
                    }

                    if (iQpointAt >= 0) {
                        iJpointAt = -1;
                        iEndPoint = iMaximumValueAt + 40;
                        if (iEndPoint > iHistoryDataSize - 8) {
                            iEndPoint = iHistoryDataSize - 8;
                        }

                        for(j = iMaximumValueAt; j < iEndPoint && iJpointAt < 0; ++j) {
                            for(k = 0; k < 8 && Math.abs(((EcgsLeadData)this.msAnaDataDifference.get(j + k)).getL1()) < minflatv; ++k) {
                            }

                            if (k == 8) {
                                iJpointAt = j;
                            }
                        }

                        if (giLog) {
                            System.out.println("\nGot the J point At='" + iJpointAt + "'\n");
                        }
                    }

                    if (iQpointAt >= 0 && iJpointAt >= 0 && iJpointAt - iQpointAt > 6) {
                        this.msAnaPoints.set(iMaximumValueAt, 2.0);
                        if (iJpointAt - iQpointAt < 29) {
                            iAverageQpointAt += iMaximumValueAt - iQpointAt;
                            iAverageJpointAt += iJpointAt - iMaximumValueAt;
                            ++iCount;
                            this.msAnaRhythmCheck.set(i, 1.0);
                        } else if (iJpointAt - iQpointAt < 40) {
                            this.msAnaRhythmCheck.set(i, 2.0);
                            ++iPVC_Count;
                        } else {
                            this.msAnaRhythmCheck.set(i, 1.0);
                        }

                        if (iPrevious_Q_Point > 0) {
                            if (giLog) {
                                System.out.println("\nFirst iCurrent_Q_Point ='" + iQpointAt + "'\tiPrevious_Q_Point='" + iPrevious_Q_Point + "'\tdifference='" + (iQpointAt - iPrevious_Q_Point) + "'\n");
                            }

                            if (iQpointAt - iPrevious_Q_Point < 360 && iQpointAt - iPrevious_Q_Point > 56) {
                                iRR_Interval_Summation += iQpointAt - iPrevious_Q_Point;
                                ++iTotal_RR_Intervals;
                                if (giLog) {
                                    System.out.println("\nsecond iCurrent_Q_Point ='" + iQpointAt + "'\tiPrevious_Q_Point='" + iPrevious_Q_Point + "'\tdifference='" + (iQpointAt - iPrevious_Q_Point) + "'\tiRR_Interval_Summation='" + iRR_Interval_Summation + "'\tiTotal_RR_Intervals='" + iTotal_RR_Intervals + "'\n");
                                }
                            }

                            iPrevious_Q_Point = iQpointAt;
                        } else {
                            iPrevious_Q_Point = iQpointAt;
                        }

                        i = iJpointAt + 20;
                        if (giLog) {
                            System.out.println("\n\n New value of i ='" + i + "'\tiJpointAt = '" + iJpointAt + "'\n\n");
                        }
                    }
                }
            }
        } else {
            this.msHeartRate = this.msTotalPVC = 0.0F;
            this.msRRInterval = 0.0F;
        }

        if (giLog) {
            System.out.println("\n\nNow calculating msTotalQRSComplex\n\n");
        }

        if (iCount > 0) {
            iAverageQpointAt = iAverageQpointAt / iCount + 1 + 3;
            iAverageJpointAt = iAverageJpointAt / iCount + 1 + 3;
            this.msQRSWidth = (float)(iAverageQpointAt + iAverageJpointAt);
            this.msStartOfQRSComplex = (float)iAverageQpointAt;
            int val = 56;

            for(i = 0; i < 50; ++i) {
                iQRS_Points.add(0.0F);
            }

            if (giLog) {
                System.out.println("\n\nOriginal Peak points\n\n");
                giLog = false;

                for(i = 0; i < iHistoryDataSize; ++i) {
                    this.msAnaPoints.get(i);
                }
            }

            for(i = 0; i < iHistoryDataSize; ++i) {
                if ((Double)this.msAnaPoints.get(i) == 2.0) {
                    iQRS_Points.set(iTotal_QRS_Complexes, (float)i);
                    ++iTotal_QRS_Complexes;
                }
            }

            if (giLog) {
                System.out.println("\nFinal iTotal_QRS_Complexes ='" + iTotal_QRS_Complexes + "'\n");
            }

            iTotal_QRS_Complexes = 0;

            for(i = 0; i < iHistoryDataSize; ++i) {
                if ((Double)this.msAnaPoints.get(i) == 2.0) {
                    if (iTotal_QRS_Complexes != 0) {
                        if ((Float)iQRS_Points.get(iTotal_QRS_Complexes) - (Float)iQRS_Points.get(iTotal_QRS_Complexes - 1) > (float)val) {
                            if (i - iAverageQpointAt >= 0 && i + iAverageJpointAt < iHistoryDataSize && msTotalQRSComplex < 50) {
                                this.msAnaPoints.set(i - iAverageQpointAt, 1.0);
                                this.msAnaPoints.set(i + iAverageJpointAt, 3.0);
                                this.msQPoint.set(msTotalQRSComplex, (double)(i - iAverageQpointAt));
                                if (giLog) {
                                    System.out.println("\n(1) iQRS_Points['" + iTotal_QRS_Complexes + "'] = '" + iQRS_Points.get(iTotal_QRS_Complexes) + "'\tiQRS_Points['" + (iTotal_QRS_Complexes - 1) + "'] = '" + iQRS_Points.get(iTotal_QRS_Complexes - 1) + "'\tand their difference='" + ((Float)iQRS_Points.get(iTotal_QRS_Complexes) - (Float)iQRS_Points.get(iTotal_QRS_Complexes - 1)) + "'\n");
                                }

                                if (giLog) {
                                    System.out.println("\nFirst (i-iAverageQpointAt) = '" + (i - iAverageQpointAt) + "," + (i + iAverageJpointAt) + "'\t(i+iAverageJpointAt) = %d\n");
                                }

                                ++msTotalQRSComplex;
                                if (giLog) {
                                    System.out.println("\nFirst msTotalQRSComplex = '" + msTotalQRSComplex + "'\n");
                                }
                            } else {
                                if (giLog) {
                                    System.out.println("\nsecond (i-iAverageQpointAt) = '" + (i - iAverageQpointAt) + "'\t(i+iAverageJpointAt) = '" + (i + iAverageJpointAt) + "'\n");
                                }

                                this.msAnaPoints.set(i, 0.0);
                            }
                        } else {
                            this.msAnaPoints.set(i, 0.0);
                        }
                    } else if (i - iAverageQpointAt >= 0 && i + iAverageJpointAt < iHistoryDataSize && msTotalQRSComplex < 50) {
                        this.msAnaPoints.set(i - iAverageQpointAt, 1.0);
                        this.msAnaPoints.set(i + iAverageJpointAt, 3.0);
                        this.msQPoint.set(msTotalQRSComplex, (double)(i - iAverageQpointAt));
                        ++msTotalQRSComplex;
                        if (giLog) {
                            System.out.println("\nSecond msTotalQRSComplex = '" + msTotalQRSComplex + "'\n");
                        }
                    } else {
                        this.msAnaPoints.set(i, 0.0);
                    }

                    ++iTotal_QRS_Complexes;
                }
            }
        }

        if (iTotal_RR_Intervals >= 1) {
            this.msRRInterval = (float)(iRR_Interval_Summation / iTotal_RR_Intervals);
            if (this.msRRInterval < 360.0F) {
                this.msHeartRate = 14400.0F / this.msRRInterval;
                this.msTotalPVC = (float)(iPVC_Count * 6);
                if (giLog) {
                    System.out.println("\n\nmsRRInterval = '" + this.msRRInterval + "'\tiRR_Interval_Summation = '" + iRR_Interval_Summation + "'\tiTotal_RR_Intervals = '" + iTotal_RR_Intervals + "'\tmsTotalQRSComplex = '" + msTotalQRSComplex + "'\n\n");
                }
            } else {
                this.msHeartRate = this.msTotalPVC = 0.0F;
                this.msRRInterval = 0.0F;
            }
        } else {
            this.msHeartRate = this.msTotalPVC = 0.0F;
            this.msRRInterval = 0.0F;
        }

        if (giLog) {
            System.out.println("\nmsAnaPoints are as follows\n");

            for(i = 0; i < iHistoryDataSize; ++i) {
                if ((Double)this.msAnaPoints.get(i) == 1.0) {
                    System.out.println("Q point at '" + i + "'\n\n");
                }

                if ((Double)this.msAnaPoints.get(i) == 2.0) {
                    System.out.println("Maximum point at '" + i + "'\n\n");
                }

                if ((Double)this.msAnaPoints.get(i) == 3.0) {
                    System.out.println("J point at '" + i + "'\n\n");
                }
            }

            for(i = 0; i < iHistoryDataSize; ++i) {
                if ((Double)this.msAnaPoints.get(i) == 2.0) {
                    System.out.println("'" + (Double)this.msAnaPoints.get(i) * 20.0 + "'\n");
                } else {
                    System.out.println("'" + (Double)this.msAnaPoints.get(i) * 10.0 + "'\n");
                }
            }
        }

        System.out.println("msHeartRate= " + this.msHeartRate + " iTotal_QRS_Complexes = " + iTotal_QRS_Complexes + " msTotalPVC= " + this.msTotalPVC + " iTotal_RR_Intervals= " + iTotal_RR_Intervals + " msRRIntervalmsRRInterval= " + this.msRRInterval);
    }

    public void findMedianData(int iLeadName, EcgsLeadData[] msAnalysisArray, int iLeadNamei) {
        this.giLog = false;
//        int iEndPoint = false;
//        int iMedDataDifference = false;
//        int iPositivePeakPoint = false;
//        int iNegativePeakPoint = false;
//        int iPositiveMinimum = false;
//        int iPositiveMaximum = false;
//        int iNegativeMinimum = false;
//        int iNegativeMaximum = false;
//        int i = false;
//        int j = false;
//        int iIndex = false;
//        int iQrsCount = false;
//        int iCenterPoint = false;
//        int iOffSet = false;
//        int lPositive = false;
//        int lNegative = false;
        float lSTvalue = 0.0F;
        float dGrad = 0.0F;
        float dDiff = 0.0F;
        float iMedianWidth = 0.0F;
      //  int iPosition = false;
        ArrayList<Float> iMedianData = new ArrayList();
       // int sMedianFault = false;
       // int sPostJpoint = false;
        int iHistoryDataSize = msAnalysisArray.length;
        if (this.giLog) {
            System.out.println("In FindMedianData for lead " + iLeadName);
        }

        iMedianData.add(0.0F);

        int i;
        for(i = 0; i < 360; ++i) {
            ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).addMedianPoints(0.0F);
            iMedianData.add(0.0F);
        }

        int lNegative = 0;
        int lPositive = 0;

        int iMedDataDifference;
        int iPositivePeakPoint;
        int iNegativePeakPoint;
        int j;
        for(i = 0; i < msTotalQRSComplex; ++i) {
            iNegativePeakPoint = 0;
            iPositivePeakPoint = 0;
            j = (int)((Double)this.msQPoint.get(i) + 1.0);

            for(int iEndPoint = (int)((Double)this.msQPoint.get(i) + (double)this.msQRSWidth); j <= iEndPoint; ++j) {
                iMedDataDifference = msAnalysisArray[j].getvalueByLeadname(iLeadName) - msAnalysisArray[((Double)this.msQPoint.get(i)).intValue()].getvalueByLeadname(iLeadName);
                if (iMedDataDifference > 0) {
                    if (iMedDataDifference > iPositivePeakPoint) {
                        iPositivePeakPoint = iMedDataDifference;
                    }
                } else if (iMedDataDifference < 0 && iMedDataDifference < iNegativePeakPoint) {
                    iNegativePeakPoint = iMedDataDifference;
                }
            }

            this.msPosPoint.set(i, (double)iPositivePeakPoint);
            this.msNegPoint.set(i, (double)iNegativePeakPoint);
            lPositive += iPositivePeakPoint;
            lNegative += iNegativePeakPoint;
        }

        if (msTotalQRSComplex == 0) {
            lPositive = lPositive;
            lNegative = lNegative;
        } else {
            lPositive /= msTotalQRSComplex;
            lNegative /= msTotalQRSComplex;
        }

        iMedDataDifference = lPositive * 2 / 10;
        if (iMedDataDifference < 82) {
            iMedDataDifference = 82;
        }

        int var10000 = lPositive - iMedDataDifference;
        var10000 = lPositive + iMedDataDifference;
        iMedDataDifference = lNegative * 2 / 10;
        if (iMedDataDifference > -82) {
            iMedDataDifference = -82;
        }

        var10000 = lNegative + iMedDataDifference;
        var10000 = lNegative - iMedDataDifference;
        iMedianWidth = 112.0F > this.msRRInterval ? 112.0F : this.msRRInterval;

        for(i = 0; i < msTotalQRSComplex; ++i) {
            if ((Double)this.msQPoint.get(i) - 32.0 >= 0.0 && (Double)this.msQPoint.get(i) - 32.0 + (double)iMedianWidth < (double)iHistoryDataSize) {
                this.msQrsCheck.set(i, true);
            } else {
                this.msQrsCheck.set(i, false);
            }
        }

        for(i = 0; i < 360; ++i) {
            this.mlMedDataSummation.set(i, 0.0);
        }

        int iQrsCount = 0;
        if (this.giLog) {
            System.out.println("\n\nmsTotalQRSComplex='" + msTotalQRSComplex + "'\tIn actual analysis\n\n");
        }

        for(i = 0; i < msTotalQRSComplex; ++i) {
            if ((Boolean)this.msQrsCheck.get(i)) {
                int iIndex = (int)((Double)this.msQPoint.get(i) - 32.0);
                iMedDataDifference = msAnalysisArray[(int)((Double)this.msQPoint.get(i) + 0.0)].getvalueByLeadname(iLeadName);

                for(j = 0; (float)j < iMedianWidth; ++j) {
                    iIndex = iIndex;
                    this.mlMedDataSummation.set(j, (Double)this.mlMedDataSummation.get(j) + (double)(msAnalysisArray[iIndex].getvalueByLeadname(iLeadName) + iMedDataDifference));
                    if (iLeadNamei == 7 && this.giLog) {
                        System.out.println("Lead7'" + this.mlMedDataSummation.get(j) + "'\n");
                        System.out.println("Lead7'" + msAnalysisArray[iIndex].getvalueByLeadname(iLeadName));
                    }

                    ++iIndex;
                }

                if (this.giLog) {
                    System.out.println("\nData end\n");
                }

                ++iQrsCount;
            }
        }

        float iDisplayOffset;
        if (iQrsCount > 0) {
            for(i = 0; (float)i < iMedianWidth; ++i) {
                iMedianData.set(i, (float)((Double)this.mlMedDataSummation.get(i) / (double)iQrsCount));
            }

            iDisplayOffset = (Float)iMedianData.get(32);
            if (Math.round(this.msRRInterval) != 0) {
                dGrad = (Float)iMedianData.get(Math.round(this.msRRInterval) - 1) - (Float)iMedianData.get(0) / this.msRRInterval;
            } else {
                dGrad = (Float)iMedianData.get(Math.round(this.msRRInterval)) - (Float)iMedianData.get(0) / this.msRRInterval;
            }

            iMedianData.set(0, (Float)iMedianData.get(0) - iDisplayOffset);

            for(i = 1; (float)i < iMedianWidth; ++i) {
                iMedianData.set(i, (Float)iMedianData.get(i) - dGrad * (float)i);
                iMedianData.set(i, (Float)iMedianData.get(i) - iDisplayOffset);
            }

            for(i = Math.round(iMedianWidth); i < 360; ++i) {
                iMedianData.set(i, (Float)iMedianData.get(Math.round(iMedianWidth) - 1));
            }

            iPositivePeakPoint = iNegativePeakPoint = Math.round((Float)iMedianData.get(0));

            for(i = 1; (float)i < iMedianWidth; ++i) {
                if (iPositivePeakPoint < ((Float)iMedianData.get(i)).intValue()) {
                    iPositivePeakPoint = Math.round((Float)iMedianData.get(i));
                }

                if (iNegativePeakPoint > ((Float)iMedianData.get(i)).intValue()) {
                    iNegativePeakPoint = Math.round((Float)iMedianData.get(i));
                }
            }

            int sPostJpoint = this.moAnaSetup.getMsPostJpoint();
            int iPosition = 32;
            ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).SetMedianPoints(iPosition, 1.0F);
            iPosition = Math.round(32.0F + this.msStartOfQRSComplex);
            ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).SetMedianPoints(iPosition, 2.0F);
            iPosition = Math.round(32.0F + this.msQRSWidth);
            ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).SetMedianPoints(iPosition, 3.0F);
            if (this.giLog) {
                System.out.println("POINT_J set at '" + iPosition + "'\n");
            }

            iMedDataDifference = (sPostJpoint + 1) * 10 * 240 / 1000;
            iPosition = Math.round(32.0F + this.msQRSWidth + (float)iMedDataDifference);
            ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).SetMedianPoints(iPosition, 4.0F);
            this.msAnaPoints.set(iPosition, 4.0);
            lSTvalue = (Float)iMedianData.get(Math.round(32.0F + this.msQRSWidth + (float)iMedDataDifference)) - (Float)iMedianData.get(32);
            ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).setMsStAmplitude(lSTvalue * 500.0F / 4096.0F);
            if (sPostJpoint > 3) {
                int iCenterPoint = Math.round(32.0F + this.msQRSWidth + (float)(iMedDataDifference / 2));
                int iOffSet = 5;
                lSTvalue = (Float)iMedianData.get(iCenterPoint + iOffSet) - (Float)iMedianData.get(iCenterPoint - iOffSet);
                lSTvalue = lSTvalue * 1000.0F / 40.0F;
                ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).setMsStSlope(lSTvalue * 50.0F / 4096.0F);
            } else {
                lSTvalue = (Float)iMedianData.get(Math.round(32.0F + this.msQRSWidth + (float)iMedDataDifference)) - (Float)iMedianData.get(Math.round(32.0F + this.msQRSWidth));
                lSTvalue = (float)((int)(lSTvalue * 1000.0F / (float)((long)((sPostJpoint + 1) * 10))));
                ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).setMsStSlope(lSTvalue * 50.0F / 4096.0F);
            }

            ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).setMbOk(true);
            ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).setMsFault(0.0F);
            ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).setMsWidth(iMedianWidth);
            ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).setMsMiddlePoint((float)((iPositivePeakPoint + iNegativePeakPoint) / 2));
            ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).setMsRRInterval(this.msRRInterval);
            ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).SetMedianData(iMedianData);
        } else {
            int sMedianFault;
            if ((sMedianFault = Math.round(((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).getMsFault())) < 3) {
                iDisplayOffset = (Float)iMedianData.get(32);
                if (Math.round(this.msRRInterval) != 0) {
                    dGrad = ((Float)iMedianData.get(Math.round(this.msRRInterval) - 1) - (Float)iMedianData.get(0)) / this.msRRInterval;
                } else {
                    dGrad = ((Float)iMedianData.get(Math.round(this.msRRInterval)) - (Float)iMedianData.get(0)) / this.msRRInterval;
                }

                iMedianData.set(0, (Float)iMedianData.get(0) - iDisplayOffset);
                i = 1;

                for(dDiff = dGrad; (float)i < iMedianWidth; dDiff += dGrad) {
                    iMedianData.set(i, (Float)iMedianData.get(i) - dDiff);
                    iMedianData.set(i, (Float)iMedianData.get(i) - iDisplayOffset);
                    ++i;
                }

                for(i = Math.round(iMedianWidth); i < 360; ++i) {
                    iMedianData.set(i, (Float)iMedianData.get((int)iMedianWidth - 1));
                }

                iPositivePeakPoint = iNegativePeakPoint = Math.round((Float)iMedianData.get(0));

                for(i = 1; (float)i < iMedianWidth; ++i) {
                    if ((float)iPositivePeakPoint < (Float)iMedianData.get(i)) {
                        iPositivePeakPoint = Math.round((Float)iMedianData.get(i));
                    }

                    if ((float)iNegativePeakPoint > (Float)iMedianData.get(i)) {
                        iNegativePeakPoint = Math.round((Float)iMedianData.get(i));
                    }
                }

                ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).setMbOk(true);
                ++sMedianFault;
                ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).setMsWidth(iMedianWidth);
                ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).setMsRRInterval(this.msRRInterval);
            } else {
                ((MedianDataDetails)this.moMedDataDetails.get(iLeadNamei)).setMbOk(false);
            }
        }

    }

    public void dynamicMedianSelection() {
        this.giLog = false;
        ArrayList<Float> iStAmplitude = new ArrayList();
        ArrayList<Boolean> bDynamicOk = new ArrayList();

        int i;
        for(i = 0; i < 12; ++i) {
            bDynamicOk.add(((MedianDataDetails)this.moMedDataDetails.get(i)).isMbOk());
            if (this.giLog) {
                System.out.println("moMedDataDetails[i].GetMedDataCheck();" + ((MedianDataDetails)this.moMedDataDetails.get(i)).isMbOk());
            }

            iStAmplitude.add(((MedianDataDetails)this.moMedDataDetails.get(i)).getMsStAmplitude());
            if (i == 3) {
                iStAmplitude.set(i, (Float)iStAmplitude.get(i) * -1.0F);
            } else {
                iStAmplitude.set(i, (Float)iStAmplitude.get(i));
                if (this.giLog) {
                    System.out.println("iStAmplitude[i]" + iStAmplitude.get(i));
                }
            }
        }

        for(i = 0; i < 12 && !(Boolean)bDynamicOk.get(i); ++i) {
            if (i < 12) {
                for(int iDynamicLead = i++; i < 12; ++i) {
                    if ((Boolean)bDynamicOk.get(i) && (Float)iStAmplitude.get(i) < (Float)iStAmplitude.get(iDynamicLead)) {
                        iDynamicLead = i;
                        if (this.giLog) {
                            System.out.println("iDynamicLead" + iDynamicLead);
                        }
                    }
                }
            }
        }

    }

    public InterpretationResult DetailedAnalysis(EcgsLeadData[] msAnalysisArray) {
        this.giLog = false;
        int iYY = 0;

        int siPostJpoint = this.moAnaSetup.getMsPostJpoint();
        Interpretation1 obj = new Interpretation1();
        obj.InitializeAnalysis(msHeartRate);
        if (this.giLog) {
            System.out.println("siPostJpoint" + siPostJpoint);
        }

        obj.FillInputData(msAnalysisArray, this.msAnaPoints, (float)siPostJpoint, (float)iYY);
        return obj.analyse(this.opAxis);
    }
}
