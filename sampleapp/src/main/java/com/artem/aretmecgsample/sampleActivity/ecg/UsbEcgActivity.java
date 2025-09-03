package com.artem.aretmecgsample.sampleActivity.ecg;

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
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.artem.aretmecgsample.R;
import com.artem.artemecgdevice.ArtemDeviceHelper;
import com.artem.artemecgdevice.helper.ecg.ArtemEcgUpdates;
import com.artem.artemecgdevice.helper.ecg.ArtemUsbDeviceUpdates;
import com.artem.artemecgdevice.helper.ecg.GraphHelper;
import com.artem.artemecgdevice.helper.enumeration.ArtemUsbDeviceStatus;
import com.artem.artemecgdevice.helper.enumeration.ConnectionStatus;
import com.artem.artemecgdevice.helper.interpretation_optimized.InterpretationResult;
import com.artem.artemecgdevice.helper.visualiser.ArtemECGVisualiser;
import com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserUpdates;
import com.artem.artemecgdevice.helper.visualiser.ViewTypeVisualiser;
import com.davemorrissey.labs.subscaleview.ImageSource;
import com.davemorrissey.labs.subscaleview.SubsamplingScaleImageView;

import org.json.JSONArray;
import org.json.JSONException;

public class UsbEcgActivity extends AppCompatActivity implements ArtemEcgUpdates, ArtemUsbDeviceUpdates, ArtemVisualiserUpdates {
    private Animation startAnimation;
    private String imageBase64Graph, rawEcgData;
    private InterpretationResult interpretationResult;
    private LinearLayout llEcgDeviceTestView, llEcgDeviceTestResultView;
    private SubsamplingScaleImageView ivEcgGraph, ivEcgStrip;
    private Button btnEcgTestProcessRetry;
    private TextView tvEcgDeviceMeasurements;
    private Button btnStartEcgDevice, btnGenerateEcgGraph, btnGenerateEcgStrip;
    private TextView tvEcgDeviceConnectionInformation;
    private long mLastClickTime = 0;
    private ArtemECGVisualiser ecgVisualiser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sample_ecg);
        init();
        initECGVisualiserAndCallBacks();
        setUpClickListeners();
    }

    private void setUpClickListeners() {
        btnGenerateEcgStrip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ArtemDeviceHelper.getInstance().getEcgUsb().startGeneratingEcgStrip(rawEcgData, "\n");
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
                ArtemDeviceHelper.getInstance().getEcgUsb().startCollectingDataWithVisualiser();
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
                    ArtemDeviceHelper.getInstance().getEcgUsb().startDevice();
                } else {
                    ArtemDeviceHelper.getInstance().getEcgUsb().stopDevice();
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


    private void initECGVisualiserAndCallBacks() {
        ecgVisualiser = findViewById(R.id.Visualiser);
        /**
         * we can set callbacks individual as well
         *  ArtemUsbEcgDeviceHelper.getInstance().setArtemEcgUpdatesCallback(this);
         *  ArtemUsbEcgDeviceHelper.getInstance().setArtemUsbDeviceUpdatesCallback(this);
         *  ArtemUsbEcgDeviceHelper.getInstance().setArtemVisualiserUpdatesCallback(this);
         * */
        ArtemDeviceHelper.getInstance().getEcgUsb().setArtemEcgVisualiser(ecgVisualiser, this, this, this);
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
        ArtemDeviceHelper.getInstance().getEcgUsb().stopDevice();
        this.interpretationResult = interpretationResult;
    }

    @Override
    public void onNewPlottingDataAvailable(String newPlottingData) {
    }

    @Override
    public void onGenerateEcgDataAvailable(String newPlottingData) {

    }

    private void _showEcgGraph(InterpretationResult interpretationResult, String imageBase64) {
        ivEcgGraph.setImage(ImageSource.bitmap(GraphHelper.convertBase64ToBitmap(imageBase64, Bitmap.CompressFormat.JPEG)));
        tvEcgDeviceMeasurements.setText("Measurement : \n" + getMeasurementValue(interpretationResult.jsonString()));
        llEcgDeviceTestResultView.setVisibility(View.VISIBLE);
        llEcgDeviceTestView.setVisibility(View.GONE);

    }
    private StringBuilder getMeasurementValue(String values) {
        StringBuilder measurements = new StringBuilder();
        try {
            JSONArray jsonArray = new JSONArray(values);
            for (int i = 0; i < jsonArray.length(); i++) {
                measurements.append(jsonArray.getJSONObject(i).get("name")+" - "+jsonArray.getJSONObject(i).get("value")+" ("+jsonArray.getJSONObject(i).get("uom")+")\n");
            }
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        return measurements;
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

            case SERIAL_PORT_UNKNOWN:
                _unKnownUsbAttached();
                break;

            default:
        }
    }


    private void _unKnownUsbAttached() {
        Toast.makeText(getApplicationContext(), "", Toast.LENGTH_LONG).show();
    }

    @Override
    public void onPlottingWebpageLoadComplete() {
        btnStartEcgDevice.setText("Start Capture ECG");
        btnStartEcgDevice.setTextColor(Color.parseColor("#254D99"));
        btnGenerateEcgGraph.setTextColor(Color.parseColor("#254D99"));
        _setCaptureECGView(ArtemDeviceHelper.getInstance().getEcgUsb().getUsbConnectionStatus());

    }

    private void _setCaptureECGView(ConnectionStatus status) {
        switch (status) {
            case CONNECTED:
                if (ArtemDeviceHelper.getInstance().getEcgUsb().isSerialPortConnected()) {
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

}