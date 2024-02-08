package com.artem.artemecgdevice.helper.ecg;

import android.content.Context;
import android.os.Handler;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;

import com.artem.artemecgdevice.helper.ecg.filter.FilterHelper;
import com.artem.artemecgdevice.helper.ecg.samplemodels.ArtemEcgDeviceSample;
import com.artem.artemecgdevice.helper.ecg.samplemodels.ArtemEcgFileSample;
import com.artem.artemecgdevice.helper.ecg.samplemodels.ArtemMultiParaDeviceSample;
import com.artem.artemecgdevice.helper.interpretation.EcgsLeadData;
import com.artem.artemecgdevice.helper.interpretation.QRS;
import com.artem.artemecgdevice.helper.visualiser.ArtemECGVisualiser;
import com.artem.artemecgdevice.helper.visualiser.ArtemGenerateEcgJSInterface;
import com.artem.artemecgdevice.helper.visualiser.ArtemGenerateStripEcgJSInterface;
import com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserConstants;
import com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserUpdates;
import com.artem.artemecgdevice.helper.visualiser.ArtemWebClient;
import com.artem.artemecgdevice.helper.visualiser.ViewTypeVisualiser;
import com.google.gson.Gson;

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

    protected ArtemEcgHelper() {
        _setPlottingRunnable();
        _setDataProcessingRunnable();
    }

    private void _setDataProcessingRunnable() {
        _dataProcessingRunnable = () -> {
            while (_rawEcgSamples.size() != 0) {
                _applyScalingFilterAndAddIntoPlottingList(_rawEcgSamples.removeFirst());
            }
            _nativeHandler.postDelayed(_dataProcessingRunnable, 0);
        };
    }

    private void _setPlottingRunnable() {
        _plottingRunnable = () -> {
            try {
                if (_currentEcgProcessState == CurrentEcgProcessState.LivePlotting) {
                    if (_plottingDataList.size() >= 1) {
                        List<String> tempList = new ArrayList<>();
                        while (!_plottingDataList.isEmpty()) {
                            tempList.add(_plottingDataList.poll());
                        }
                        _updateVisualiserForLivePlotting(new Gson().toJson(tempList));
                    }
                }
                _nativeHandler.postDelayed(_plottingRunnable, 0);

            } catch (Exception e) {
                // TODO: handle exception
            }
        };
    }

    public void startRunnableThreadsForPlotting() {
        _nativeHandler.postDelayed(_dataProcessingRunnable, 0);
        _nativeHandler.postDelayed(_plottingRunnable, 0);
    }

    public void stopRunnableThreadsForPlotting() {
        _nativeHandler.removeCallbacks(_dataProcessingRunnable);
        _nativeHandler.removeCallbacks(_plottingRunnable);
    }

    @Override
    public void setArtemEcgVisualiser(ArtemECGVisualiser visualiser) {
        _artemECGVisualiser = visualiser;
        setArtemEcgVisualiserSettings(_artemECGVisualiser);
        _loadLivePlottingViewInVisualiser();
    }

    private ArtemECGVisualiser setArtemEcgVisualiserSettings(ArtemECGVisualiser visualiser) {
        visualiser.getSettings().setJavaScriptEnabled(true);
        visualiser.setWebChromeClient(new WebChromeClient());
        visualiser.setWebViewClient(new ArtemWebClient(this.artemVisualiserUpdates));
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

    @Override
    public void setArtemEcgUpdatesCallback(ArtemEcgUpdates artemEcgUpdates) {
        this.artemEcgUpdates = artemEcgUpdates;
    }

    @Override
    public void setArtemMultiParaUpdatesCallback(ArtemMultiParaUpdates artemMultiParaUpdates) {
        this.artemMultiParaUpdates = artemMultiParaUpdates;
    }

    @Override
    public void setArtemVisualiserUpdatesCallback(ArtemVisualiserUpdates artemVisualiserUpdates) {
        this.artemVisualiserUpdates = artemVisualiserUpdates;
    }

    @Override
    public void startCollectingDataWithVisualiser() {
        if (null != _artemECGVisualiser) {
            _artemECGVisualiser.changeView(ViewTypeVisualiser.generateGraph);
        }
    }

    @Override
    public void startGeneratingEcgStripGraph() {
        if (_artemStripECGVisualiser != null) {
            List<List<String>> _tempList = new ArrayList<>();
            while (!_fileEcgSamplesWithScale.isEmpty()) {
                if (_tempList.size() == 200) {
                    _artemStripECGVisualiser.addDataToView(ViewTypeVisualiser.generateGraphStrip, new Gson().toJson(_tempList));
                    _tempList.clear();
                } else {
                    _tempList.add(_fileEcgSamplesWithScale.pop());
                }
            }
        }
    }


    private void _loadLivePlottingViewInVisualiser() {
        if (_artemECGVisualiser != null) {
            _artemECGVisualiser.changeView(ViewTypeVisualiser.livePlotting);
        }
    }

    private void _updateVisualiserForLivePlotting(String plottingData) {
        this.artemEcgUpdates.onNewPlottingDataAvailable(plottingData);
        if (null != _artemECGVisualiser) {
            _artemECGVisualiser.addDataToView(ViewTypeVisualiser.livePlotting, plottingData);
        }
    }

    private void _applyScalingFilterAndAddIntoPlottingList(ArtemEcgDeviceSample leadArray) {
        if (_currentEcgProcessState == CurrentEcgProcessState.LivePlotting) {
            _plottingDataList.add(StringUtils.commaSeparatedString(_filterHelper.getEcgFilteredSamples(leadArray, true)));
        } else if (_currentEcgProcessState == CurrentEcgProcessState.CollectingData) {
            if (_efWithoutScaleList.size() < 5000) {
                double[] filteredSample = _filterHelper.getEcgFilteredSamples(leadArray, false);
                _efWithoutScaleList.add(filteredSample);
                _listCollectingData.add(Arrays.stream(filteredSample).map(element -> _filterHelper.scale(element)).mapToObj(String::valueOf).collect(Collectors.joining(",")));
            } else if (_efWithoutScaleList.size() == 5000) {
                _currentEcgProcessState = CurrentEcgProcessState.MeasurementCalculation;
                stopRunnableThreadsForPlotting();
                _calculateHrMeasurements();
            }
        }
    }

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
            passDataToVisualiserForGenerateGraphCallbackUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void startCollectingData() {
        _rawEcgSamples.clear();
        _plottingDataList.clear();
        _efWithoutScaleList.clear();
        _listCollectingData.clear();
        _currentEcgProcessState = CurrentEcgProcessState.CollectingData;
    }

    private void passDataToVisualiserForGenerateGraphCallbackUpdate() {
        _currentEcgProcessState = CurrentEcgProcessState.GeneratingGraph;
        List<String> tempList = new ArrayList<>();
        while (!_listCollectingData.isEmpty()) {
            tempList.add(_listCollectingData.poll());
            if (tempList.size() == 200) {
                String plottingData = new Gson().toJson(tempList);
                this.artemEcgUpdates.onGenerateEcgDataAvailable(plottingData);
                if (null != _artemECGVisualiser) {
                    _artemECGVisualiser.addDataToView(ViewTypeVisualiser.generateGraph, plottingData);
                }
                tempList.clear();
            }
        }
        _currentEcgProcessState = CurrentEcgProcessState.LivePlotting;
    }


    public void _changeCurrentEcgProcessState() {
        _currentEcgProcessState = CurrentEcgProcessState.LivePlotting;
    }

    @Override
    public void startGeneratingEcgStrip(String rawEcgData, String dataSeparator, Context context) {
        _artemStripECGVisualiser = setArtemEcgVisualiserSettings(new ArtemECGVisualiser(context));
        final List<ArtemEcgFileSample> ecgSamplesWithoutScale = _rawECGDataParser.fileRawEcgDataToSamples(rawEcgData, dataSeparator);
        _fileEcgSamplesWithScale = ecgSamplesWithoutScale.stream().map(element -> Collections.singletonList(Arrays.stream(element.getDoubleArray()).map(elementSingle -> _filterHelper.scale(elementSingle)).mapToObj(String::valueOf).collect(Collectors.joining(",")))).collect(Collectors.toCollection(LinkedList::new));
        _artemStripECGVisualiser.changeView(ViewTypeVisualiser.generateGraphStrip);
    }

    public void processEcgData(byte[] rawEcgBytes) {
        if (!_rawECGDataParser.listIgnoresECG.contains(new String(rawEcgBytes, StandardCharsets.UTF_8))) {
            _rawEcgSamples.addAll(_rawECGDataParser.ftdiRawEcgDataToSamples(rawEcgBytes));
        }
    }

    public void addRawMultiParaDataToSamples(byte[] rawMultiParaBytes) {
        if (!_rawECGDataParser.listIgnoresMultiPara.contains(new String(rawMultiParaBytes, StandardCharsets.UTF_8))) {
            ArtemMultiParaDeviceSample artemMultiParaDeviceSample = _rawECGDataParser.multiParaRawDataToSamples(rawMultiParaBytes);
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
    }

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
