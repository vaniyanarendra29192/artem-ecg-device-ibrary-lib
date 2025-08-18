package com.artem.artemecgdevice.helper.interpretation;


import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.DecimalFormat;
import java.util.ArrayList;


public class Interpretation1 {
    File file1;
    FileWriter fw1;
    BufferedWriter bw1;
    PrintWriter out1;
    double intercommonhret;
    float pd;
    float pr;
    float qt;
    float qrs;
    float rr;
    Double qtc;
    int ptq;
    int ptj;
    int ptst;
    int pttend;
    int pdcnt;
    int prcnt;
    int hrat;
    int hratcnt;
    int rrcnt;
    int qrscnt;
    int qtcnt;
    int qtccnt;
    ArrayList<Integer> tf1 = new ArrayList();
    ArrayList<Integer> tv1 = new ArrayList();
    ArrayList<Integer> tv2 = new ArrayList();
    ArrayList<Float> poGlobIntervals = new ArrayList();
    ArrayList<Integer> poGlobDurations = new ArrayList();
    ArrayList<Tana> tanaDetails = new ArrayList();
    Uanar uanaObject;
    Trace[] traceDetails;
    ArrayList<Trace> traceList = new ArrayList();
    ArrayList<Integer> pts = new ArrayList();
    DecimalFormat decim = new DecimalFormat("0.00");
    boolean giLog = false;
    ArrayList<Float> Res = new ArrayList();

    public Interpretation1() {
    }

    public void InitializeAnalysis(double commonhret) {
        this.file1 = new File("FileName" + "_MS.txt");
        intercommonhret = commonhret;
        IOException e;
        if (!this.file1.exists()) {
            try {
                this.file1.delete();
                this.file1.createNewFile();
            } catch (IOException var8) {
                e = var8;
                e.printStackTrace();
            }
        }

        try {
            this.fw1 = new FileWriter(this.file1.getAbsoluteFile(), false);
            this.bw1 = new BufferedWriter(this.fw1);
            this.out1 = new PrintWriter(this.bw1);
        } catch (IOException var7) {
            e = var7;
            e.printStackTrace();
        }


        for (int i = 0; i < 12; ++i) {
            Tana tanaObject = new Tana(new ArrayList(), false, false, false, 0, 0, 0.0, 0.0, 0.0, 0.0, -1, -1, -1.0, 0.0, 0.0, 0.0F, 0.0F, 0.0F, 0.0F, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
            Trace traceObject = new Trace("", 0, 0, 0, 0, new ArrayList(), 0, 0, 0);

            for (int j = 0; j < 2400; ++j) {
                tanaObject.getPts().add(-1);
            }

            this.tanaDetails.add(tanaObject);
            this.traceList.add(traceObject);
        }

        this.uanaObject = new Uanar(0.0F, 0, 0, 0, 0.0F, 0.0F, 0.0, 0.0, 0.0F, 0.0F, 0, 0.0F, 0.0F, 0.0F, new ArrayList());
        this.pd = this.pr = this.qt = this.rr = this.qrs = 0.0F;
        this.qtc = 0.0;
        this.pdcnt = this.prcnt = 0;
        this.hrat = this.hratcnt = this.rrcnt = this.qrscnt = this.qtcnt = this.qtccnt = 0;
    }

    public void SendClassPointers(float poInterval, Integer poDuration, int iLeadIndex) {
        this.poGlobIntervals.add(iLeadIndex, poInterval);
        this.poGlobDurations.add(iLeadIndex, poDuration);
    }

    public void FillInputData(EcgsLeadData[] siRawData, ArrayList<Double> siAnalysisPoints, float siPostJpoint, float iAge) {
        this.giLog = false;

        for (int i = 0; i < 12; ++i) {
            for (int j = 0; j < 2400; ++j) {
                ((Trace) this.traceList.get(i)).getArr().add(siRawData[j].getvalueByLeadname(i + 1));
                if ((Double) siAnalysisPoints.get(j) == 1.0) {
                    ((Tana) this.tanaDetails.get(i)).getPts().set(j, 1);
                    if (this.giLog) {
                        System.out.println("QON tana[" + i + "].pts[" + j + "] = " + ((Tana) this.tanaDetails.get(i)).getPts().get(j));
                    }
                } else if ((Double) siAnalysisPoints.get(j) == 3.0) {
                    ((Tana) this.tanaDetails.get(i)).getPts().set(j, 7);
                    if (this.giLog) {
                        System.out.println("J   tana[" + i + "].pts[" + j + "] = " + ((Tana) this.tanaDetails.get(i)).getPts().get(j));
                    }

                    float iIndex = (float) j + (siPostJpoint + 1.0F) * 10.0F * 240.0F / 1000.0F;
                    if (iIndex < 2400.0F) {
                        ((Tana) this.tanaDetails.get(i)).getPts().set((int) iIndex, 8);
                        if (this.giLog) {
                            System.out.println("ST tana[" + i + "].pts[" + iIndex + "] = " + ((Tana) this.tanaDetails.get(i)).getPts().get((int) iIndex));
                        }
                    }
                }
            }
        }

        this.uanaObject.setAge(iAge);
    }

    public InterpretationResult analyse(Axis poAxis) {
        this.giLog = false;

        for (int i = 0; i < 12; ++i) {
            this.anaP(i);
            this.anaT(i);
            this.anaparam(i);
            this.upuana(i);
        }

        if (this.giLog) {
            System.out.println("analyse 0,0,0,0,0");
        }

        this.anaaxis(poAxis);
        // this.out1.println(Math.round(((Tana)this.tanaDetails.get(1)).getHrat()) + "\n" + Double.parseDouble(this.decim.format((double)((Tana)this.tanaDetails.get(1)).getPr())) + "\n" + Double.parseDouble(this.decim.format((double)((Tana)this.tanaDetails.get(1)).getSt())) + "\n" + Double.parseDouble(this.decim.format(((Tana)this.tanaDetails.get(1)).getRr())) + "\n" + Double.parseDouble(this.decim.format(((Tana)this.tanaDetails.get(1)).getQt())) + "\n" + Double.parseDouble(this.decim.format(((Tana)this.tanaDetails.get(1)).getQtc())) + "\n" + Double.parseDouble(this.decim.format(((Tana)this.tanaDetails.get(1)).getQrs())) + "\n" + Double.parseDouble(this.decim.format(this.uanaObject.getPaxis())) + "\n" + 0 + "\n" + Double.parseDouble(this.decim.format(this.uanaObject.getTaxis())));
        // this.out1.close();
//        String strHr = String.valueOf(intercommonhret).split("\\.")[0];
//        if (strHr.equals("0")) {
//            strHr = String.valueOf(tanaDetails.get(1).getHrat()).split("\\.")[0];
//        }

        return new InterpretationResult(tanaDetails.get(1).getHrat(), Double.valueOf(Double.parseDouble(decim.format(uanaObject.getPr()))).toString(), Double.valueOf(Double.parseDouble(decim.format(tanaDetails.get(1).getSt()))).toString(), Double.valueOf(Double.parseDouble(decim.format(tanaDetails.get(1).getRr()))).toString(), Double.valueOf(Double.parseDouble(decim.format(uanaObject.getQt()))).toString(), Double.valueOf(Double.parseDouble(decim.format(uanaObject.getQtc()))).toString(), Double.valueOf(Double.parseDouble(decim.format(tanaDetails.get(1).getQrs()))).toString(), Double.valueOf(Double.parseDouble(decim.format(uanaObject.getPaxis()))).toString(), Double.valueOf(Double.parseDouble(decim.format(uanaObject.getQaxis()))).toString(), Double.valueOf(Double.parseDouble(decim.format(uanaObject.getTaxis()))).toString());


    }

    public void anaP(int lead) {

        boolean done = false;
        this.giLog = false;
        if (this.giLog) {
            System.out.println("\n IN anaP Function ");
        }

        int i;
        for (i = 0; i < 2400; ++i) {
            this.tv1.add(0);
        }

        for (i = 8; i < 2400; ++i) {
            this.tv1.set(i, (Integer) ((Trace) this.traceList.get(lead)).getArr().get(i) - (Integer) ((Trace) this.traceList.get(lead)).getArr().get(i - 8));
        }

        int prevq = -1;

        for (i = 0; i < 2400; ++i) {
            if ((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(i) == 1 && prevq >= 0) {
                int jmin = prevq + 84;
                done = false;

                for (int j = i; !done && j > jmin; --j) {
                    if ((Integer) this.tv1.get(j) > 20 && (Integer) this.tv1.get(j - 1) > 20) {
                        done = this.isP(lead, j, jmin, true);
                        if (this.giLog) {
                            System.out.println("+ve slope lead=" + lead + ", j=" + j + ", jmin=" + jmin);
                        }
                    } else if ((Integer) this.tv1.get(j) < -20 && (Integer) this.tv1.get(j - 1) < -20) {
                        done = this.isP(lead, j, jmin, false);
                        if (this.giLog) {
                            System.out.println("-ve slope lead=" + lead + ", j=" + j + ", jmin=" + jmin);
                        }
                    }
                }
            }

            if ((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(i) == 1) {
                prevq = i;
            }
        }

    }

    public boolean isP(int lead, int j, int jmin, boolean posslop) {
        int k = 0;
        boolean done = false;
        int l;
        int stpt;
        int peakpt;
        int endpt;
        int side1;
        int side2;
        if (posslop) {
            done = false;

            for (k = j; !done && k >= jmin; --k) {
                if ((Integer) this.tv1.get(k) < -20 && (Integer) this.tv1.get(k - 1) < -20) {
                    done = true;
                }
            }

            if (!done) {
                return true;
            } else {
                ++k;

                for (; k >= jmin; --k) {
                    done = true;

                    for (l = 0; done && l < 8; ++l) {
                        if ((Integer) this.tv1.get(k - l) < -20) {
                            done = false;
                        }
                    }

                    if (done) {
                        endpt = j;

                        for (l = 1; l <= 8; ++l) {
                            if ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(endpt) <= (Integer) ((Trace) this.traceList.get(lead)).getArr().get(j - l)) {
                                endpt = j - l;
                            }
                        }

                        stpt = k;

                        for (l = 1; l <= 8; ++l) {
                            if ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(stpt) < (Integer) ((Trace) this.traceList.get(lead)).getArr().get(k - l)) {
                                stpt = k - l;
                            }
                        }

                        peakpt = stpt;

                        for (l = stpt + 1; l <= endpt; ++l) {
                            if ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(l) < (Integer) ((Trace) this.traceList.get(lead)).getArr().get(peakpt)) {
                                peakpt = l;
                            }
                        }

                        side1 = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(stpt) - (Integer) ((Trace) this.traceList.get(lead)).getArr().get(peakpt);
                        side2 = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(endpt) - (Integer) ((Trace) this.traceList.get(lead)).getArr().get(peakpt);
                        if (endpt - stpt > 14 && endpt - stpt < 40 && side1 > 40 && side2 > 40) {
                            ((Tana) this.tanaDetails.get(lead)).getPts().set(stpt, 9);
                            ((Tana) this.tanaDetails.get(lead)).getPts().set(peakpt, 10);
                            if ((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(endpt) != 1) {
                                ((Tana) this.tanaDetails.get(lead)).getPts().set(endpt, 11);
                            } else {
                                ((Tana) this.tanaDetails.get(lead)).getPts().set(endpt - 1, 11);
                            }

                            return true;
                        }
                    }
                }

                return true;
            }
        } else {
            if (this.giLog) {
                System.out.println("done=" + done + "  k=" + k + "  j=" + j + " jmin=" + jmin);
            }

            done = false;

            for (k = j; !done && k >= jmin; --k) {
                if ((Integer) this.tv1.get(k) > 20 && (Integer) this.tv1.get(k - 1) > 20) {
                    done = true;
                }
            }

            if (!done) {
                return false;
            } else {
                ++k;

                for (; k >= jmin; --k) {
                    done = true;

                    for (l = 0; done && l < 8; ++l) {
                        if ((Integer) this.tv1.get(k - l) > 20) {
                            done = false;
                        }
                    }

                    if (done) {
                        endpt = j;

                        for (l = 1; l <= 8; ++l) {
                            if ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(endpt) >= (Integer) ((Trace) this.traceList.get(lead)).getArr().get(j - l)) {
                                endpt = j - l;
                            }
                        }

                        stpt = k;

                        for (l = 1; l <= 8; ++l) {
                            if ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(stpt) > (Integer) ((Trace) this.traceList.get(lead)).getArr().get(k - l)) {
                                stpt = k - l;
                                if (this.giLog) {
                                    System.out.println("stpt=" + stpt + "  k=" + k + "  l=" + l);
                                }
                            }
                        }

                        peakpt = stpt;

                        for (l = stpt + 1; l <= endpt; ++l) {
                            if ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(l) > (Integer) ((Trace) this.traceList.get(lead)).getArr().get(peakpt)) {
                                peakpt = l;
                            }
                        }

                        side1 = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(peakpt) - (Integer) ((Trace) this.traceList.get(lead)).getArr().get(stpt);
                        side2 = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(peakpt) - (Integer) ((Trace) this.traceList.get(lead)).getArr().get(endpt);
                        if (endpt - stpt > 14 && endpt - stpt < 40 && side1 > 40 && side2 > 40) {
                            ((Tana) this.tanaDetails.get(lead)).getPts().set(stpt, 9);
                            ((Tana) this.tanaDetails.get(lead)).getPts().set(peakpt, 10);
                            if ((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(endpt) != 1) {
                                ((Tana) this.tanaDetails.get(lead)).getPts().set(endpt, 11);
                            } else {
                                ((Tana) this.tanaDetails.get(lead)).getPts().set(endpt - 1, 11);
                            }

                            return true;
                        }
                    }
                }

                return false;
            }
        }
    }

    public void anaT(int lead) {
        this.giLog = false;

        int i;
        for (i = 0; i < 2400; ++i) {
            this.tv1.set(i, 0);
        }

        for (i = 12; i < 2400; ++i) {
            this.tv1.set(i, (Integer) ((Trace) this.traceList.get(lead)).getArr().get(i) - (Integer) ((Trace) this.traceList.get(lead)).getArr().get(i - 12));
            if (this.giLog) {
                System.out.println("\n\nIn Ana_T tv1[" + this.tv1.get(i) + "]=" + i);
            }
        }

        for (i = 0; i < 2400; ++i) {
            if ((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(i) == 8) {
                this.isT(lead, i);
            }
        }

    }

    public boolean anaparam(int lead) {
        this.giLog = false;
        int[] qons = new int[3];
        float vall = 0.0F;
        float tval = 0.0F;
        float pval = 0.0F;
        float valst = 0.0F;
        this.ptq = this.ptj = this.ptst = -1;
        int lenp2 = -1;
        int lenp1 = -1;
        int qcnt = 0;

        int i;
        for (i = 0; qcnt < 3 && i < 2400; ++i) {
            if ((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(i) == 1) {
                qons[qcnt] = i;
                ++qcnt;
            }
        }

        if (qcnt < 2) {
            return false;
        } else {
            int val = (qons[qcnt - 1] - qons[0]) / (qcnt - 1);
            ((Tana) this.tanaDetails.get(lead)).setHrat(60000.0 / ((double) val * 8.25) * 2.0);
            if (((Tana) this.tanaDetails.get(lead)).getHrat() > 0.0) {
                ++this.hratcnt;
                if (this.giLog) {
                    System.out.println("hrat:-" + this.hrat);
                }

                this.hrat = (int) ((double) this.hrat + ((Tana) this.tanaDetails.get(lead)).getHrat());
            }

            ((Tana) this.tanaDetails.get(lead)).setRr((double) val * 1000.0 / 240.0);
            if (((Tana) this.tanaDetails.get(lead)).getRr() > 0.0) {
                ++this.rrcnt;
                this.rr = (float) ((double) this.rr + ((Tana) this.tanaDetails.get(lead)).getRr());
            }

            if (this.giLog) {
                System.out.println("\nlead='" + lead + "' qcnt='" + qcnt + "'");
            }

            this.ptq = qons[1];
            int jmax = qcnt > 2 ? qons[2] : 2400;

            int j;
            for (j = qons[1]; j < jmax; ++j) {
                if (((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(j)).equals(7)) {
                    ((Tana) this.tanaDetails.get(lead)).setQrs((double) (j - qons[1]) * 1000.0 / 240.0);
                    ++this.qrscnt;
                    this.qrs = (float) ((double) this.qrs + ((Tana) this.tanaDetails.get(lead)).getQrs());
                    this.ptj = j;
                    ((Tana) this.tanaDetails.get(lead)).setQrsok(true);
                }

                if (((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(j)).equals(8)) {
                    if (this.giLog) {
                        System.out.println("tan[" + lead + "].pts[" + j + "] == " + 8 + "=" + j);
                    }

                    this.ptst = j;
                }
            }

            int npeak;
            int ppeak = npeak = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(this.ptq);
            int ppeakat = this.ptq;

            for (j = this.ptq + 1; j < this.ptj; ++j) {
                if ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(j) > ppeak) {
                    ppeak = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(j);
                    ppeakat = j;
                }

                if ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(j) < npeak) {
                    npeak = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(j);
                }
            }

            if (ppeak > (Integer) ((Trace) this.traceList.get(lead)).getArr().get(this.ptq) && ppeak > (Integer) ((Trace) this.traceList.get(lead)).getArr().get(this.ptj)) {
                ((Tana) this.tanaDetails.get(lead)).setVat((double) (ppeakat - this.ptq) * 1000.0 / 240.0);
                if (this.giLog) {
                    System.out.println("Interpretation1 tana['" + lead + "'].vat= '" + ((Tana) this.tanaDetails.get(lead)).getVat() + "'\n");
                }

                ((Tana) this.tanaDetails.get(lead)).setRa((double) (ppeak - (Integer) ((Trace) this.traceList.get(lead)).getArr().get(this.ptq)) / 819.2);
                int qpeak = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(this.ptq);
                int qrcross = Math.round((float) this.ptq);

                for (j = this.ptq + 1; j <= ppeakat; ++j) {
                    if ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(j) < qpeak) {
                        qpeak = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(j);
                        if (this.giLog) {
                            System.out.println("qpeak=" + qpeak + " trace[" + lead + "].arr[" + j + "]=" + ((Trace) this.traceList.get(lead)).getArr().get(j));
                        }
                    }

                    if ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(j) < (Integer) ((Trace) this.traceList.get(lead)).getArr().get(this.ptq)) {
                        qrcross = j;
                    }
                }

                int speak = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(this.ptj);
                int rscross = this.ptj;

                for (j = this.ptj - 1; j >= ppeakat; --j) {
                    if ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(j) < speak) {
                        speak = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(j);
                    }

                    if ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(j) < (Integer) ((Trace) this.traceList.get(lead)).getArr().get(this.ptq)) {
                        rscross = j;
                    }
                }

                if (((Tana) this.tanaDetails.get(lead)).getQrsok()) {
                    ((Tana) this.tanaDetails.get(lead)).setQd((double) (qrcross - this.ptq) * 1000.0 / 240.0);
                    ((Tana) this.tanaDetails.get(lead)).setSd((double) (this.ptj - rscross) * 1000.0 / 240.0);
                    ((Tana) this.tanaDetails.get(lead)).setQa((double) (qpeak - (Integer) ((Trace) this.traceList.get(lead)).getArr().get(this.ptq)) / 819.2);
                    if (this.ptj > rscross) {
                        ((Tana) this.tanaDetails.get(lead)).setSa((double) (speak - (Integer) ((Trace) this.traceList.get(lead)).getArr().get(qons[1])) / 819.2);
                    } else {
                        ((Tana) this.tanaDetails.get(lead)).setSa(0.0);
                    }
                } else {
                    ((Tana) this.tanaDetails.get(lead)).setQd(0.0);
                    ((Tana) this.tanaDetails.get(lead)).setQa(0.0);
                    ((Tana) this.tanaDetails.get(lead)).setSd(0.0);
                }
            } else {
                ((Tana) this.tanaDetails.get(lead)).setQd(0.0);
                ((Tana) this.tanaDetails.get(lead)).setVat(0.0);
                if (this.ptj > 0) {
                    ((Tana) this.tanaDetails.get(lead)).setSd((double) (this.ptj - this.ptq) * 1000.0 / 240.0);
                    System.out.println("tanaDetails.get(lead).setQd::" + ((Tana) this.tanaDetails.get(lead)).getSd());
                } else {
                    ((Tana) this.tanaDetails.get(lead)).setSd(0.0);
                    System.out.println("tanaDetails.get(lead).setQd::" + ((Tana) this.tanaDetails.get(lead)).getSd());
                }

                ((Tana) this.tanaDetails.get(lead)).setQa(0.0);
                ((Tana) this.tanaDetails.get(lead)).setRa(0.0);
                ((Tana) this.tanaDetails.get(lead)).setSa((double) (npeak - (Integer) ((Trace) this.traceList.get(lead)).getArr().get(this.ptq)) / 819.2);
            }

            int pos3 = -1;
            int pos2 = -1;
            int pos1 = -1;

            for (i = qons[0] + 1; i < qons[1]; ++i) {
                if ((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(i) == 9) {
                    pos1 = i;
                }

                if ((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(i) == 10) {
                    pos2 = i;
                }

                if ((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(i) == 11) {
                    pos3 = i;
                }
            }

            if (pos1 >= 0) {
                ((Tana) this.tanaDetails.get(lead)).setPok(true);
                lenp1 = pos1;
                val = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(pos2) - (Integer) ((Trace) this.traceList.get(lead)).getArr().get(pos1);
                val += (Integer) ((Trace) this.traceList.get(lead)).getArr().get(pos2) - (Integer) ((Trace) this.traceList.get(lead)).getArr().get(pos3);
                pval = (float) ((double) val / 2.0 / 820.0);
                if (pval >= 0.0F) {
                    ((Tana) this.tanaDetails.get(lead)).setPapos((double) pval);
                    ((Tana) this.tanaDetails.get(lead)).setPtype(0);
                } else {
                    ((Tana) this.tanaDetails.get(lead)).setPaneg((double) pval);
                    ((Tana) this.tanaDetails.get(lead)).setPtype(1);
                }

                this.pd = (float) ((double) this.pd + (double) (pos3 - pos1) * 1000.0 / 240.0);
                ((Tana) this.tanaDetails.get(lead)).setPr((float) ((double) (i - pos1) * 1000.0 / 240.0));
                this.pr = (float) ((double) this.pr + (double) (i - pos1) * 1000.0 / 240.0);
                if (this.giLog) {
                    System.out.println("\n gaurav pd = " + this.pd + " pr = " + this.pr + " pos3 =" + pos3 + " pos1=" + pos1 + " i=" + i + " pdcnt=" + this.pdcnt + " prcnt=" + this.prcnt + "QRS:" + this.qrs);
                }

                ++this.pdcnt;
                ++this.prcnt;
            }

            jmax = qcnt > 2 ? qons[2] : 2400;
            pos2 = -1;
            pos1 = -1;

            for (j = qons[1]; j < jmax; ++j) {
                if ((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(j) == 8) {
                    pos1 = j;
                    if (this.giLog) {
                        System.out.println("\n pos1=" + pos1 + " j=" + j);
                    }
                }

                if ((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(j) == 12) {
                    pos2 = j;
                    if (this.giLog) {
                        System.out.println("\n pos2=" + pos2 + " j=" + j + " ");
                    }
                }
            }

            if (pos1 >= 0 && pos2 >= 0) {
                ((Tana) this.tanaDetails.get(lead)).setTok(true);
                lenp2 = pos2;
                int vmax;
                int vmin = vmax = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(pos1);

                for (j = pos1 + 1; j <= pos2; ++j) {
                    if ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(j) < vmin) {
                        vmin = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(j);
                        if (this.giLog) {
                            System.out.println("\n vmin='" + vmin + "' trace[" + lead + "].arr[" + j + "]= " + ((Trace) this.traceList.get(lead)).getArr().get(j));
                        }
                    }

                    if ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(j) > vmax) {
                        vmax = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(j);
                        if (this.giLog) {
                            System.out.println("\n vmax=" + vmax + " trace[" + lead + "].arr[" + j + "]=" + ((Trace) this.traceList.get(lead)).getArr().get(j) + " ");
                        }
                    }
                }

                tval = (float) ((double) (vmax - vmin) / 820.0);
                ((Tana) this.tanaDetails.get(lead)).setQt((double) (pos2 - qons[1]) * 1000.0 / 240.0);
                this.qt = (float) ((double) this.qt + ((Tana) this.tanaDetails.get(lead)).getQt());
                ++this.qtcnt;
                double dval1 = ((Tana) this.tanaDetails.get(lead)).getQt() / 1000.0;
                double dval2 = ((Tana) this.tanaDetails.get(lead)).getRr() / 1000.0;
                if (dval2 > 0.0) {
                    ((Tana) this.tanaDetails.get(lead)).setQtc(dval1 / Math.sqrt(dval2) * 1000.0);
                    this.qtc = this.qtc + ((Tana) this.tanaDetails.get(lead)).getQtc();
                    ++this.qtccnt;
                }

                val = (vmax - vmin) * 2 / 10;
                if (vmax - val > (Integer) ((Trace) this.traceList.get(lead)).getArr().get(pos1) && vmax - val > (Integer) ((Trace) this.traceList.get(lead)).getArr().get(pos2) && vmin + val < (Integer) ((Trace) this.traceList.get(lead)).getArr().get(pos1) && vmin + val < (Integer) ((Trace) this.traceList.get(lead)).getArr().get(pos2)) {
                    ((Tana) this.tanaDetails.get(lead)).setTtype(2);
                    if (vmax - val > vmin + val) {
                        ((Tana) this.tanaDetails.get(lead)).setTapos((double) tval);
                    } else {
                        ((Tana) this.tanaDetails.get(lead)).setTaneg((double) (-1.0F * tval));
                    }

                    if (this.giLog) {
                        System.out.println("\n tana[" + lead + "].tapos=" + ((Tana) this.tanaDetails.get(lead)).getTapos() + "  tana[ tapos ].taneg=" + ((Tana) this.tanaDetails.get(lead)).getTaneg());
                    }
                } else {
                    boolean done = false;

                    for (j = pos1 + 1; !done && j < pos2; ++j) {
                        int val1 = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(j - 1) - (Integer) ((Trace) this.traceList.get(lead)).getArr().get(j - 1 - 12);
                        int val2 = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(j) - (Integer) ((Trace) this.traceList.get(lead)).getArr().get(j - 12);
                        if (val1 > 25 && val2 > 25) {
                            done = true;
                            ((Tana) this.tanaDetails.get(lead)).setTtype(0);
                        } else if (val1 < -25 && val2 < -25) {
                            done = true;
                            ((Tana) this.tanaDetails.get(lead)).setTtype(1);
                        }
                    }
                }
            }

            if (((Tana) this.tanaDetails.get(lead)).getTtype() == 0) {
                ((Tana) this.tanaDetails.get(lead)).setTapos((double) tval);
            } else if (((Tana) this.tanaDetails.get(lead)).getTtype() == 1) {
                ((Tana) this.tanaDetails.get(lead)).setTaneg((double) (-1.0F * tval));
            }

            ((Tana) this.tanaDetails.get(lead)).setLen((qons[qcnt - 1] - qons[0]) / (qcnt - 1));
            if (lenp1 >= 0) {
                ((Tana) this.tanaDetails.get(lead)).setSpt(lenp1 - 15);
            } else {
                ((Tana) this.tanaDetails.get(lead)).setSpt(qons[1] - ((Tana) this.tanaDetails.get(lead)).getLen() * 3 / 10);
            }

            if (lenp2 >= 0 && lenp2 - ((Tana) this.tanaDetails.get(lead)).getSpt() + 10 > ((Tana) this.tanaDetails.get(lead)).getLen()) {
                ((Tana) this.tanaDetails.get(lead)).setLen(lenp2 - ((Tana) this.tanaDetails.get(lead)).getSpt() + 5);
            }

            if (((Tana) this.tanaDetails.get(lead)).getSpt() + ((Tana) this.tanaDetails.get(lead)).getLen() > 2400) {
                ((Tana) this.tanaDetails.get(lead)).setLen(2400 - ((Tana) this.tanaDetails.get(lead)).getSpt());
            }

            if (((Tana) this.tanaDetails.get(lead)).getQrsok()) {
                valst = (float) ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(this.ptst) - (Integer) ((Trace) this.traceList.get(lead)).getArr().get(this.ptq));
                ((Tana) this.tanaDetails.get(lead)).setSt(valst * 500.0F / 4096.0F / 10.0F);
                if (((Tana) this.tanaDetails.get(lead)).getSt() < -5.0F || ((Tana) this.tanaDetails.get(lead)).getSt() > 7.0F) {
                    ((Tana) this.tanaDetails.get(lead)).setSt(0.0F);
                }

                int center = this.ptj + 9;
                if (this.giLog) {
                    System.out.println("\ncenter=" + center + " ptj=" + this.ptj);
                }

                int off = 5;
                if (center + off < 2400 && center - off > 0) {
                    vall = (float) ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(center + off) - (Integer) ((Trace) this.traceList.get(lead)).getArr().get(center - off));
                    vall = vall * 1000.0F / 40.0F;
                    ((Tana) this.tanaDetails.get(lead)).setStslop(vall * 50.0F / 4096.0F / 10.0F);
                    if (this.giLog) {
                        System.out.println("\ntana[" + lead + "].sts =" + ((Tana) this.tanaDetails.get(lead)).getStslop() + " ");
                    }
                }
            }

            return true;
        }
    }

    public void isT(int lead, int i) {
        this.giLog = false;
        int jmin = i + 20;
        int jmax = i + 120;

        int k;
        for (k = i; k < 2388 && (Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(k) != 9 && (Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(k) != 1; ++k) {
        }

        if (jmax > k) {
            jmax = k;
        }

        int slope = 0;

        int j;
        for (j = jmin; j < jmax; ++j) {
            if (Math.abs((Integer) this.tv1.get(j)) > slope) {
                slope = Math.abs((Integer) this.tv1.get(j));
            }
        }

        slope /= 5;
        if (slope < 25) {
            slope = 25;
        }

        if (slope > 65) {
            slope = 65;
        }

        boolean done = false;

        for (j = jmin; !done && j < jmax; ++j) {
            boolean gotit = true;

            for (k = 0; gotit && k < 12; ++k) {
                if (Math.abs((Integer) this.tv1.get(j + k)) > slope) {
                    gotit = false;
                }
            }

            if (gotit) {
                done = true;
            }
        }

        if (done) {
            --j;
            int vmax;
            int vmin = vmax = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(i);

            for (k = i + 1; k <= j; ++k) {
                if ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(k) < vmin) {
                    vmin = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(k);
                }

                if ((Integer) ((Trace) this.traceList.get(lead)).getArr().get(k) > vmax) {
                    vmax = (Integer) ((Trace) this.traceList.get(lead)).getArr().get(k);
                }
            }

            if (j - i > 28 && j - i < 100 && vmax - vmin > 40) {
                ((Tana) this.tanaDetails.get(lead)).getPts().set(j, 12);
                this.pttend = j;
            }
        }

    }

    public void anaaxis(Axis poAxis) {
        this.giLog = false;
        double valIp = 0.0;
        double valaVFp = 0.0;
        double valIqrs = 0.0;
        double valaVFqrs = 0.0;
        double valIt = 0.0;
        double valaVFt = 0.0;
        float valIIqrs = 0.0F;
        float valIIt = 0.0F;
        ArrayList<CalculetedObject> aftercalculetedObject = new ArrayList();
        int leadI = 0;
        int leadaVF = 5;
        int iLeadII = 1;

        for (int p = 0; p < 12; ++p) {
            aftercalculetedObject.add(new CalculetedObject(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0));
        }

        double iValII = (((Tana) this.tanaDetails.get(iLeadII)).getPapos() + ((Tana) this.tanaDetails.get(iLeadII)).getPaneg()) * 1000.0;
        valaVFp = (((Tana) this.tanaDetails.get(leadaVF)).getPapos() + ((Tana) this.tanaDetails.get(leadaVF)).getPaneg()) * 1000.0;
        valIp = (((Tana) this.tanaDetails.get(leadI)).getPapos() + ((Tana) this.tanaDetails.get(leadI)).getPaneg()) * 1000.0;
        if (valaVFp == 0.0 && valIp == 0.0) {
            ((Tana) this.tanaDetails.get(0)).setPok(false);
            ((Tana) this.tanaDetails.get(5)).setPok(false);
        } else {
            ((Tana) this.tanaDetails.get(0)).setPok(true);
            ((Tana) this.tanaDetails.get(5)).setPok(true);
            if (valaVFp == 0.0 && valIp != 0.0) {
                if (valIp > iValII) {
                    valaVFp = 0.0;
                } else {
                    valaVFp = Math.sqrt(iValII * iValII - valIp * valIp);
                }
            }

            if (valIp == 0.0 && valaVFp != 0.0) {
                if (valaVFp > iValII) {
                    valIp = 0.0;
                } else {
                    valIp = Math.sqrt(iValII * iValII - valaVFp * valaVFp);
                }
            }
        }

        aftercalculetedObject.set(leadI, this.anaaxisval(leadI, valIqrs, valIt));
        aftercalculetedObject.set(leadaVF, this.anaaxisval(leadaVF, valaVFqrs, valaVFt));
        aftercalculetedObject.set(iLeadII, this.anaaxisval(iLeadII, (double) valIIqrs, (double) valIIt));
        if (valIt == 0.0 && valaVFt == 0.0) {
            ((Tana) this.tanaDetails.get(0)).setTok(false);
            ((Tana) this.tanaDetails.get(5)).setTok(false);
        } else {
            ((Tana) this.tanaDetails.get(0)).setTok(true);
            ((Tana) this.tanaDetails.get(5)).setTok(true);
            if (valaVFt == 0.0 && valIt != 0.0) {
                if (valIt > iValII) {
                    valaVFt = 0.0;
                } else {
                    valaVFt = Math.sqrt(iValII * iValII - valIt * valIt);
                }
            }

            if (valIt == 0.0 && valaVFt != 0.0) {
                if (valaVFp > iValII) {
                    valIp = 0.0;
                } else {
                    valIp = Math.sqrt(iValII * iValII - valaVFp * valaVFp);
                }
            }
        }

        this.uanaObject.setPaxis(this.anaaxiscal(valIp, valaVFp));
        this.uanaObject.setQaxis(this.anaaxiscal(((CalculetedObject) aftercalculetedObject.get(leadI)).getValqrs(), ((CalculetedObject) aftercalculetedObject.get(leadaVF)).getValqrs()));
        this.uanaObject.setTaxis(this.anaaxiscal(((CalculetedObject) aftercalculetedObject.get(leadI)).getValt(), ((CalculetedObject) aftercalculetedObject.get(leadaVF)).getValt()));
        System.out.println("\nPaxis= " + this.uanaObject.getPaxis() + ", Qaxis=" + this.uanaObject.getQaxis() + ", Taxis=" + this.uanaObject.getTaxis() + "\n");
    }

    public CalculetedObject anaaxisval(int lead, double valqrs, double valt) {
        this.giLog = false;

        double imax = 0.0;
        double ptqon = 0.0;
        double ptj = 0.0;
        double ptst = 0.0;
        double pttend = 0.0;
        double valmin = 0.0;
        double valmax = 0.0;
        imax = (double) (((Tana) this.tanaDetails.get(lead)).getSpt() + ((Tana) this.tanaDetails.get(lead)).getLen());
        pttend = -1.0;
        ptst = -1.0;
        ptj = -1.0;
        ptqon = -1.0;
        if (this.giLog) {
            System.out.println("imax =" + imax + " tana[" + lead + "].spt =" + ((Tana) this.tanaDetails.get(lead)).getSpt() + "  tana[" + lead + "].len =" + ((Tana) this.tanaDetails.get(lead)).getLen());
        }

        int i;
        for (i = Math.round((float) ((Tana) this.tanaDetails.get(lead)).getSpt()); (double) i < imax; ++i) {
            if ((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(i) == 1) {
                ptqon = (double) i;
            }

            if ((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(i) == 7) {
                ptj = (double) i;
            }

            if ((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(i) == 8) {
                ptst = (double) i;
            }

            if ((Integer) ((Tana) this.tanaDetails.get(lead)).getPts().get(i) == 12) {
                pttend = (double) i;
            }
        }

        if (ptqon >= 0.0 && ptj >= 0.0) {
            valmin = valmax = (double) (Integer) ((Trace) this.traceList.get(lead)).getArr().get((int) ptqon);

            for (i = (int) (ptqon + 1.0); (double) i <= ptj; ++i) {
                if (valmin > (double) (Integer) ((Trace) this.traceList.get(lead)).getArr().get(i)) {
                    valmin = (double) (Integer) ((Trace) this.traceList.get(lead)).getArr().get(i);
                }

                if (valmax < (double) (Integer) ((Trace) this.traceList.get(lead)).getArr().get(i)) {
                    valmax = (double) (Integer) ((Trace) this.traceList.get(lead)).getArr().get(i);
                }
            }

            valqrs = valmax - (double) (Integer) ((Trace) this.traceList.get(lead)).getArr().get((int) ptqon) - ((double) (Integer) ((Trace) this.traceList.get(lead)).getArr().get((int) ptqon) - valmin);
        } else {
            valqrs = 0.0;
        }

        if (ptst >= 0.0 && pttend >= 0.0) {
            valmin = valmax = (double) (Integer) ((Trace) this.traceList.get(lead)).getArr().get((int) pttend);

            for (i = (int) ptst; (double) i < pttend; ++i) {
                if (valmin > (double) (Integer) ((Trace) this.traceList.get(lead)).getArr().get(i)) {
                    valmin = (double) (Integer) ((Trace) this.traceList.get(lead)).getArr().get(i);
                }

                if (valmax < (double) (Integer) ((Trace) this.traceList.get(lead)).getArr().get(i)) {
                    valmax = (double) (Integer) ((Trace) this.traceList.get(lead)).getArr().get(i);
                }
            }

            valt = valmax - (double) (Integer) ((Trace) this.traceList.get(lead)).getArr().get((int) pttend) - ((double) (Integer) ((Trace) this.traceList.get(lead)).getArr().get((int) pttend) - valmin);
        } else {
            valt = 0.0;
        }

        if (this.giLog) {
            System.out.println("lead=" + lead + "imax=" + imax + " ptqon=" + ptqon + " ptj=" + ptj + " ptst=" + ptst + " pttend=" + pttend + " valmin=" + valmin + " valmax=" + valmax + "  valt =" + valt + "  valqrs=" + valqrs);
        }

        return new CalculetedObject(imax, ptqon, ptj, ptst, pttend, valmin, valmax, valt, valqrs);
    }

    public double anaaxiscal(double valI, double valaVF) {
        if (valaVF == 0.0 && valI >= 0.0) {
            return 0.0;
        } else if (valaVF == 0.0 && valI < 0.0) {
            return 180.0;
        } else if (valI == 0.0 && valaVF > 0.0) {
            return 90.0;
        } else if (valI == 0.0 && valaVF < 0.0) {
            return -90.0;
        } else {
            double dia = Math.sqrt(valI * valI + valaVF * valaVF);
            double ang;
            if (valI > 0.0 && valaVF > 0.0) {
                ang = Math.asin(valaVF / dia);
            } else if (valI < 0.0 && valaVF > 0.0) {
                ang = Math.asin(valI * -1.0 / dia) + 1.57;
            } else if (valI < 0.0 && valaVF < 0.0) {
                ang = Math.asin(valI * -1.0 / dia * -1.0) * -1.0 - 1.57;
            } else if (valI > 0.0 && valaVF < 0.0) {
                ang = Math.asin(valaVF * -1.0 / dia) * -1.0;
            } else {
                ang = 0.0;
            }

            return ang * 180.0 / 3.14;
        }
    }

    public void upuana(int lead) {
        this.giLog = false;
        if (this.hratcnt > 0) {
            this.uanaObject.setHr((float) (this.hrat / this.hratcnt));
            if (this.giLog) {
                System.out.println("\nuana.hr=" + this.uanaObject.getHr() + " hrat=" + this.hrat + "  hratcnt=" + this.hratcnt);
            }
        }

        if (this.prcnt > 0) {
            this.uanaObject.setPr(this.pr / (float) this.prcnt);
            if (this.giLog) {
                System.out.println("\nuana.pr=" + this.uanaObject.getPr() + " pr=" + this.pr + " prcnt = " + this.prcnt);
            }
        }

        if (this.pdcnt > 0) {
            this.uanaObject.setPd(this.pd / (float) this.pdcnt);
            if (this.giLog) {
                System.out.println("\nuana.pd=" + this.uanaObject.getPd() + " pd=" + this.pd + " pdcnt = " + this.pdcnt);
            }
        }

        if (this.rrcnt > 0) {
            this.uanaObject.setRr(this.rr / (float) this.rrcnt);
            if (this.giLog) {
                System.out.println("\nuana.rr=" + this.uanaObject.getRr() + " rr=" + this.rr + " rrcnt = " + this.rrcnt);
            }
        }

        if (this.qrscnt > 0) {
            this.uanaObject.setQrs(this.qrs / (float) this.qrscnt);
            if (this.giLog) {
                System.out.println("\nuana.qrs=" + this.uanaObject.getQrs() + " qrs=" + this.qrs + " qrscnt = " + this.qrscnt);
            }
        }

        if (this.qtcnt > 0) {
            this.uanaObject.setQt((double) (this.qt / (float) this.qtcnt));
            if (this.giLog) {
                System.out.println("\nuana.qt=" + this.uanaObject.getQt() + " qt=" + this.qt + " qtcnt = " + this.qtcnt);
            }
        }

        if (this.qtccnt > 0) {
            this.uanaObject.setQtc(this.qtc / (double) this.qtccnt);
            if (this.giLog) {
                System.out.println("\nuana.qt=" + this.uanaObject.getQtc() + " qt=" + this.qtc + " qtcnt = " + this.qtccnt);
            }
        }

    }
}