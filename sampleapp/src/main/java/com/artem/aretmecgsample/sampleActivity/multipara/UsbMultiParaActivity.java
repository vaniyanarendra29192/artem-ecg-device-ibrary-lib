package com.artem.aretmecgsample.sampleActivity.multipara;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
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
import androidx.core.content.FileProvider;

import com.artem.aretmecgsample.FileStorageHelper;
import com.artem.aretmecgsample.R;
import com.artem.artemecgdevice.ArtemDeviceHelper;
import com.artem.artemecgdevice.helper.ecg.ArtemEcgUpdates;
import com.artem.artemecgdevice.helper.ecg.ArtemMultiParaUpdates;
import com.artem.artemecgdevice.helper.ecg.ArtemUsbDeviceUpdates;
import com.artem.artemecgdevice.helper.ecg.GraphHelper;
import com.artem.artemecgdevice.helper.enumeration.ArtemUsbDeviceStatus;
import com.artem.artemecgdevice.helper.enumeration.ConnectionStatus;
import com.artem.artemecgdevice.helper.enumeration.DeviceType;
import com.artem.artemecgdevice.helper.enumeration.MultiParaAcknowledgement;
import com.artem.artemecgdevice.helper.enumeration.MultiParaCommand;
import com.artem.artemecgdevice.helper.interpretation.InterpretationResult;
import com.artem.artemecgdevice.helper.visualiser.ArtemECGVisualiser;
import com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserUpdates;
import com.artem.artemecgdevice.helper.visualiser.ViewTypeVisualiser;
import com.davemorrissey.labs.subscaleview.ImageSource;
import com.davemorrissey.labs.subscaleview.SubsamplingScaleImageView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.text.DecimalFormat;

public class UsbMultiParaActivity extends AppCompatActivity implements ArtemEcgUpdates, ArtemUsbDeviceUpdates, ArtemVisualiserUpdates, ArtemMultiParaUpdates {
    TextView tvAllAcknowledgement, tvBatteryAcknowledgement;
    Button btnStopMultiPara, btnStopBp, btnGetBatteryLevel, btnAllAcknowledgementClear, btnBatteryAcknowledgementClear;
    private Animation startAnimation;
    private String imageBase64Graph, rawEcgData;
    private InterpretationResult interpretationResult;
    private LinearLayout llEcgDeviceTestView, llEcgDeviceTestResultView, llMultiParaVitalView;
    private SubsamplingScaleImageView ivEcgGraph, ivEcgStrip;
    private Button btnEcgTestProcessRetry;
    private TextView tvEcgDeviceMeasurements;
    private Button btnStartEcgDevice, btnGenerateEcgGraph, btnGenerateEcgStrip, btnSPO2, btnBloodPressure, btnTemperature;
    private TextView tvEcgDeviceConnectionInformation, tvSpo2, tvPulse, tvSystolic, tvDiastolic, tvTemperature;
    private long mLastClickTime = 0;
    private ArtemECGVisualiser ecgVisualiser;

    /**
     * Save File Code
     */
    private StringBuilder encodedRawDataBuilder = new StringBuilder();
    private StringBuilder decodedRawDataBuilder = new StringBuilder();
    private Button btnStartRecording, btnStopRecording;
    private Button btnShareEncodedFile, btnShareDecodedFile;
    private boolean isRecordingStart;
    private File saveFileDecoded;
    private File saveFileEncoded;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sample_multipara);
        init();
        initECGVisualiserAndCallBacks();
        setUpClickListeners();
    }

    private void setUpClickListeners() {
        btnGenerateEcgStrip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ArtemDeviceHelper.getInstance().getMultiParaUsb().startGeneratingEcgStrip(rawEcgData, "\n");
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
                ArtemDeviceHelper.getInstance().getMultiParaUsb().startCollectingDataWithVisualiser();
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
                    ArtemDeviceHelper.getInstance().getMultiParaUsb().sendMultiParaCommand(MultiParaCommand.startMultiPara);
                } else {
                    ArtemDeviceHelper.getInstance().getMultiParaUsb().sendMultiParaCommand(MultiParaCommand.stopMultiPara);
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
                ArtemDeviceHelper.getInstance().getMultiParaUsb().sendMultiParaCommand(MultiParaCommand.startTemperature);
            }
        });

        btnBloodPressure.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArtemDeviceHelper.getInstance().getMultiParaUsb().sendMultiParaCommand(MultiParaCommand.startBloodPressure);
            }
        });

        btnSPO2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArtemDeviceHelper.getInstance().getMultiParaUsb().sendMultiParaCommand(MultiParaCommand.startSpo2Heart);
            }
        });

        btnStopMultiPara.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArtemDeviceHelper.getInstance().getMultiParaUsb().sendMultiParaCommand(MultiParaCommand.stopMultiPara);
            }
        });

        btnStopBp.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArtemDeviceHelper.getInstance().getMultiParaUsb().sendMultiParaCommand(MultiParaCommand.stopBloodPressure);
            }
        });

        btnGetBatteryLevel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ArtemDeviceHelper.getInstance().getMultiParaUsb().sendMultiParaCommand(MultiParaCommand.getBatteryLevel);
            }
        });
        btnAllAcknowledgementClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvAllAcknowledgement.setText("Acknowledgement Receive Here");
            }
        });

        btnBatteryAcknowledgementClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvBatteryAcknowledgement.setText("Acknowledgement Receive Here");
            }
        });
        btnStartRecording.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isRecordingStart = true;
                Toast.makeText(getApplicationContext(), "Start File Recording...", Toast.LENGTH_SHORT).show();
            }
        });
        btnStopRecording.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                isRecordingStart = false;
                Toast.makeText(getApplicationContext(), "Stop File Recording...", Toast.LENGTH_SHORT).show();
                boolean isFileSaved = saveDeviceRawEcgDataToTextFile(encodedRawDataBuilder.toString());
                if (isFileSaved) {
                    encodedRawDataBuilder.setLength(0);

                    Toast.makeText(getApplicationContext(), "Encoded File Save SuccessFully", Toast.LENGTH_SHORT).show();
                }

                isFileSaved = saveDeviceRawEcgDataToTextFileEncoded(decodedRawDataBuilder.toString());
                if (isFileSaved) {
                    decodedRawDataBuilder.setLength(0);

                    Toast.makeText(getApplicationContext(), "Decoded File Save SuccessFully", Toast.LENGTH_SHORT).show();
                }
            }
        });
        btnShareDecodedFile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (saveFileDecoded != null) {
                    shareFile(saveFileDecoded);
                } else {
                    Toast.makeText(getApplicationContext(), "Decoded File Not Found", Toast.LENGTH_SHORT).show();
                }
            }
        });
        btnShareEncodedFile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (saveFileEncoded != null) {
                    shareFile(saveFileEncoded);
                } else {
                    Toast.makeText(getApplicationContext(), "Encoded File Not Found", Toast.LENGTH_SHORT).show();
                }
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
        tvAllAcknowledgement = (TextView) findViewById(R.id.tvAcknowledgementMsg);
        tvBatteryAcknowledgement = (TextView) findViewById(R.id.tvAcknowledgementMsgBettery);
        btnStopMultiPara = (Button) findViewById(R.id.btnStopMultiPara);
        btnStopBp = (Button) findViewById(R.id.btnStopBp);
        btnGetBatteryLevel = (Button) findViewById(R.id.btnGetBetteryLevel);
        btnAllAcknowledgementClear = (Button) findViewById(R.id.btnAcknowledgementClear);
        btnBatteryAcknowledgementClear = (Button) findViewById(R.id.btnAcknowledgementClearBettery);
        btnStartRecording = (Button) findViewById(R.id.btnStartRecording);
        btnStopRecording = (Button) findViewById(R.id.btnStopRecording);
        btnShareEncodedFile = (Button) findViewById(R.id.btnShareEncodedFile);
        btnShareDecodedFile = (Button) findViewById(R.id.btnShareDecodedFile);
    }

    private void initECGVisualiserAndCallBacks() {
        ecgVisualiser = findViewById(R.id.Visualiser);
        /**
         * we can set callbacks individual as well
         *  ArtemUsbEcgDeviceHelper.getInstance().setArtemEcgUpdatesCallback(this);
         *  ArtemUsbEcgDeviceHelper.getInstance().setArtemUsbDeviceUpdatesCallback(this);
         *  ArtemUsbEcgDeviceHelper.getInstance().setArtemVisualiserUpdatesCallback(this);
         * */
        ArtemDeviceHelper.getInstance().getMultiParaUsb().setArtemEcgVisualiser(ecgVisualiser, this, this, this);
        ArtemDeviceHelper.getInstance().getMultiParaUsb().setArtemMultiParaUpdatesCallback(this);
    }

    private void _onSerialPortClosed() {
        btnStartEcgDevice.setText("Start Capture ECG");
        btnStartEcgDevice.startAnimation(startAnimation);
        btnGenerateEcgGraph.clearAnimation();
        btnGenerateEcgGraph.setEnabled(false);

    }

    private void _onSerialPortConnected() {
        tvEcgDeviceConnectionInformation.setVisibility(View.GONE);
        btnStartEcgDevice.setText("Stop Capture ECG");
        btnGenerateEcgGraph.setEnabled(true);
        btnStartEcgDevice.clearAnimation();
        btnGenerateEcgGraph.startAnimation(startAnimation);
        btnStartEcgDevice.setVisibility(View.VISIBLE);
        btnGenerateEcgGraph.setVisibility(View.VISIBLE);
        llMultiParaVitalView.setVisibility(View.VISIBLE);
        if (ArtemDeviceHelper.getInstance().getMultiParaUsb().getDeviceType() == DeviceType.MULTIPARA) {
            ArtemDeviceHelper.getInstance().getMultiParaUsb().sendMultiParaCommand(MultiParaCommand.startMultiPara);
            llMultiParaVitalView.setVisibility(View.VISIBLE);
        } else if (ArtemDeviceHelper.getInstance().getMultiParaUsb().getDeviceType() == DeviceType.ECG) {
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
    public void onNewMultiParaDecodedRawData(String rawData) {
        if (isRecordingStart) {
            encodedRawDataBuilder.append(rawData);
        }

    }

    @Override
    public void onNewMultiParaEncodedRawData(String rawData) {
        if (isRecordingStart) {
            decodedRawDataBuilder.append(rawData);
        }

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
        _setCaptureECGView(ArtemDeviceHelper.getInstance().getMultiParaUsb().getUsbConnectionStatus());

    }

    private void _setCaptureECGView(ConnectionStatus status) {
        switch (status) {
            case CONNECTED:
                if (ArtemDeviceHelper.getInstance().getMultiParaUsb().isSerialPortConnected()) {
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


    @Override
    public void onAcknowledgementData(MultiParaAcknowledgement acknowledgement) {
        _identifyCommandPassAcknowledgement(acknowledgement);
    }


    private void _identifyCommandPassAcknowledgement(MultiParaAcknowledgement acknowledgement) {
        switch (acknowledgement) {
            case startMultiParaSuccessful:
                this.tvAllAcknowledgement.setText(acknowledgement.getCommandUsb());
                btnStartEcgDevice.setText("Start Capture ECG");
                btnStartEcgDevice.setVisibility(View.VISIBLE);
                btnGenerateEcgGraph.setEnabled(false);
                btnStartEcgDevice.setEnabled(true);
                btnStartEcgDevice.startAnimation(startAnimation);
                btnGenerateEcgGraph.clearAnimation();
                return;
            case stopMultiParaSuccessful:
                this.tvAllAcknowledgement.setText(acknowledgement.getCommandUsb());
                btnStartEcgDevice.setText("Start Capture ECG");
                btnStartEcgDevice.setVisibility(View.VISIBLE);
                btnGenerateEcgGraph.setEnabled(false);
                btnStartEcgDevice.setEnabled(true);
                btnStartEcgDevice.startAnimation(startAnimation);
                btnGenerateEcgGraph.clearAnimation();
                return;
            case startSpo2Successful:
                this.tvAllAcknowledgement.setText(acknowledgement.getCommandUsb());
                return;
            case startTemperatureSuccessful:
                this.tvAllAcknowledgement.setText(acknowledgement.getCommandUsb());
                return;
            case startBloodPressureSuccessful:
                this.tvAllAcknowledgement.setText(acknowledgement.getCommandUsb());
                return;
            case stopBloodPressureSuccessful:
                this.tvAllAcknowledgement.setText(acknowledgement.getCommandUsb());
                return;
            case getBatteryLevelZero:
                this.tvBatteryAcknowledgement.setText(acknowledgement.getCommandUsb());
                return;
            case getBatteryLevelOne:
                this.tvBatteryAcknowledgement.setText(acknowledgement.getCommandUsb());
                return;
            case getBatteryLevelTwo:
                this.tvBatteryAcknowledgement.setText(acknowledgement.getCommandUsb());
                return;
            case getBatteryLevelThree:
                this.tvBatteryAcknowledgement.setText(acknowledgement.getCommandUsb());
                return;
            case getBatteryLevelFour:
                this.tvBatteryAcknowledgement.setText(acknowledgement.getCommandUsb());
                return;
            case getBatteryLevelFive:
                this.tvBatteryAcknowledgement.setText(acknowledgement.getCommandUsb());
                return;

            default:
        }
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

    private boolean saveDeviceRawEcgDataToTextFile(String rawEcgData) {

        try {
            FileStorageHelper _fileStorageHelper = new FileStorageHelper();
            _fileStorageHelper.createDirectory();
            saveFileDecoded = new File(_fileStorageHelper.getPath(), "Decoded_" + System.currentTimeMillis() + ".txt");
            if (!saveFileDecoded.exists()) {
                saveFileDecoded.createNewFile();
            }
            FileOutputStream fOut = new FileOutputStream(saveFileDecoded, true);
            OutputStreamWriter myOutWriter = new OutputStreamWriter(fOut);
            myOutWriter.append(rawEcgData);
            myOutWriter.close();
            fOut.close();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean saveDeviceRawEcgDataToTextFileEncoded(String rawEcgData) {

        try {
            FileStorageHelper _fileStorageHelper = new FileStorageHelper();
            _fileStorageHelper.createDirectory();
            saveFileEncoded = new File(_fileStorageHelper.getPath(), "Encoded_" + System.currentTimeMillis() + ".txt");
            if (!saveFileEncoded.exists()) {
                saveFileEncoded.createNewFile();
            }
            FileOutputStream fOut = new FileOutputStream(saveFileEncoded, true);
            OutputStreamWriter myOutWriter = new OutputStreamWriter(fOut);
            myOutWriter.append(rawEcgData);
            myOutWriter.close();
            fOut.close();
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private void shareFile(File file) {
        Intent share = new Intent();
        Uri apkURI = FileProvider.getUriForFile(UsbMultiParaActivity.this, UsbMultiParaActivity.this.getApplicationContext().getPackageName() + ".provider", file);
        share.setDataAndType(apkURI, "application/text");
        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        share.setAction(Intent.ACTION_SEND);
        share.putExtra(Intent.EXTRA_STREAM, apkURI);
        Intent intent = Intent.createChooser(share, "Share Report");
        startActivity(intent);
    }
}