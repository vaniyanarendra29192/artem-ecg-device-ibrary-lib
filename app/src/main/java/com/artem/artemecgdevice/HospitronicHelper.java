package com.artem.artemecgdevice;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.hardware.usb.UsbManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.util.Log;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;

import com.artem.artemecgdevice.helper.HospitronicConstants;
import com.artem.artemecgdevice.helper.HospitronicHelperUsbStatus;
import com.artem.artemecgdevice.helper.HospitropnicHelperUpdates;
import com.artem.artemecgdevice.helper.ecg.FilterHelper;
import com.artem.artemecgdevice.helper.ecg.UsbService;
import com.artem.artemecgdevice.helper.ecg.samplemodels.HospitronicSample;
import com.artem.artemecgdevice.helper.interpretation.EcgsLeadData;
import com.artem.artemecgdevice.helper.interpretation.QRS;
import com.google.gson.Gson;

import java.io.UnsupportedEncodingException;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;


/***
 *Created By Ankit
 **/

public class HospitronicHelper {
    private static HospitronicHelper helper_instance = null;
    private final Handler hand = new Handler();
    private final ConcurrentLinkedQueue<String> plottingDataList = new ConcurrentLinkedQueue<String>();
    private final String TAG_NAME = "HOSPITRONIC_HELPER_LOG";
    boolean usbPermissionGranted = true;
    private final BroadcastReceiver mUsbReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            switch (intent.getAction()) {
                case UsbService.ACTION_USB_PERMISSION_GRANTED: // USB PERMISSION GRANTED
                    usbPermissionGranted = true;
                    Log.d(TAG_NAME, "Hospitronic device Ready");
                    break;
                case UsbService.ACTION_USB_PERMISSION_NOT_GRANTED: // USB PERMISSION NOT GRANTED
                    usbPermissionGranted = false;
                    Log.d(TAG_NAME, "USB Permission not granted");
                    break;
                case UsbService.ACTION_NO_USB: // NO USB CONNECTED
                    Log.d(TAG_NAME, "No Hospitronic device connected");
                    break;
                case UsbService.ACTION_USB_DISCONNECTED: // USB DISCONNECTED
                    Log.d(TAG_NAME, "ACTION_USB_DISCONNECTED");
                    break;
                case UsbService.ACTION_USB_NOT_SUPPORTED: // USB NOT SUPPORTED
                    Log.d(TAG_NAME, "Hospitronic device not supporte");
                    break;
            }
        }
    };
    Context maninContext;
    StringBuilder sampleBuilder = new StringBuilder("");
    String buffer = "";
    boolean usbDeviceStarted = false;
    FilterHelper filterHelper = new FilterHelper();
    int sampleCounter = 0;
    List<double[]> efWithoutScaleList = new ArrayList<>();
    List<String> listCollectingData = new ArrayList<>();
    HospitropnicHelperUpdates hospitropnicHelperUpdates;
    Runnable runEcgInterpretation = new Runnable() {
        @Override
        public void run() {
            QRS qrs = new QRS();
            try {
                EcgsLeadData[] ecgLeadSamples = new EcgsLeadData[5000];
                StringBuilder ecgRawDataBuilder = new StringBuilder();
                for (int index = 0; index < efWithoutScaleList.size(); index++) {
                    double[] withoutScaleSamples = efWithoutScaleList.get(index);
                    EcgsLeadData ecgsLeadData = new EcgsLeadData(Arrays.stream(withoutScaleSamples).mapToInt(v -> (int) (v * 0.05)).toArray());
                    ecgLeadSamples[index] = ecgsLeadData;
                    ecgRawDataBuilder.append(commaSeparatedString(withoutScaleSamples)).append("\n");

                }
                qrs._init(ecgLeadSamples);
                hospitropnicHelperUpdates.onMeasurementData(qrs.findPositiveNegativeQrs());
                hospitropnicHelperUpdates.onRawEcgData(ecgRawDataBuilder.toString());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    };
    private UsbService usbService;
    private MyHandler mHandler;
    private final ServiceConnection usbConnection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName arg0, IBinder arg1) {
            usbService = ((UsbService.UsbBinder) arg1).getService();
            usbService.setHandler(mHandler);
        }

        @Override
        public void onServiceDisconnected(ComponentName arg0) {
            usbService = null;
        }
    };
    private LinkedList<HospitronicSample> rawEcgSamples = new LinkedList<HospitronicSample>();
    private boolean ecgGenerateHasStarted = false;
    private BroadcastReceiver detachReceiver;

    private HospitronicHelper(Context context) {
        this.maninContext = context;
        mHandler = new MyHandler(context);
        setFilters();
        setUpChannel();
        setUsbListeners();
    }

    public static synchronized HospitronicHelper initialize(Context activity) {
        if (helper_instance == null) {
            helper_instance = new HospitronicHelper(activity);
        }
        return helper_instance;
    }

    public static synchronized HospitronicHelper getInstance() {
        return helper_instance;
    }

    public void setCallback(HospitropnicHelperUpdates hospitropnicHelperUpdates) {
        this.hospitropnicHelperUpdates = hospitropnicHelperUpdates;
    }

    private void setUsbListeners() {
        detachReceiver = new BroadcastReceiver() {
            public void onReceive(Context context, Intent intent) {
                if (intent.getAction().equals(UsbManager.ACTION_USB_DEVICE_DETACHED)) {
                    hospitropnicHelperUpdates.onUsbStatusChangeEvent(HospitronicHelperUsbStatus.ACTION_USB_DEVICE_DETACHED);
                    reset();
                }
                if (intent.getAction().equals(UsbManager.ACTION_USB_DEVICE_ATTACHED)) {
                    hospitropnicHelperUpdates.onUsbStatusChangeEvent(HospitronicHelperUsbStatus.ACTION_USB_DEVICE_ATTACHED);
                    startService(UsbService.class, usbConnection, null); // Start UsbService(if it was not started before) and Bind it

                }
            }
        };

        IntentFilter filter = new IntentFilter();
        filter.addAction(UsbManager.ACTION_USB_DEVICE_DETACHED);
        filter.addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED);
        maninContext.registerReceiver(detachReceiver, filter);

    }

    private void setUpChannel() {


    }

    private void setFilters() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(UsbService.ACTION_USB_PERMISSION_GRANTED);
        filter.addAction(UsbService.ACTION_NO_USB);
        filter.addAction(UsbService.ACTION_USB_DISCONNECTED);
        filter.addAction(UsbService.ACTION_USB_NOT_SUPPORTED);
        filter.addAction(UsbService.ACTION_USB_PERMISSION_NOT_GRANTED);
        this.maninContext.registerReceiver(mUsbReceiver, filter);
    }

    private void _applyScalingFilter(HospitronicSample leadArray) {
        if (!ecgGenerateHasStarted) {
            plottingDataList.add(commaSeparatedString(filterHelper.getEcgFilteredSamples(leadArray, true)));
        } else {
            if (sampleCounter == 5000) {
                usbService.serialPortClose();
                rawEcgSamples.clear();
            } else {
                double[] filteredSample = filterHelper.getEcgFilteredSamples(leadArray, false);
                efWithoutScaleList.add(filteredSample);
                listCollectingData.add(Arrays.stream(filteredSample).map(element -> filterHelper.scale(element)).mapToObj(String::valueOf).collect(Collectors.joining(",")));
                if (listCollectingData.size() == 200) {
                    hospitropnicHelperUpdates.onGenerateEcgData(new Gson().toJson(listCollectingData));
                    listCollectingData.clear();
                }
                sampleCounter++;
            }
        }
    }

    private String commaSeparatedString(double[] doubleArray) {
        return Arrays.stream(doubleArray).mapToObj(String::valueOf).collect(Collectors.joining(","));
    }

    private void startService(Class<?> service, ServiceConnection serviceConnection, Bundle extras) {
        if (!UsbService.SERVICE_CONNECTED) {
            Intent startService = new Intent(maninContext, service);
            if (extras != null && !extras.isEmpty()) {
                Set<String> keys = extras.keySet();
                for (String key : keys) {
                    String extra = extras.getString(key);
                    startService.putExtra(key, extra);
                }
            }
            maninContext.startService(startService);
        }
        Intent bindingIntent = new Intent(maninContext, service);
        maninContext.bindService(bindingIntent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    public void startDevice() {
        usbService.serialPortOpen(maninContext);
    }

    public void stopDevice() {
        usbService.serialPortClose();
    }

    public void startCollectingData() {
        ecgGenerateHasStarted = true;
    }

    public void startMeasurementCalculation() {
        hand.postDelayed(runEcgInterpretation, 0);
    }

    public void reset() {
        hand.removeCallbacks(plottingRunnable);
        hand.removeCallbacks(dataProcessingRunnable);
        ecgGenerateHasStarted = false;
        rawEcgSamples.clear();
        plottingDataList.clear();
        efWithoutScaleList.clear();
        listCollectingData.clear();
        filterHelper = new FilterHelper();
        sampleCounter = 0;
    }

    public void dispose() {
        maninContext.unregisterReceiver(detachReceiver);
        maninContext.unregisterReceiver(mUsbReceiver);
    }    Runnable dataProcessingRunnable = new Runnable() {
        @Override
        public void run() {
            while (rawEcgSamples.size() != 0) {
                _applyScalingFilter(rawEcgSamples.removeFirst());
            }
            hand.postDelayed(dataProcessingRunnable, 0);
        }
    };

    public WebView setupWebView(WebView webView) {
        webView.getSettings().setJavaScriptEnabled(true);
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new ArtemWebClient());
        webView.getSettings().setLoadsImagesAutomatically(true);
        webView.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        webView.getSettings().setLoadWithOverviewMode(true);
        webView.getSettings().setUseWideViewPort(true);
        webView.getSettings().setSupportZoom(true);
        webView.getSettings().setBuiltInZoomControls(true);
        webView.getSettings().setDisplayZoomControls(false);
        webView.getSettings().setAllowFileAccessFromFileURLs(true);
        webView.getSettings().setAllowUniversalAccessFromFileURLs(true);
        webView.setScrollBarStyle(WebView.SCROLLBARS_OUTSIDE_OVERLAY);
        webView.setScrollbarFadingEnabled(false);
        webView.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        WebView.enableSlowWholeDocumentDraw();
        ArtemJavascriptInterface artemJavascriptInterface = new ArtemJavascriptInterface();
        webView.addJavascriptInterface(artemJavascriptInterface, HospitronicConstants.generateInterfaceName);
        webView.clearHistory();
        webView.clearFormData();
        webView.clearCache(true);
        WebSettings webSettings = webView.getSettings();
        webSettings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        return webView;
    }

    private class MyHandler extends Handler {
        private final WeakReference<Context> mContext;

        public MyHandler(Context context) {
            mContext = new WeakReference<>(context);
        }

        private int[] stringToIntArrayHospitronic(String sample) {
            return Arrays.stream(sample.replace("A,", "").replace(",@\n", "").split(",")).mapToInt(element -> {
                try {
                    return Integer.parseInt(element);
                } catch (NumberFormatException ex) {
                    return -1;
                }
            }).toArray();
        }

        private int[] stringToIntArrayFTDI(String sample) {
            return Arrays.stream(sample.trim().replace("A,", "").split(",")).mapToInt(element -> {
                try {
                    return Integer.parseInt(element);
                } catch (NumberFormatException ex) {
                    return -1;
                }
            }).toArray();
        }


        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case UsbService.MESSAGE_FROM_SERIAL_PORT:
                    try {
                        String sampleString = new String((byte[]) msg.obj, "UTF-8");
                        int[] sample = stringToIntArrayHospitronic(sampleString);

                        if (sample.length == 8) {
                            rawEcgSamples.add(new HospitronicSample(sample));
                        }
                    } catch (UnsupportedEncodingException e) {
                        e.printStackTrace();
                    }
                    break;

                case UsbService.MESSAGE_FROM_SERIAL_PORT_FTDI:

                    try {
                        sampleBuilder.append(buffer).append(new String((byte[]) msg.obj, "UTF-8"));
                        buffer = "";
                        if (sampleBuilder.length() > 700) {
                            LinkedList<String> sampleList =
                                    new LinkedList<>(Arrays.asList(sampleBuilder.toString().split("@")));
                            buffer = sampleList.removeLast();
                            for (int index = 0; index < sampleList.size(); index++) {
                                String splittedSample = sampleList.get(index);
                                int[] sample = stringToIntArrayFTDI(splittedSample);
                                if (sample.length == 8) {
                                    rawEcgSamples.add(new HospitronicSample(sample));
                                }
                            }
                            sampleBuilder.setLength(0);
                        }


                    } catch (UnsupportedEncodingException e) {
                        e.printStackTrace();
                    }
                    break;
                case UsbService.SERIAL_PORT_CONNECTED:
                    hospitropnicHelperUpdates.onUsbStatusChangeEvent(HospitronicHelperUsbStatus.SERIAL_PORT_CONNECTED);
                    usbDeviceStarted = true;
                    Log.d(TAG_NAME, "Hospitronic device connected");
                    hand.postDelayed(dataProcessingRunnable, 1000);
                    hand.postDelayed(plottingRunnable, 100);
                    break;

                case UsbService.SERIAL_PORT_CLOSED:
                    hospitropnicHelperUpdates.onUsbStatusChangeEvent(HospitronicHelperUsbStatus.SERIAL_PORT_CLOSED);
                    if (!ecgGenerateHasStarted) {
                        Log.d(TAG_NAME, "Hospitronic device disconnected");
                        hand.removeCallbacks(dataProcessingRunnable);
                    }
                    break;
            }
        }
    }




    Runnable plottingRunnable = new Runnable() {
        @Override
        public void run() {
            try {
                if (!ecgGenerateHasStarted) {
                    if (plottingDataList.size() >= 1) {
                        List<String> tempList = new ArrayList<>();
                        while (!plottingDataList.isEmpty()) {
                            tempList.add(plottingDataList.poll());
                        }
                        hospitropnicHelperUpdates.onNewPlottingData(new Gson().toJson(tempList));
                    }
                }
                hand.postDelayed(plottingRunnable, 0);

            } catch (Exception e) {
                // TODO: handle exception
            }
        }
    };


}

