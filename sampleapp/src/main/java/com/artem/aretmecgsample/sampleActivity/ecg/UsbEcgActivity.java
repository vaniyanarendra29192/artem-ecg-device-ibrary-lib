package com.artem.aretmecgsample.sampleActivity.ecg;

import static android.content.ContentValues.TAG;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.util.Log;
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
import com.artem.artemecgdevice.helper.ecg.ArtemUsbDeviceUpdates;
import com.artem.artemecgdevice.helper.ecg.GraphHelper;
import com.artem.artemecgdevice.helper.enumeration.ArtemUsbDeviceStatus;
import com.artem.artemecgdevice.helper.enumeration.ConnectionStatus;
import com.artem.artemecgdevice.helper.interpretation.InterpretationResult;
import com.artem.artemecgdevice.helper.visualiser.ArtemECGVisualiser;
import com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserUpdates;
import com.artem.artemecgdevice.helper.visualiser.ViewTypeVisualiser;
import com.davemorrissey.labs.subscaleview.ImageSource;
import com.davemorrissey.labs.subscaleview.SubsamplingScaleImageView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;

public class UsbEcgActivity extends AppCompatActivity implements ArtemEcgUpdates, ArtemUsbDeviceUpdates, ArtemVisualiserUpdates {
    private File fileFilterData, fileRawData,fileECGGraph;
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
    private Button btnShareRawFile,btnShareFilterFile,btnShareGraph;

    public Boolean writeRawData(String fname, String fcontent) {

        try {
            //String fpath =dir.getDirpath()+ File.separator  + fname + ".txt";
            FileStorageHelper fileStorageHelper = new FileStorageHelper();

            fileRawData = new File(fileStorageHelper.getPath() + fname + ".txt");
            fileStorageHelper.createFile(fname + ".txt");

            FileOutputStream fOut = new FileOutputStream(fileRawData, true);
            OutputStreamWriter myOutWriter = new OutputStreamWriter(fOut);
            myOutWriter.append(fcontent);
            myOutWriter.close();
            fOut.close();

            return true;

        } catch (IOException e) {
            Log.d("error ::: ", String.valueOf(e));
            e.printStackTrace();
            return false;
        }

    }

    public void saveEcgGraph( String imageBase64) {
        Bitmap icon = GraphHelper.convertBase64ToBitmap(imageBase64, Bitmap.CompressFormat.JPEG);
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("image/jpeg");
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        icon.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        FileStorageHelper fileStorageHelper = new FileStorageHelper();
        String filename="Graph_" + interpretationResult.hr+"_Heart_Rate.jpg";
        fileStorageHelper.createFile(filename);
        fileECGGraph = new File(fileStorageHelper.getPath()+filename);
        try {
            fileECGGraph.createNewFile();
            FileOutputStream fo = new FileOutputStream(fileECGGraph);
          //  icon.compress(Bitmap.CompressFormat.JPEG, 100, fo);
            fo.write(bytes.toByteArray());
            fo.close();
        } catch (IOException e) {
            e.printStackTrace();
        }



    }

    public Boolean writeFilterData(String fname, String fcontent) {

        try {
            //String fpath =dir.getDirpath()+ File.separator  + fname + ".txt";
            FileStorageHelper fileStorageHelper = new FileStorageHelper();
            fileStorageHelper.createFile(fname + ".txt");
            fileFilterData = new File(fileStorageHelper.getPath() + fname + ".txt");

            FileOutputStream fOut = new FileOutputStream(fileFilterData, true);
            OutputStreamWriter myOutWriter = new OutputStreamWriter(fOut);
            myOutWriter.append(fcontent);
            myOutWriter.close();
            fOut.close();

            return true;

        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

    }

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

        btnShareRawFile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                share_file(fileRawData);
            }
        });

        btnShareFilterFile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                share_file(fileFilterData);
            }
        });

        btnShareGraph.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                saveEcgGraph(imageBase64Graph);
                share_Graph(fileECGGraph);
            }
        });
    }

    private void resetView() {
        ecgVisualiser.changeView(ViewTypeVisualiser.livePlotting);
        llEcgDeviceTestView.setVisibility(View.VISIBLE);
        llEcgDeviceTestResultView.setVisibility(View.GONE);
        ivEcgStrip.recycle();
    }


    private void share_file(File file) {

        Intent share = new Intent();
        Uri apkURI = FileProvider.getUriForFile(UsbEcgActivity.this, UsbEcgActivity.this.getApplicationContext().getPackageName() + ".provider", file);
        share.setDataAndType(apkURI, "text/plain");
        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        share.setAction(Intent.ACTION_SEND);
        share.putExtra(Intent.EXTRA_STREAM, apkURI);
        Intent intent = Intent.createChooser(share, "Share Report");
        startActivity(intent);
    }


    private void share_Graph(File file) {

        Intent share = new Intent();
        Uri apkURI = FileProvider.getUriForFile(UsbEcgActivity.this, UsbEcgActivity.this.getApplicationContext().getPackageName() + ".provider", file);
        share.setDataAndType(apkURI, "application/image");
        share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        share.setAction(Intent.ACTION_SEND);
        share.putExtra(Intent.EXTRA_STREAM, apkURI);
        Intent intent = Intent.createChooser(share, "Share Report");
        startActivity(intent);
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
        btnShareRawFile = (Button) findViewById(R.id.btn_share_raw_file);
        btnShareFilterFile = (Button) findViewById(R.id.btn_share_filter_file);
        btnShareGraph = (Button) findViewById(R.id.btn_share_graph);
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
    public void onDeviceRawEcgData(String rawEcgData) {
        Log.d("rawEcgData ", rawEcgData);
        boolean bool = writeRawData("Heart_Rate_" + interpretationResult.hr + "_DeviceRawData_", rawEcgData);
        if (bool) {
            Toast.makeText(getApplicationContext(), "File Raw Data Successfully", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(getApplicationContext(), "File Save Fail", Toast.LENGTH_LONG).show();
        }

        bool = writeFilterData("Heart_Rate_" + interpretationResult.hr + "_FilterData_", this.rawEcgData);
        if (bool) {
            Toast.makeText(getApplicationContext(), "File Filter Data Successfully", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(getApplicationContext(), "File Save Fail", Toast.LENGTH_LONG).show();
        }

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