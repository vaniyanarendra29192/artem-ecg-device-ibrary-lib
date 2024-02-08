package com.artem.aretmecgsample;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.artem.artemecgdevice.ArtemUsbEcgDeviceHelper;
import com.artem.artemecgdevice.helper.ecg.ArtemEcgUpdates;
import com.artem.artemecgdevice.helper.ecg.ArtemMultiParaUpdates;
import com.artem.artemecgdevice.helper.ecg.GraphHelper;
import com.artem.artemecgdevice.helper.interpretation.InterpretationResult;
import com.artem.artemecgdevice.helper.usbmanager.ArtemUsbDeviceStatus;
import com.artem.artemecgdevice.helper.usbmanager.ArtemUsbDeviceUpdates;
import com.artem.artemecgdevice.helper.usbmanager.ConnectionStatus;
import com.artem.artemecgdevice.helper.usbmanager.DeviceType;
import com.artem.artemecgdevice.helper.usbmanager.MultiParaCommand;
import com.artem.artemecgdevice.helper.visualiser.ArtemECGVisualiser;
import com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserUpdates;
import com.artem.artemecgdevice.helper.visualiser.ViewTypeVisualiser;
import com.davemorrissey.labs.subscaleview.ImageSource;
import com.davemorrissey.labs.subscaleview.SubsamplingScaleImageView;

import java.text.DecimalFormat;

public class SampleActivity extends AppCompatActivity implements ArtemEcgUpdates, ArtemUsbDeviceUpdates, ArtemVisualiserUpdates, ArtemMultiParaUpdates {
    Animation startAnimation;
    String imageBase64Graph, rawEcgData;
    InterpretationResult interpretationResult;
    LinearLayout llEcgDeviceTestView, llEcgDeviceTestResultView, llMultiParaVitalView;
    SubsamplingScaleImageView ivEcgGraph, ivEcgStrip;
    Button btnEcgTestProcessRetry;
    TextView tvEcgDeviceMeasurements;
    private Button btnStartEcgDevice, btnGenerateEcgGraph, btnGenerateEcgStrip, btnSPO2, btnBloodPressure, btnTemperature;
    private TextView tvEcgDeviceConnectionInformation, tvSpo2, tvPulse, tvSystolic, tvDiastolic, tvTemperature;
    private long mLastClickTime = 0;
    private ArtemECGVisualiser ecgVisualiser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sample);
        init();
        clearAll();
        initECGVisualiserAndCallBacks();
        setUpClickListeners();
    }

    private void setUpClickListeners() {
        btnGenerateEcgStrip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ArtemUsbEcgDeviceHelper.getInstance().startGeneratingEcgStrip(rawEcgData, "\n");
            }
        });
        btnGenerateEcgGraph.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {


                if (SystemClock.elapsedRealtime() - mLastClickTime < 1000) {
                    return;
                }
                mLastClickTime = SystemClock.elapsedRealtime();
                System.runFinalization();
                Runtime.getRuntime().gc();
                System.gc();
                ArtemUsbEcgDeviceHelper.getInstance().startCollectingDataWithVisualiser();
                btnStartEcgDevice.setEnabled(false);
                btnGenerateEcgGraph.setEnabled(false);
                btnStartEcgDevice.setTextColor(Color.parseColor("#9E9E9E"));
                btnGenerateEcgGraph.setTextColor(Color.parseColor("#9E9E9E"));
                btnGenerateEcgGraph.clearAnimation();
                System.gc();
            }
        });

        btnStartEcgDevice.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (btnStartEcgDevice.getText().toString().trim().equalsIgnoreCase("Start Capture ECG")) {
                    ArtemUsbEcgDeviceHelper.getInstance().startDevice();
                } else {
                    ArtemUsbEcgDeviceHelper.getInstance().stopDevice();
                }
            }
        });

        btnEcgTestProcessRetry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                resetView();
            }
        });

        btnTemperature.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArtemUsbEcgDeviceHelper.getInstance().sendMultiParaCommand(MultiParaCommand.startTemperature);
            }
        });

        btnBloodPressure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArtemUsbEcgDeviceHelper.getInstance().sendMultiParaCommand(MultiParaCommand.startBloodPressure);
            }
        });

        btnSPO2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArtemUsbEcgDeviceHelper.getInstance().sendMultiParaCommand(MultiParaCommand.startSpo2Heart);
            }
        });
    }

    private void resetView() {
        ecgVisualiser.changeView(ViewTypeVisualiser.livePlotting);
        llEcgDeviceTestView.setVisibility(View.VISIBLE);
        llEcgDeviceTestResultView.setVisibility(View.GONE);
        ivEcgStrip.recycle();
    }

    private void init() {
        tvEcgDeviceConnectionInformation = (TextView) findViewById(R.id.tvDeviceConnectionInformation);
        btnStartEcgDevice = (Button) findViewById(R.id.btnStartDevice);
        btnGenerateEcgGraph = (Button) findViewById(R.id.btnGenerateEcgGraph);
        btnGenerateEcgStrip = (Button) findViewById(R.id.btnGenerateEcgStrip);
        llEcgDeviceTestView = (LinearLayout) findViewById(R.id.llDeviceTestView);
        llEcgDeviceTestResultView = (LinearLayout) findViewById(R.id.llDeviceResultView);
        llMultiParaVitalView = (LinearLayout) findViewById(R.id.llMultiParaVital);
        llMultiParaVitalView.setVisibility(View.GONE);
        startAnimation = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.blinking_animation);
        ivEcgGraph = (SubsamplingScaleImageView) findViewById(R.id.EcgGraphIV);
        ivEcgStrip = (SubsamplingScaleImageView) findViewById(R.id.EcgGraphIVStrip);
        btnEcgTestProcessRetry = (Button) findViewById(R.id.EcgGraphBtnRetry);
        tvEcgDeviceMeasurements = (TextView) findViewById(R.id.tvMeasurement);
        llEcgDeviceTestView.setVisibility(View.VISIBLE);
        llEcgDeviceTestResultView.setVisibility(View.GONE);
        btnStartEcgDevice.setVisibility(View.GONE);
        btnGenerateEcgGraph.setVisibility(View.GONE);
        tvEcgDeviceConnectionInformation.setVisibility(View.VISIBLE);
        tvSpo2 = (TextView) findViewById(R.id.tvSpo2);
        tvPulse = (TextView) findViewById(R.id.tvPulse);
        tvSystolic = (TextView) findViewById(R.id.tvSystolic);
        tvDiastolic = (TextView) findViewById(R.id.tvDiastolic);
        tvTemperature = (TextView) findViewById(R.id.tvTemperature);
        btnBloodPressure = (Button) findViewById(R.id.btnMeasureBP);
        btnSPO2 = (Button) findViewById(R.id.btnMeasureSPO2);
        btnTemperature = (Button) findViewById(R.id.btnMeasureTemperature);
    }

    private void clearAll() {
        ArtemUsbEcgDeviceHelper.getInstance().reset();
    }

    private void initECGVisualiserAndCallBacks() {
        ecgVisualiser = findViewById(R.id.Visualiser);
        /**
         * we can set callbacks individual as well
         *  ArtemUsbEcgDeviceHelper.getInstance().setArtemEcgUpdatesCallback(this);
         *  ArtemUsbEcgDeviceHelper.getInstance().setArtemUsbDeviceUpdatesCallback(this);
         *  ArtemUsbEcgDeviceHelper.getInstance().setArtemVisualiserUpdatesCallback(this);
         * */
        ArtemUsbEcgDeviceHelper.getInstance().setArtemEcgVisualiser(ecgVisualiser,this,this,this);
        ArtemUsbEcgDeviceHelper.getInstance().setArtemMultiParaUpdatesCallback(this);
    }

    private void _onSerialPortClosed() {
        btnStartEcgDevice.setText("Start Capture ECG");
        btnStartEcgDevice.startAnimation(startAnimation);
        btnGenerateEcgGraph.clearAnimation();
        btnGenerateEcgGraph.setEnabled(false);

    }

    private void _onSerialPortConnected() {
        btnStartEcgDevice.setText("Stop Capture ECG");
        btnGenerateEcgGraph.setEnabled(true);
        btnStartEcgDevice.clearAnimation();
        btnGenerateEcgGraph.startAnimation(startAnimation);
        llMultiParaVitalView.setVisibility(View.VISIBLE);
        if (ArtemUsbEcgDeviceHelper.getInstance().getDeviceType() == DeviceType.MULTIPARA) {
            ArtemUsbEcgDeviceHelper.getInstance().sendMultiParaCommand(MultiParaCommand.startMultiPara);
            llMultiParaVitalView.setVisibility(View.VISIBLE);
        } else if (ArtemUsbEcgDeviceHelper.getInstance().getDeviceType() == DeviceType.ECG) {
            llMultiParaVitalView.setVisibility(View.GONE);
        }
    }

    private void _onUsbAttached() {
        tvEcgDeviceConnectionInformation.setVisibility(View.GONE);
        btnStartEcgDevice.setText("Start Capture ECG");
        btnStartEcgDevice.setVisibility(View.VISIBLE);
        btnGenerateEcgGraph.setEnabled(false);
        btnStartEcgDevice.setEnabled(true);
        btnStartEcgDevice.startAnimation(startAnimation);
        btnGenerateEcgGraph.clearAnimation();
        btnGenerateEcgGraph.setVisibility(View.VISIBLE);
        btnStartEcgDevice.setVisibility(View.VISIBLE);
    }

    private void _onDeviceDetached() {
        tvEcgDeviceConnectionInformation.setVisibility(View.VISIBLE);
        btnStartEcgDevice.setVisibility(View.GONE);
        btnGenerateEcgGraph.setVisibility(View.GONE);
        btnGenerateEcgGraph.clearAnimation();
        btnStartEcgDevice.clearAnimation();
    }


    @Override
    public void onEcgGraphGenerated(String base64PngImage, String base64GraphImage) {
        imageBase64Graph = base64GraphImage;
        ArtemUsbEcgDeviceHelper.getInstance().stopDevice();
        this.runOnUiThread(new Runnable() {
            @Override
            public void run() {
                _showEcgGraph(interpretationResult, imageBase64Graph);
            }
        });


    }

    @Override
    public void onEcgStripGraphGenerated(String base64PngImage, String base64StripGraphImage) {
        _showEcgStrip(base64StripGraphImage);
    }

    @Override
    public void onRecordedRawEcgData(String rawEcgData) {
        this.rawEcgData = rawEcgData;
    }

    @Override
    public void onMeasurementData(InterpretationResult interpretationResult) {
        this.interpretationResult =interpretationResult;
    }

    @Override
    public void onNewPlottingDataAvailable(String newPlottingData) {

    }

    @Override
    public void onGenerateEcgDataAvailable(String newPlottingData) {

    }

    private void _showEcgGraph(InterpretationResult interpretationResult, String imageBase64) {
        ivEcgGraph.setImage(ImageSource.bitmap(GraphHelper.convertBase64ToBitmap(imageBase64, Bitmap.CompressFormat.JPEG)));
        String measurements = interpretationResult.jsonString().replaceAll(",", ",\n").replaceAll("\\{", "").replaceAll("\\}", "").replaceAll("\"", "").replaceAll(",", "").replaceAll(":", " : ");
        tvEcgDeviceMeasurements.setText("Measurement : \n" + measurements);
        llEcgDeviceTestResultView.setVisibility(View.VISIBLE);
        llEcgDeviceTestView.setVisibility(View.GONE);

    }

    private void _showEcgStrip(String imageBase64) {
        ivEcgStrip.setImage(ImageSource.bitmap(GraphHelper.convertBase64ToBitmap(imageBase64, Bitmap.CompressFormat.JPEG)));
    }

    @Override
    public void onUsbStatusChangeEvent(ArtemUsbDeviceStatus status) {
        switch (status) {
            case ACTION_USB_DEVICE_ATTACHED:
                _onUsbAttached();
                break;
            case ACTION_USB_DEVICE_DETACHED:
                _onDeviceDetached();
                break;
            case SERIAL_PORT_CONNECTED:
                _onSerialPortConnected();
                break;
            case SERIAL_PORT_CLOSED:
                _onSerialPortClosed();
                break;
            default:
        }
    }

    @Override
    public void onPlottingWebpageLoadComplete() {
        btnStartEcgDevice.setText("Start Capture ECG");
        btnStartEcgDevice.setTextColor(Color.parseColor("#254D99"));
        btnGenerateEcgGraph.setTextColor(Color.parseColor("#254D99"));
        _setCaptureECGView(ArtemUsbEcgDeviceHelper.getInstance().getUsbConnectionStatus());

    }

    private void _setCaptureECGView(ConnectionStatus status) {
        switch (status) {
            case CONNECTED:
                if (ArtemUsbEcgDeviceHelper.getInstance().isSerialPortConnected()) {
                    _onSerialPortConnected();
                } else {
                    _onUsbAttached();
                }
                break;
            case DISCONNECTED:
                _onDeviceDetached();
                break;
            default:
        }
    }

    @Override
    public void onGenerateEcgWebpageLoadComplete() {

    }

    @Override
    public void onGenerateEcgStripWebpageLoadComplete() {
    }

    @Override
    public void onSpo2PulseAvailable(int spo2, int pulse) {
        _setSpo2PulseText(spo2, pulse);
    }

    @Override
    public void onTemperatureData(String temperature) {
        _setTemperatureText(getTemperatureCelsiusToFahrenheit(temperature));
    }

    private Double getTemperatureCelsiusToFahrenheit(String temp) {
        Double a = Double.parseDouble(String.valueOf(temp));
        Double b = a * 9 / 5 + 32;
        return b;
    }

    @Override
    public void onBloodPressureData(int systolic, int diastolic, int mean) {
        _setBloodPressureText(systolic, diastolic, mean);
    }

    private void _setSpo2PulseText(int spo2, int pulse) {
        this.tvSpo2.setText("SPO2 : " + spo2);
        this.tvPulse.setText("Pulse : " + pulse);
    }

    private void _setBloodPressureText(int systolic, int diastolic, int mean) {
        this.tvSystolic.setText("Systolic : " + systolic);
        this.tvDiastolic.setText("Diastolic : " + diastolic);
    }

    private void _setTemperatureText(double temperature) {
        this.tvTemperature.setText("Temperature : " + new DecimalFormat("##.##").format(temperature));
    }
}