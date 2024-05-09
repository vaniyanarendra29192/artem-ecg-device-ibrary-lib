package com.artem.artemecgdevice.helper.ecg;

import android.content.Context;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;

import com.artem.artemecgdevice.helper.ecg.filter.FilterHelper;
import com.artem.artemecgdevice.helper.ecg.samplemodels.ArtemEcgDeviceSample;
import com.artem.artemecgdevice.helper.ecg.samplemodels.ArtemEcgFileSample;
import com.artem.artemecgdevice.helper.ecg.samplemodels.ArtemMultiParaDeviceSample;
import com.artem.artemecgdevice.helper.enumeration.MultiParaAcknowledgement;
import com.artem.artemecgdevice.helper.interpretation.EcgsLeadData;
import com.artem.artemecgdevice.helper.interpretation.QRS;
import com.artem.artemecgdevice.helper.visualiser.ArtemECGVisualiser;
import com.artem.artemecgdevice.helper.visualiser.ArtemGenerateEcgJSInterface;
import com.artem.artemecgdevice.helper.visualiser.ArtemGenerateStripEcgJSInterface;
import com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserConstants;
import com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserUpdates;
import com.artem.artemecgdevice.helper.visualiser.ArtemWebClient;
import com.artem.artemecgdevice.helper.visualiser.ViewTypeVisualiser;


import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.stream.Collectors;

/***
 *Created By Ankit
 **/

public class ArtemEcgHelper implements ArtemEcgHelperApi {
    private final Handler _nativeHandler = new Handler();
    private final LinkedList<ArtemEcgDeviceSample> _rawEcgSamples = new LinkedList<>();
    private final RawECGDataParser _rawECGDataParser = new RawECGDataParser();
    private final ConcurrentLinkedQueue<String> _plottingDataList = new ConcurrentLinkedQueue<>();
    private final List<double[]> _efWithoutScaleList = new ArrayList<>();
    private final ConcurrentLinkedQueue<String> _listCollectingData = new ConcurrentLinkedQueue<>();
    private LinkedList<List<String>> _fileEcgSamplesWithScale;
    private ArtemEcgUpdates artemEcgUpdates;
    private ArtemMultiParaUpdates artemMultiParaUpdates;
    private ArtemVisualiserUpdates artemVisualiserUpdates;
    private FilterHelper _filterHelper = new FilterHelper();
    private ArtemECGVisualiser _artemECGVisualiser;
    private CurrentEcgProcessState _currentEcgProcessState = CurrentEcgProcessState.LivePlotting;
    private Runnable _plottingRunnable;
    private Runnable _dataProcessingRunnable;
    private ArtemECGVisualiser _artemStripECGVisualiser;
    private String temperatureOld = "0";
    private int spo2Old = 0, pulseOld = 0;


    /**
     * Constructor
     */
    protected ArtemEcgHelper() {
        _setPlottingRunnable();
        _setDataProcessingRunnable();
    }

    /**
     * set Runnable For Plotting.
     */
    private void _setPlottingRunnable() {
        _plottingRunnable = () -> {
            try {
                if (_currentEcgProcessState == CurrentEcgProcessState.LivePlotting) {
                    if (_plottingDataList.size() >= 1) {
                        List<String> tempList = new ArrayList<>();
                        while (!_plottingDataList.isEmpty()) {
                            tempList.add("\""+_plottingDataList.poll()+"\"");
                        }
                        _updateVisualiserForLivePlotting(Arrays.toString(tempList.toArray()));
                    }
                }
                _nativeHandler.postDelayed(_plottingRunnable, 0);

            } catch (Exception e) {
                // TODO: handle exception
            }
        };
    }

    /**
     * set Runnable For Data Processing..
     */
    private void _setDataProcessingRunnable() {
        _dataProcessingRunnable = () -> {
            while (_rawEcgSamples.size() != 0) {
                _applyScalingFilterAndAddIntoPlottingList(_rawEcgSamples.removeFirst());
            }
            _nativeHandler.postDelayed(_dataProcessingRunnable, 0);
        };
    }

    /**
     * Description : set ArtemEcgVisualiser &  JS Interface in Native Application
     * also set Live Plotting URL in webview
     */
    @Override
    public void setArtemEcgVisualiser(ArtemECGVisualiser visualiser) {
        _artemECGVisualiser = visualiser;
        setArtemEcgVisualiserSettings(_artemECGVisualiser);
        _loadLivePlottingViewInVisualiser();
    }

    /**
     * Description : Load live plotting URL in Visualiser
     * Case 1 : when initialize the Visualiser.
     * Case 2 : when reset the library.
     */
    private void _loadLivePlottingViewInVisualiser() {
        if (_artemECGVisualiser != null) {
            _artemECGVisualiser.changeView(ViewTypeVisualiser.livePlotting);
        }
    }

    /**
     * Description : set ArtemEcgVisualiser properties
     */
    private ArtemECGVisualiser setArtemEcgVisualiserSettings(ArtemECGVisualiser visualiser) {
        visualiser.getSettings().setJavaScriptEnabled(true);
        visualiser.setWebChromeClient(new WebChromeClient());
        visualiser.setWebViewClient(new ArtemWebClient(this.artemVisualiserUpdates, this));
        visualiser.getSettings().setLoadsImagesAutomatically(true);
        visualiser.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        visualiser.getSettings().setLoadWithOverviewMode(true);
        visualiser.getSettings().setUseWideViewPort(true);
        visualiser.getSettings().setSupportZoom(true);
        visualiser.getSettings().setBuiltInZoomControls(true);
        visualiser.getSettings().setDisplayZoomControls(false);
        visualiser.getSettings().setAllowFileAccessFromFileURLs(true);
        visualiser.getSettings().setAllowUniversalAccessFromFileURLs(true);
        visualiser.setScrollBarStyle(WebView.SCROLLBARS_OUTSIDE_OVERLAY);
        visualiser.setScrollbarFadingEnabled(false);
        visualiser.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        WebView.enableSlowWholeDocumentDraw();
        ArtemGenerateEcgJSInterface artemJavascriptInterface = new ArtemGenerateEcgJSInterface(this.artemEcgUpdates, visualiser.getContext());
        ArtemGenerateStripEcgJSInterface artemGenerateStripEcgJSInterface = new ArtemGenerateStripEcgJSInterface(this.artemEcgUpdates, visualiser.getContext());
        visualiser.addJavascriptInterface(artemJavascriptInterface, ArtemVisualiserConstants.generateInterfaceName);
        visualiser.addJavascriptInterface(artemGenerateStripEcgJSInterface, ArtemVisualiserConstants.generateStripInterfaceName);
        visualiser.clearHistory();
        visualiser.clearFormData();
        visualiser.clearCache(true);
        WebSettings webSettings = visualiser.getSettings();
        webSettings.setCacheMode(WebSettings.LOAD_NO_CACHE);
        return visualiser;
    }


    /**
     * set callback for ECG
     * e.g : onEcgGraphGenerated, onEcgStripGraphGenerated, onRecordedRawEcgData,
     * onMeasurementData, onNewPlottingDataAvailable, onGenerateEcgDataAvailable
     */

    @Override
    public void setArtemEcgUpdatesCallback(ArtemEcgUpdates artemEcgUpdates) {
        this.artemEcgUpdates = artemEcgUpdates;
    }

    /**
     * set callback for ECG
     * e.g : onSpo2PulseAvailable, onTemperatureData, onBloodPressureData.
     */
    @Override
    public void setArtemMultiParaUpdatesCallback(ArtemMultiParaUpdates artemMultiParaUpdates) {
        this.artemMultiParaUpdates = artemMultiParaUpdates;
    }

    /**
     * set callback for ECG
     * e.g : onPlottingWebpageLoadComplete, onGenerateEcgWebpageLoadComplete, onGenerateEcgStripWebpageLoadComplete.
     */
    @Override
    public void setArtemVisualiserUpdatesCallback(ArtemVisualiserUpdates artemVisualiserUpdates) {
        this.artemVisualiserUpdates = artemVisualiserUpdates;
    }


    /**
     * start both thread once
     * serial port connected in USB
     * OR
     * Bluetooth Connected
     */
    public void startRunnableThreadsForPlotting() {
        _nativeHandler.postDelayed(_dataProcessingRunnable, 0);
        _nativeHandler.postDelayed(_plottingRunnable, 0);
    }

    /**
     * stop both thread once
     * case 1 : serial port close in USB
     * case 2 : disconnected bluetooth
     * case 3 : After CollectingData Done & Before Start Measurements;
     */
    public void stopRunnableThreadsForPlotting() {
        _nativeHandler.removeCallbacks(_dataProcessingRunnable);
        _nativeHandler.removeCallbacks(_plottingRunnable);
    }




    /**
     * Description : initiate Generate ECG Process
     *               Load html Page for Generate ECG Graph
     *               once Page Load complete start Collecting Data
     */
    @Override
    public void startCollectingDataWithVisualiser() {
        if (null != _artemECGVisualiser) {
            _artemECGVisualiser.changeView(ViewTypeVisualiser.generateGraph);
        }
    }

    /**
     * Description : once html Page Load complete start Collecting Data
     */
    public void startCollectingData() {
        _rawEcgSamples.clear();
        _plottingDataList.clear();
        _efWithoutScaleList.clear();
        _listCollectingData.clear();
        _currentEcgProcessState = CurrentEcgProcessState.CollectingData;
    }

    /**
     * Description : start generating ECG Strip by using Collected Raw Data. (5000 Sample)
     */
    @Override
    public void startGeneratingEcgStripGraph() {
        if (_artemStripECGVisualiser != null) {
            List<List<String>> _tempList = new ArrayList<>();
            while (!_fileEcgSamplesWithScale.isEmpty()) {
                if (_tempList.size() == 200) {
                    _artemStripECGVisualiser.addDataToView(ViewTypeVisualiser.generateGraphStrip, Arrays.toString(_tempList.toArray()));
                    _tempList.clear();
                } else {
                    _tempList.add(_fileEcgSamplesWithScale.pop());
                }
            }
        }
    }




    /**
     * Description : For Live Plotting, pass the ECG sample in JS Interface.
     */
    private void _updateVisualiserForLivePlotting(String plottingData) {
        this.artemEcgUpdates.onNewPlottingDataAvailable(plottingData);
        if (null != _artemECGVisualiser) {
            _artemECGVisualiser.addDataToView(ViewTypeVisualiser.livePlotting, plottingData);
        }
    }

    /**
     * Description : In Live Plotting & Collecting Data Process Apply Scale & filter into Raw ECG Sample
     *               This method used in Runnable for DataProcessing thread.
     */
    private void _applyScalingFilterAndAddIntoPlottingList(ArtemEcgDeviceSample leadArray) {
        if (_currentEcgProcessState == CurrentEcgProcessState.LivePlotting) {
            _plottingDataList.add(StringUtils.commaSeparatedString(_filterHelper.getEcgFilteredSamples(leadArray, true)));
        } else if (_currentEcgProcessState == CurrentEcgProcessState.CollectingData) {
            if (_efWithoutScaleList.size() < 5000) {
                double[] filteredSample = _filterHelper.getEcgFilteredSamples(leadArray, false);
                _efWithoutScaleList.add(filteredSample);
                _listCollectingData.add("\""+Arrays.stream(filteredSample).map(element -> _filterHelper.scale(element)).mapToObj(String::valueOf).collect(Collectors.joining(","))+"\"");
                if (_listCollectingData.size() == 200) {
                    _updateVisualiserForGenerateEcg(Arrays.toString(_listCollectingData.toArray()));
                    _listCollectingData.clear();
                }
            } else if (_efWithoutScaleList.size() == 5000) {
                _currentEcgProcessState = CurrentEcgProcessState.MeasurementCalculation;
                _calculateHrMeasurements();
            }
        }
    }

    private void _updateVisualiserForGenerateEcg(String plottingData) {
        this.artemEcgUpdates.onGenerateEcgDataAvailable(plottingData);
        if (null != _artemECGVisualiser) {
            _artemECGVisualiser.addDataToView(ViewTypeVisualiser.generateGraph, plottingData);
        }
    }

    /**
     * Description : Calculate Measurements
     *               Once Process state (CollectingData) Done
     *               pass Measurements & Raw ECG Data (5000 Sample) to callback
     */
    private void _calculateHrMeasurements() {
        QRS qrs = new QRS();
        try {
            EcgsLeadData[] ecgLeadSamples = new EcgsLeadData[5000];
            StringBuilder ecgRawDataBuilder = new StringBuilder();
            for (int index = 0; index < _efWithoutScaleList.size(); index++) {
                double[] withoutScaleSamples = _efWithoutScaleList.get(index);
                ecgLeadSamples[index] = new EcgsLeadData(Arrays.stream(withoutScaleSamples).mapToInt(element -> (int) (element * 0.05)).toArray());
                ecgRawDataBuilder.append(StringUtils.commaSeparatedString(withoutScaleSamples)).append("\n");
            }
            qrs._init(ecgLeadSamples);

            artemEcgUpdates.onMeasurementData(qrs.findPositiveNegativeQrs());
            artemEcgUpdates.onRecordedRawEcgData(ecgRawDataBuilder.toString());
            _currentEcgProcessState = CurrentEcgProcessState.LivePlotting;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }





    /**
     * Description : change process state = LivePlotting
     */
    public void changeCurrentEcgProcessState() {
        _currentEcgProcessState = CurrentEcgProcessState.LivePlotting;
    }

    /**
     * Description : ECG Strip is generated by using ECG raw Data (5000) Sample.
     *               call from UI
     *               setDivideParam = 160 for emptitude height
     */
    @Override
    public void startGeneratingEcgStrip(String rawEcgData, String dataSeparator, Context context) {
        _artemStripECGVisualiser = setArtemEcgVisualiserSettings(new ArtemECGVisualiser(context));
        final List<ArtemEcgFileSample> ecgSamplesWithoutScale = _rawECGDataParser.fileRawEcgDataToSamples(rawEcgData, dataSeparator);
        _filterHelper.setDivideParam(160);
        _fileEcgSamplesWithScale = ecgSamplesWithoutScale.stream().map(element -> Collections.singletonList(Arrays.stream(element.getDoubleArray()).map(elementSingle -> _filterHelper.scale(elementSingle)).mapToObj(String::valueOf).collect(Collectors.joining(",")))).collect(Collectors.toCollection(LinkedList::new));
        _filterHelper.setDivideParam(300);
        _artemStripECGVisualiser.changeView(ViewTypeVisualiser.generateGraphStrip);
    }


    /**
     * Description : USB Communication Mode
     *               ECG Raw data Conversion
     */
    public void usbEcgRawDataConversion(byte[] rawEcgBytes) {
        if (!_rawECGDataParser.listIgnoresECG.contains(new String(rawEcgBytes, StandardCharsets.UTF_8))) {
            _rawEcgSamples.addAll(_rawECGDataParser._usbEcgRawDataToSamples(rawEcgBytes));
        }
    }

    /**
     * Description : Bluetooth Communication Mode
     *               ECG Raw data Conversion
     */
    public void _bluetoothEcgRawDataConversion(byte[] rawMultiParaBytes) {
        List<ArtemEcgDeviceSample> list = _rawECGDataParser._bluetoothEcgRawDataToSamples(rawMultiParaBytes);
        _rawEcgSamples.addAll(list);
    }


    /**
     * Description : USB Communication Mode
     *               MultiPara Raw data Conversion
     */
    public void usbMultiParaRawDataConversion(byte[] rawMultiParaBytes) {
        if (!_rawECGDataParser.listIgnoresMultiPara.contains(new String(rawMultiParaBytes, StandardCharsets.UTF_8))) {
            this.artemMultiParaUpdates.onNewMultiParaEncodedRawData(new String(rawMultiParaBytes, StandardCharsets.UTF_8));
            ArtemMultiParaDeviceSample artemMultiParaDeviceSample = _rawECGDataParser._usbMultiParaRawDataToSamples(rawMultiParaBytes);
            this.artemMultiParaUpdates.onNewMultiParaDecodedRawData(artemMultiParaDeviceSample.getArtemEcgDeviceSample().toString()+","+artemMultiParaDeviceSample.getTemperature()+","+artemMultiParaDeviceSample.getSystolic()+","+artemMultiParaDeviceSample.getDiastolic()+","+artemMultiParaDeviceSample.getMean()+","+artemMultiParaDeviceSample.getPulse()+","+artemMultiParaDeviceSample.getSpo2()+"\n");
            if (!artemMultiParaDeviceSample.getTemperature().equals("0") && !artemMultiParaDeviceSample.getTemperature().equals(this.temperatureOld)) {
                this.artemMultiParaUpdates.onTemperatureData(artemMultiParaDeviceSample.getTemperature());
                this.temperatureOld = artemMultiParaDeviceSample.getTemperature();
            }
            if (artemMultiParaDeviceSample.getSystolic() != 0) {
                this.artemMultiParaUpdates.onBloodPressureData(artemMultiParaDeviceSample.getSystolic(), artemMultiParaDeviceSample.getDiastolic(), artemMultiParaDeviceSample.getMean());
            }
            if (artemMultiParaDeviceSample.getSpo2() != 0 && artemMultiParaDeviceSample.getSpo2() != spo2Old || artemMultiParaDeviceSample.getPulse() != pulseOld) {
                this.artemMultiParaUpdates.onSpo2PulseAvailable(artemMultiParaDeviceSample.getSpo2(), artemMultiParaDeviceSample.getPulse());
                spo2Old = artemMultiParaDeviceSample.getSpo2();
                pulseOld = artemMultiParaDeviceSample.getPulse();
            }
            _rawEcgSamples.add(artemMultiParaDeviceSample.getArtemEcgDeviceSample());
        }
        else{
            _identifyCommandPassAcknowledgementUsb(new String(rawMultiParaBytes, StandardCharsets.UTF_8));
        }
    }

    /**
     * Description : Bluetooth Communication Mode
     *               MultiPara Raw data Conversion
     */
    public void _bluetoothMultiParaRawDataConversion(byte[] rawMultiParaBytes) {
        if (!_rawECGDataParser.listIgnoresMultiParaBluetooth.contains(new String(rawMultiParaBytes, StandardCharsets.UTF_8))) {
            this.artemMultiParaUpdates.onNewMultiParaEncodedRawData(new String(rawMultiParaBytes, StandardCharsets.UTF_8));
            List<ArtemMultiParaDeviceSample> list = _rawECGDataParser._bluetoothMultiParaRawDataToSamples(rawMultiParaBytes);
            for (ArtemMultiParaDeviceSample artemMultiParaDeviceSample : list) {
                if(artemMultiParaDeviceSample.getAcknowledgement() != null){
                    _identifyCommandPassAcknowledgementBluetooth(artemMultiParaDeviceSample.getAcknowledgement());
                    return;
                }
                else{
                    try {
                        this.artemMultiParaUpdates.onNewMultiParaDecodedRawData(artemMultiParaDeviceSample.getArtemEcgDeviceSample().toString()+","+artemMultiParaDeviceSample.getTemperature()+","+artemMultiParaDeviceSample.getSystolic()+","+artemMultiParaDeviceSample.getDiastolic()+","+artemMultiParaDeviceSample.getMean()+","+artemMultiParaDeviceSample.getPulse()+","+artemMultiParaDeviceSample.getSpo2()+"\n");
                        if (!artemMultiParaDeviceSample.getTemperature().equals("0") && !artemMultiParaDeviceSample.getTemperature().equals(this.temperatureOld)) {
                            this.artemMultiParaUpdates.onTemperatureData(artemMultiParaDeviceSample.getTemperature());
                            this.temperatureOld = artemMultiParaDeviceSample.getTemperature();
                        }
                        if (artemMultiParaDeviceSample.getSystolic() != 0) {
                            this.artemMultiParaUpdates.onBloodPressureData(artemMultiParaDeviceSample.getSystolic(), artemMultiParaDeviceSample.getDiastolic(), artemMultiParaDeviceSample.getMean());
                        }
                        if (artemMultiParaDeviceSample.getSpo2() != 0 && artemMultiParaDeviceSample.getSpo2() != spo2Old || artemMultiParaDeviceSample.getPulse() != pulseOld) {
                            this.artemMultiParaUpdates.onSpo2PulseAvailable(artemMultiParaDeviceSample.getSpo2(), artemMultiParaDeviceSample.getPulse());
                            spo2Old = artemMultiParaDeviceSample.getSpo2();
                            pulseOld = artemMultiParaDeviceSample.getPulse();
                        }
                        _rawEcgSamples.add(artemMultiParaDeviceSample.getArtemEcgDeviceSample());
                    }catch (Exception e){
                        Log.d("Exception : ","T : "+artemMultiParaDeviceSample.getTemperature());
                    }

                }
            }
        }
        else{
            Log.d("else : ", Arrays.toString(rawMultiParaBytes));
            _identifyCommandPassAcknowledgementBluetooth(new String(rawMultiParaBytes, StandardCharsets.UTF_8));
        }

    }

    private void _identifyCommandPassAcknowledgementUsb(String text) {
        if(MultiParaAcknowledgement.startMultiParaSuccessful.getCommandUsb().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.startMultiParaSuccessful);
        }
        else if(MultiParaAcknowledgement.stopMultiParaSuccessful.getCommandUsb().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.stopMultiParaSuccessful);
        }
        else if(MultiParaAcknowledgement.startSpo2Successful.getCommandUsb().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.startSpo2Successful);
        }
        else if(MultiParaAcknowledgement.startTemperatureSuccessful.getCommandUsb().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.startTemperatureSuccessful);
        }
        else if(MultiParaAcknowledgement.startBloodPressureSuccessful.getCommandUsb().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.startBloodPressureSuccessful);
        }
        else if(MultiParaAcknowledgement.stopBloodPressureSuccessful.getCommandUsb().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.stopBloodPressureSuccessful);
        }
        else if(MultiParaAcknowledgement.getBatteryLevelZero.getCommandUsb().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.getBatteryLevelZero);
        }
        else if(MultiParaAcknowledgement.getBatteryLevelOne.getCommandUsb().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.getBatteryLevelOne);
        }
        else if(MultiParaAcknowledgement.getBatteryLevelTwo.getCommandUsb().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.getBatteryLevelTwo);
        }
        else if(MultiParaAcknowledgement.getBatteryLevelThree.getCommandUsb().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.getBatteryLevelThree);
        }
        else if(MultiParaAcknowledgement.getBatteryLevelFour.getCommandUsb().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.getBatteryLevelFour);
        }
        else if(MultiParaAcknowledgement.getBatteryLevelFive.getCommandUsb().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.getBatteryLevelFive);
        }
    }

    private void _identifyCommandPassAcknowledgementBluetooth(String text) {
        if(MultiParaAcknowledgement.startMultiParaSuccessful.getCommandBluetooth().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.startMultiParaSuccessful);
        }
        else if(MultiParaAcknowledgement.stopMultiParaSuccessful.getCommandBluetooth().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.stopMultiParaSuccessful);
        }
        else if(MultiParaAcknowledgement.startSpo2Successful.getCommandBluetooth().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.startSpo2Successful);
        }
        else if(MultiParaAcknowledgement.startTemperatureSuccessful.getCommandBluetooth().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.startTemperatureSuccessful);
        }
        else if(MultiParaAcknowledgement.startBloodPressureSuccessful.getCommandBluetooth().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.startBloodPressureSuccessful);
        }
        else if(MultiParaAcknowledgement.stopBloodPressureSuccessful.getCommandBluetooth().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.stopBloodPressureSuccessful);
        }
        else if(MultiParaAcknowledgement.getBatteryLevelZero.getCommandBluetooth().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.getBatteryLevelZero);
        }
        else if(MultiParaAcknowledgement.getBatteryLevelOne.getCommandBluetooth().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.getBatteryLevelOne);
        }
        else if(MultiParaAcknowledgement.getBatteryLevelTwo.getCommandBluetooth().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.getBatteryLevelTwo);
        }
        else if(MultiParaAcknowledgement.getBatteryLevelThree.getCommandBluetooth().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.getBatteryLevelThree);
        }
        else if(MultiParaAcknowledgement.getBatteryLevelFour.getCommandBluetooth().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.getBatteryLevelFour);
        }
        else if(MultiParaAcknowledgement.getBatteryLevelFive.getCommandBluetooth().contains(text)){
            this.artemMultiParaUpdates.onAcknowledgementData(MultiParaAcknowledgement.getBatteryLevelFive);
        }
    }

    /**
     * Description : reset All
     * Case 1 : USB detached
     * Case 2 : From Application when required
     */
    public void reset() {
        _nativeHandler.removeCallbacks(_plottingRunnable);
        _nativeHandler.removeCallbacks(_dataProcessingRunnable);
        _currentEcgProcessState = CurrentEcgProcessState.LivePlotting;
        _rawEcgSamples.clear();
        _plottingDataList.clear();
        _efWithoutScaleList.clear();
        _listCollectingData.clear();
        _filterHelper = new FilterHelper();
        _loadLivePlottingViewInVisualiser();
    }


}
