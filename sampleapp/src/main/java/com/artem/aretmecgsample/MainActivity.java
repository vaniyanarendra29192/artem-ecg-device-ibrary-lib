package com.artem.aretmecgsample;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Base64;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.artem.artemecgdevice.ArtemUsbEcgDeviceHelper;
import com.artem.artemecgdevice.helper.ecg.ArtemEcgUpdates;
import com.artem.artemecgdevice.helper.interpretation.InterpretationResult;
import com.artem.artemecgdevice.helper.usbmanager.ArtemUsbDeviceStatus;
import com.artem.artemecgdevice.helper.usbmanager.ArtemUsbDeviceUpdates;
import com.artem.artemecgdevice.helper.visualiser.ArtemECGVisualiser;
import com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserUpdates;
import com.davemorrissey.labs.subscaleview.ImageSource;
import com.davemorrissey.labs.subscaleview.SubsamplingScaleImageView;

public class MainActivity extends AppCompatActivity implements ArtemEcgUpdates, ArtemUsbDeviceUpdates, ArtemVisualiserUpdates {
    Animation startAnimation;
    String imageBase64,rawEcgData;
    LinearLayout llTest, llResult;
    SubsamplingScaleImageView ivEcgGraph;
    Button btnRetry;
    TextView tvMeasurement;
    private Button btn_connect, btn_start, btn_transmit,btnGenerateEcgStrip;
    private long mLastClickTime = 0;
    private ArtemECGVisualiser artemECGVisualiser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        init();
        clearAll();
        initArtemECGVisualiser();
        setUpClickListeners();
    }

    private void setUpClickListeners() {
        btnGenerateEcgStrip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ArtemUsbEcgDeviceHelper.getInstance().startGeneratingEcgStrip(rawEcgData,"\n");
            }
        });
        btn_transmit.setOnClickListener(new View.OnClickListener() {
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
                btn_start.setEnabled(false);
                btn_transmit.setEnabled(false);
                btn_start.setTextColor(Color.parseColor("#9E9E9E"));
                btn_transmit.setTextColor(Color.parseColor("#9E9E9E"));
                btn_transmit.clearAnimation();
                System.gc();
            }
        });

        btn_start.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (btn_start.getText().toString().trim().equalsIgnoreCase("Start Capture ECG")) {
                    ArtemUsbEcgDeviceHelper.getInstance().startDevice();
                } else {
                    ArtemUsbEcgDeviceHelper.getInstance().stopDevice();
                }
            }
        });

        btnRetry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                resetView();
            }
        });


    }

    private void resetView() {
        ArtemUsbEcgDeviceHelper.getInstance().reset();
        llTest.setVisibility(View.VISIBLE);
        llResult.setVisibility(View.GONE);
    }

    private void init() {
        ArtemUsbEcgDeviceHelper.getInstance().setArtemEcgUpdatesCallback(this);
        ArtemUsbEcgDeviceHelper.getInstance().setArtemUsbDeviceUpdatesCallback(this);
        ArtemUsbEcgDeviceHelper.getInstance().setArtemVisualiserUpdatesCallback(this);
        btn_start = (Button) findViewById(R.id.btn_start);
        btn_connect = (Button) findViewById(R.id.btn_connect_usb);
        btnGenerateEcgStrip = (Button) findViewById(R.id.generateEcgStrip);
        btn_start.setVisibility(View.GONE);
        btn_transmit = (Button) findViewById(R.id.btn_transmit_usb);
        btn_transmit.setVisibility(View.GONE);
        startAnimation = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.blinking_animation);
        llTest = (LinearLayout) findViewById(R.id.llTest);
        llResult = (LinearLayout) findViewById(R.id.llResult);
        llTest.setVisibility(View.VISIBLE);
        llResult.setVisibility(View.GONE);
        ivEcgGraph = (SubsamplingScaleImageView) findViewById(R.id.EcgGraphIV);
        btnRetry = (Button) findViewById(R.id.EcgGraphBtnRetry);
        tvMeasurement = (TextView) findViewById(R.id.tvMeasurement);
    }

    private void clearAll() {
        ArtemUsbEcgDeviceHelper.getInstance().reset();
    }

    private void initArtemECGVisualiser() {
        artemECGVisualiser = findViewById(R.id.artemECGVisualiser);
        ArtemUsbEcgDeviceHelper.getInstance().setArtemEcgVisualiser(artemECGVisualiser);
    }

    private void _onSerialPortClosed() {
        btn_start.setText("Start Capture ECG");
        btn_start.startAnimation(startAnimation);
        btn_transmit.clearAnimation();
        btn_transmit.setEnabled(false);

    }

    private void _onSerialPortConnected() {
        btn_start.setText("Stop Capture ECG");
        btn_transmit.setEnabled(true);
        btn_start.clearAnimation();
        btn_transmit.startAnimation(startAnimation);
    }

    private void _onUsbAttached() {
        btn_connect.setVisibility(View.GONE);
        btn_start.setText("Start Capture ECG");
        btn_start.setVisibility(View.VISIBLE);
        btn_transmit.setEnabled(false);
        btn_start.startAnimation(startAnimation);
        btn_transmit.clearAnimation();
        btn_transmit.setVisibility(View.VISIBLE);
        btn_start.setVisibility(View.VISIBLE);
    }

    private void _onDeviceDetached() {
        btn_connect.setText("Please reconnect device to capture ECG");
        btn_connect.setVisibility(View.VISIBLE);
        btn_start.setVisibility(View.GONE);
        btn_transmit.setVisibility(View.GONE);
        btn_transmit.clearAnimation();
        btn_start.clearAnimation();
    }


    @Override
    public void onEcgGraphGenerated(String base64PngImage, String base64GraphImage) {
        imageBase64 = base64GraphImage;
        ArtemUsbEcgDeviceHelper.getInstance().startMeasurementCalculation();
    }

    @Override
    public void onEcgStripGraphGenerated(String base64PngImage, String base64StripGraphImage) {
        imageBase64 = base64StripGraphImage;
    }

    @Override
    public void onRecordedRawEcgData(String rawEcgData) {
        this.rawEcgData=rawEcgData;
    }

    @Override
    public void onMeasurementData(InterpretationResult interpretationResult) {

        _showEcgGraph(interpretationResult, imageBase64);

    }

    private void _showEcgGraph(InterpretationResult interpretationResult, String imageBase64) {

        byte[] decodedString = Base64.decode(imageBase64, Base64.DEFAULT);
        Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
        ivEcgGraph.setImage(ImageSource.bitmap(decodedByte));
        String measurements = interpretationResult.jsonString().replaceAll(",", ",\n")
                .replaceAll("\\{", "")
                .replaceAll("\\}", "")
                .replaceAll("\"", "")
                .replaceAll(",", "")
                .replaceAll(":", " : ");
        tvMeasurement.setText("Measurement : \n" + measurements);
        llResult.setVisibility(View.VISIBLE);
        llTest.setVisibility(View.GONE);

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
        btn_start.setText("Start Capture ECG");
        btn_transmit.setText("Generate ECG");
        btn_start.setVisibility(View.VISIBLE);
        btn_connect.setText("Device Connected");
        btn_connect.setVisibility(View.GONE);
        btn_start.setEnabled(true);
        btn_transmit.setVisibility(View.VISIBLE);
        btn_transmit.setEnabled(false);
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