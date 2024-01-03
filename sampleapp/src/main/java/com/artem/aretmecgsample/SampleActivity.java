package com.artem.aretmecgsample;

import android.graphics.Bitmap;
import android.graphics.Color;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.artem.artemecgdevice.ArtemUsbEcgDeviceHelper;
import com.artem.artemecgdevice.helper.ecg.ArtemEcgUpdates;
import com.artem.artemecgdevice.helper.ecg.GraphHelper;
import com.artem.artemecgdevice.helper.interpretation.InterpretationResult;
import com.artem.artemecgdevice.helper.usbmanager.ArtemUsbDeviceStatus;
import com.artem.artemecgdevice.helper.usbmanager.ArtemUsbDeviceUpdates;
import com.artem.artemecgdevice.helper.visualiser.ArtemECGVisualiser;
import com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserUpdates;
import com.davemorrissey.labs.subscaleview.ImageSource;
import com.davemorrissey.labs.subscaleview.SubsamplingScaleImageView;

public class SampleActivity extends AppCompatActivity implements ArtemEcgUpdates, ArtemUsbDeviceUpdates, ArtemVisualiserUpdates {
    Animation startAnimation;
    String imageBase64Graph, rawEcgData;
    LinearLayout llEcgDeviceTestView, llEcgDeviceTestResultView;
    SubsamplingScaleImageView ivEcgGraph, ivEcgStrip;
    Button btnEcgTestProcessRetry;
    TextView tvEcgDeviceMeasurements;
    private Button btnStartEcgDevice, btnGenerateEcgGraph, btnGenerateEcgStrip;
    private TextView tvEcgDeviceConnectionInformation;
    private long mLastClickTime = 0;
    private ArtemECGVisualiser ecgVisualiser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sample);
        init();
        clearAll();
        initArtemECGVisualiser();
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
                ArtemUsbEcgDeviceHelper.getInstance().startGeneratingEcgGraphWithVisualiser();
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


    }

    private void resetView() {
        ArtemUsbEcgDeviceHelper.getInstance().reset();
        llEcgDeviceTestView.setVisibility(View.VISIBLE);
        llEcgDeviceTestResultView.setVisibility(View.GONE);
        ivEcgStrip.recycle();
    }

    private void init() {
        ArtemUsbEcgDeviceHelper.getInstance().setArtemEcgUpdatesCallback(this);
        ArtemUsbEcgDeviceHelper.getInstance().setArtemUsbDeviceUpdatesCallback(this);
        ArtemUsbEcgDeviceHelper.getInstance().setArtemVisualiserUpdatesCallback(this);

        tvEcgDeviceConnectionInformation = (TextView) findViewById(R.id.tvDeviceConnectionInformation);
        btnStartEcgDevice = (Button) findViewById(R.id.btnStartDevice);
        btnGenerateEcgGraph = (Button) findViewById(R.id.btnGenerateEcgGraph);
        btnGenerateEcgStrip = (Button) findViewById(R.id.btnGenerateEcgStrip);

        llEcgDeviceTestView = (LinearLayout) findViewById(R.id.llDeviceTestView);
        llEcgDeviceTestResultView = (LinearLayout) findViewById(R.id.llDeviceResultView);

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
    }

    private void clearAll() {
        ArtemUsbEcgDeviceHelper.getInstance().reset();
    }

    private void initArtemECGVisualiser() {
        ecgVisualiser = findViewById(R.id.Visualiser);
        ArtemUsbEcgDeviceHelper.getInstance().setArtemEcgVisualiser(ecgVisualiser);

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
    }

    private void _onUsbAttached() {
        tvEcgDeviceConnectionInformation.setVisibility(View.GONE);
        btnStartEcgDevice.setText("Start Capture ECG");
        btnStartEcgDevice.setVisibility(View.VISIBLE);
        btnGenerateEcgGraph.setEnabled(false);
        btnStartEcgDevice.startAnimation(startAnimation);
        btnGenerateEcgGraph.clearAnimation();
        btnGenerateEcgGraph.setVisibility(View.VISIBLE);
        btnStartEcgDevice.setVisibility(View.VISIBLE);
    }

    private void _onDeviceDetached() {
        tvEcgDeviceConnectionInformation.setText("Please reconnect device to capture ECG");
        tvEcgDeviceConnectionInformation.setVisibility(View.VISIBLE);
        btnStartEcgDevice.setVisibility(View.GONE);
        btnGenerateEcgGraph.setVisibility(View.GONE);
        btnGenerateEcgGraph.clearAnimation();
        btnStartEcgDevice.clearAnimation();
    }


    @Override
    public void onEcgGraphGenerated(String base64PngImage, String base64GraphImage) {
        imageBase64Graph = base64GraphImage;
        ArtemUsbEcgDeviceHelper.getInstance().startMeasurementCalculation();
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

        _showEcgGraph(interpretationResult, imageBase64Graph);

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
        btnGenerateEcgGraph.setText("Generate ECG");
        btnStartEcgDevice.setVisibility(View.VISIBLE);
        tvEcgDeviceConnectionInformation.setText("Please connect device to capture ECG");
        tvEcgDeviceConnectionInformation.setVisibility(View.GONE);
        btnStartEcgDevice.setEnabled(true);
        btnGenerateEcgGraph.setVisibility(View.VISIBLE);
        btnGenerateEcgGraph.setEnabled(false);
        btnStartEcgDevice.setVisibility(View.GONE);
        btnGenerateEcgGraph.setVisibility(View.GONE);
        tvEcgDeviceConnectionInformation.setVisibility(View.VISIBLE);
    }

    @Override
    public void onGenerateEcgWebpageLoadComplete() {

    }

    @Override
    public void onGenerateEcgStripWebpageLoadComplete() {

    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
    }
}