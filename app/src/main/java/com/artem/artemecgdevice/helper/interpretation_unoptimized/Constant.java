package com.artem.artemecgdevice.helper.interpretation_unoptimized;

 public class  Constant {
	public static final int PABNORMALLIMB=2;
	public static final int TOTAL_SAMPLES_PER_LEAD=2400;
	public static final int TOTAL_LEADS=12;
//	public static final int TOTAL_RHYTHM_LEADS=3;
	public static final int AQRSPAUSE=40;
	 //AQRSTHRESH=		                  51;	
	public static final int AQRSTHRESH=102;		// ARVIND= 23Oct07; Original value 51.
	public static final int  THRESHOLD_QRS_VALUE=51;
	public static final int AQRSWIDMIN=10;
	public static final int  AQRSWIDMAX=40; 
	public static final int AQRSTALL=800;
	public static final int MINFLATH=8;
	public static final int MINFLATV=28;
	public static final int MAXFLATV=75;
	public static final int  NORMAL_QRS_WIDTH=29; 
	public static final int MINIMUM_QRS_WIDTH=6;            //change by shyam 3/1/03 //10
	public static final int MAXIMUM_QRS_WIDTH=40; 
	public static final int TOTAL_ANALYSIS_TIME=10; 
	public static final int MIN_MED_WIDTH=112;
	public static final int MAX_MED_WIDTH=360;
	public static final int TRUE=1;
	public static final int FALSE=0;
	public static final int TEAK_PER_SECOND=240;
	public static final int MAXIMUM_RR_INTERVAL=360;
	public static final int MINIMUM_RR_INTERVAL=56;          //Refractory period assumed 240msec change on 22/03/06
	public static final int  RHYTHM_LEAD1=5;          // indicates Lead aVF as rhythm lead
	public static final int RHYTHM_LEAD2=10;		 // indicates Lead V5 as rhythm lead
	public static final int RHYTHM_LEAD3=11;		 // indicates Lead V6 as rhythm lead
	public static final int POSTJ_POINT=7;		 // sets the default value for postj point in CST setup.
	public static final int POINT_Q=1;
	public static final int MAXIMUM_POINT=2;
	public static final int POINT_J=3;
	public static final int POINT_ST=4;
	public static final int T_ENDPOINT=5;
	public static final int PTPON=6;
	public static final int PTPEND=7;
	public static final int MAX_QRS_COUNT=50;
	public static final int LEFT_OF_Q_POINT=32;
	public static final int SUMAVCNT=3;
	public static final int MAXFAULT=3;
	public static final int EXPAMEDS=1;
	public static final int TOTAL_RHYTHM_LEADS=3;	
	//public static final int /////
	public static final int TSTICK=12;
	public static final int TSTICKL=10;
	public static final int TSLOPDIV=5;
	public static final int TSLOPMIN=25;
	public static final int TSLOPMAX=65;
	public static final int TWIDMIN=20;
	public static final int TWIDMAX=100;
	public static final int PSTICK=8;
	public static final int PSTICKL=8;
	public static final int PSLOPE=30;
	public static final int PWIDMIN=14;
	public static final int PWIDMAX=50;
	public static final int TUP=0;
	public static final int TINV=1;
	public static final int TBI=2;
	public static final int PUP=0;
	public static final int PINV=1;
	public static final int PBI=2;
	public static final int pqrsok=1;
	public static final int MAXRINT=48;
	public static final int MAXSEP=25;
	public static final int NORMAL=0;           // normal ecg
	public static final int UNDETERMINED=1;           // Unable to Interprete the ECG
	public static final int SIN_RHY=2;           // normal sinus rhythm.
	 /*  HYPERTROPHY   */
	public static final int HYP_LA=2;          // left artial hypertrophy
	public static final int HYP_RA=3;          // right atrial hypertrophy
	public static final int HYP_LV=4;          // left ventricular hypertrophy
	public static final int HYP_RV=5;          // right ventricular hypertrophy
	public static final int HYP_BIV=6;          // left and right ventricular hypertrophy
		/*   RHYTHM  */
	public static final int SIN_BRADY=7;          // sinus bradycardia
	public static final int SIN_TACHY=8;          // sinus tachycardia
	public static final int SIN_ARRHY=9;         // sinus arrhythmia
	public static final int AT_ECT=10;	    // atrial ectopic
	public static final int S_VEN_TACHY=                      11;       // supraventricular tachycardia
	public static final int VPB=                              12;  	   // ventricular premature beat
	public static final int BI_VPB=                           13;  	   // bigemini ventricular premature beat
	public static final int TRI_VPB=                          14;  	   // trigemini ventricular premature beat
	public static final int VEN_TACHY=                        15;        // ventricular tachycardia
	//  S_VEN_ARRHY		16  // supraventricular arrhythmia.
	public static final int AT_FLUT=                         16;        // atrial flutter
		/* CONDUCTION DEFECTS  */
	public static final int F_AVB=                            17;        // first degree AV block
	public static final int S_AVB=                            18;        // second degree AV block
	public static final int T_AVB=                            19;        // third degree AV block
	public static final int LBBB=                             20;        // left bundle branch block
	public static final int RBBB=                             21;        // right bundle branch block
	public static final int INC_RBBB=                         22;        // incomplete right bundle branch block
	public static final int LAHB=                             23;        // left anterior hemi block
	public static final int LPHB=                             24;        // left posterior hemi block
	public static final int BBBB=                             25;        // bilateral bundle branch block
	public static final int TRI_BBB=                          26;        // trifascicular bundle branch block
	/* MYOCARDIAL INFARCTION0  */
	public static final int  ANTLAT_INFA=                      27;        // anterolateral myocardial infarction
	public static final int ANTSEP_INFA=                      28;        // anteroseptal  myocardial infarction
	public static final int APICAL_INFA=                      29;       // apical myocardial infarction
	public static final int POSTINF_INFA=                     30;        // posteroinferior myocardial infarction
	public static final int POSTLAT_INFA=                     31;        // posterolateral myocardial infarction
		/* MYOCARDIAL INJURY  */
	public static final int ANTLAT_MYO_INJU=                  32;        // anterolateral myocardial injury
	public static final int ANTSEP_MYO_INJU=                  33;        // anteroseptal  myocardial injury
	public static final int APICAL_MYO_INJU=                  34;        // apical myocardial injury
	public static final int POSTINF_MYO_INJU=                 35;        // posteroinferior myocardial injury
	public static final int POSTLAT_MYO_INJU=                 36;        // posterolateral myocardial injury
		   /*  SUBENDOCARDIAL INJURY */
	public static final int ANTSEP_SUB_INJU=                  37;        // anteroseptal subendocardial injury
	public static final int ANTLAT_SUB_INJU=                  38;        // anterolateral subendocardial injury
	public static final int LATERAL_SUB_INJU=                 39;        // lateral subendocardial injury
		/*  MYOCARDIAL ISCHEMIA */
	public static final int ANTSEP_ISCH=                      40;        // anteroseptal myocardial ischemia
	public static final int ANTLAT_ISCH=                      41;        // anterolateral myocardial ischemia
	public static final int LATERAL_ISCH=                     42;        // lateral myocardial ischemia
	public static final int INFERIOR_ISCH=                    43;        // inferior myocardial ischemia
	public static final int GEN_INFA=				          44;        //general myocardial infarction
	public static final int ABNORMAL=                         45;          // possibly abnormal ecg
	public static final int S_VEN_ARRHY=                      10;
	public static final int HISTORY=				          12;  // History of data for filtering techniques
	//****Newly added for AnaMore.cpp******//
	public static final int QAXISL=                           20;              // Left axis deviation.
	public static final int QAXISR=                           21;              // Right axis deviation.
	public static final int QRSCHEST=                         7;               // Abnormal QRS complex in chest leads.
	public static final int VAT=                              19;              // Abnormal VAT.
	public static final int NO_P=				              1;		     // No P wave is detected in  4 or more leads.
	public static final int PABNORMALAUG=                     3;               // P wave abnormality augmented limb leads.
	public static final int PABNORMALCHEST=                   4;               // P wave abnormality chest leads.
	public static final int QRSINT=                           17;              // Abnormal QRS interval.
	public static final int QRSLIMB=                          5;               // Abnormal QRS complex in limb leads.
	public static final int STSLOPLIMB=                       14;              // ST abnormality in limb leads.
	public static final int STSLOPAUG=                        15;              // ST abnormality in augmented limb leads.
	public static final int STSLOPCHEST=                      16;              // ST abnormality in chest leads.
	public static final int HRABNORMAL=                       0;               // Abnormal heart rate.
	public static final int RRDIFF=                           22;		// Irregular rhythm.
	public static final int TTYPE=8;               // TTYPE abnormality.
	public static final int TLIMB=9;               // Abnormal T wave in limb leads.
	public static final int TCHEST=10;              // Abnormal T wave in chest leads.
	public static final int PR_INT=23;		// Abnormal PR interval.
	public static final double PI=3.1427;  // vlaue for pi.
	public static final int OTHER_NORMAL=24;       // otherwise normal ECG
	// Types Of reports available
	public static final int MAINREPORT=1;
	public static final int SUMMARYREPORT=2;
	public static final int DETANAREPORT=3;
	public static final int LINKED_MEDIANS=4;
	public static final int BASELINE_PEAKEX=5;
	public static final int BASELINE_MAXSTDEP=6;
	public static final int BASELINE_MAXSTELE=7;
	public static final int MAXST_LINKED_MEDIANS=8;
	public static final int MAXSTELE_LINKED_MEDIANS=9;
	public static final int ST_TRENDS=10;
	public static final int TABMED_SUMMARY=11;
	public static final int EECGSUMMARY_REPORT=12;
	public static final int HRBP_TRENDS_REPORT=13;
	public static final int MEDIAN_SUMMARY=15;
	public static final int EECG_CURRENT_RAW_DATA=		      16;
	public static final int EECG_CURRENT_LINKED_MEDIAN_DATA=  17;
	public static final int EECG_STORED_ONLINE_ECG_REPORTS=	  18;
	// For EECG
	public static final int TEN_SECONDS=10; //value indicates 10 seconds
	public static final int ONE_MINUTE=60; //value indicates 60 seconds
											//means 1 minute
	public static final int TWO_MINUTES=120; //value indicates 120 seconds
								          //means 2 minutes
	public static final int THREE_MINUTES=180; //value indicates 180 seconds
								           //means 3 minutes
	public static final int BYTES_SET=17478;
	public static final int USER_INTERVALS=20;
	public static final int HR_COUNT=250;
	public static final int BP_COUNT=250;
}
