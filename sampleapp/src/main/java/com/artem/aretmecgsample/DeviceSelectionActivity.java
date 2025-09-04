package com.artem.aretmecgsample;

import static android.Manifest.permission.BLUETOOTH_CONNECT;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.artem.aretmecgsample.databinding.ActivityDeviceSelectionBinding;
import com.artem.aretmecgsample.sampleActivity.ecg.AlgoType;
import com.artem.aretmecgsample.sampleActivity.ecg.BluetoothEcgActivity;
import com.artem.aretmecgsample.sampleActivity.ecg.HeartRate;
import com.artem.aretmecgsample.sampleActivity.ecg.UsbEcgActivity;
import com.artem.aretmecgsample.sampleActivity.multipara.BluetoothMultiParaActivity;
import com.artem.aretmecgsample.sampleActivity.multipara.UsbMultiParaActivity;
import com.artem.artemecgdevice.ArtemDeviceHelper;
import com.artem.artemecgdevice.helper.bluetoothUtils.BluetoothConnectionCallBack;
import com.artem.artemecgdevice.helper.bluetoothUtils.BluetoothConnectionError;
import com.artem.artemecgdevice.helper.ecg.RawECGDataParser;
import com.artem.artemecgdevice.helper.ecg.StringUtils;
import com.artem.artemecgdevice.helper.ecg.filter.FilterHelper;
import com.artem.artemecgdevice.helper.ecg.samplemodels.ArtemEcgDeviceSample;
import com.artem.artemecgdevice.helper.enumeration.ConnectionStatus;
import com.artem.artemecgdevice.helper.interpretation_unoptimized.EcgsLeadDataOld;
import com.artem.artemecgdevice.helper.interpretation_unoptimized.InterpretationResultOld;
import com.artem.artemecgdevice.helper.interpretation_unoptimized.QRSUnOptimized;


import com.artem.artemecgdevice.helper.interpretation_optimized.EcgsLeadData;
import com.artem.artemecgdevice.helper.interpretation_optimized.InterpretationResult;
import com.artem.artemecgdevice.helper.interpretation_optimized.QRS;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class DeviceSelectionActivity extends AppCompatActivity implements BluetoothConnectionCallBack {
    ActivityDeviceSelectionBinding binding;
    String device = "";
    private ProgressDialog ringProgressDialog;
    private LinkedList<ArtemEcgDeviceSample> _rawEcgSamples;
    private List<double[]> _efWithoutScaleList;
    HeartRate heartRate = HeartRate.HEART_RATE_30;

    @RequiresApi(api = Build.VERSION_CODES.S)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDeviceSelectionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setLibraryVersionName();
        binding.rb30Hr.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    heartRate = HeartRate.HEART_RATE_30;
                    binding.rb30Hr.setChecked(true);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb105Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);
                } else {
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);
                }
            }
        });
        binding.rb45Hr.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    heartRate = HeartRate.HEART_RATE_45;
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(true);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb105Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);

                } else {
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);
                }
            }
        });
        binding.rb60Hr.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    heartRate = HeartRate.HEART_RATE_60;
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(true);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb105Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);

                } else {
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);
                }
            }
        });

        binding.rb75Hr.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    heartRate = HeartRate.HEART_RATE_75;
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(true);
                    binding.rb90Hr.setChecked(false);
                    binding.rb105Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);
                } else {
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);
                }
            }
        });

        binding.rb90Hr.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    heartRate = HeartRate.HEART_RATE_90;
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(true);
                    binding.rb105Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);
                } else {
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);
                }
            }
        });

        binding.rb105Hr.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    heartRate = HeartRate.HEART_RATE_105;
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb105Hr.setChecked(true);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);
                } else {
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);
                }
            }
        });
        binding.rb120Hr.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    heartRate = HeartRate.HEART_RATE_120;
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb105Hr.setChecked(false);
                    binding.rb120Hr.setChecked(true);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);
                } else {
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);
                }
            }
        });
        binding.rb135Hr.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    heartRate = HeartRate.HEART_RATE_135;
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb105Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(true);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);
                } else {
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);
                }
            }
        });

        binding.rb150Hr.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    heartRate = HeartRate.HEART_RATE_150;
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb105Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(true);
                    binding.rb180Hr.setChecked(false);
                } else {
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);
                }
            }
        });

        binding.rb180Hr.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean isChecked) {
                if (isChecked) {
                    heartRate = HeartRate.HEART_RATE_180;
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb105Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(true);
                } else {
                    binding.rb30Hr.setChecked(false);
                    binding.rb45Hr.setChecked(false);
                    binding.rb60Hr.setChecked(false);
                    binding.rb75Hr.setChecked(false);
                    binding.rb90Hr.setChecked(false);
                    binding.rb120Hr.setChecked(false);
                    binding.rb135Hr.setChecked(false);
                    binding.rb150Hr.setChecked(false);
                    binding.rb180Hr.setChecked(false);
                }
            }
        });


        binding.btnEcgUsb.setOnClickListener(view -> {
            Intent in = new Intent(DeviceSelectionActivity.this, UsbEcgActivity.class);
            startActivity(in);
        });
        binding.btnMultiParaUsb.setOnClickListener(view -> {
            ArtemDeviceHelper.getInstance().getMultiParaUsb();
            Intent in = new Intent(DeviceSelectionActivity.this, UsbMultiParaActivity.class);
            startActivity(in);
        });
        binding.btnEcgBluetooth.setOnClickListener(view -> {
            ArtemDeviceHelper.getInstance().getEcgBluetooth().setArtemBluetoothDeviceUpdatesCallback(this);
            device = "ECG";
            Log.d("Connection Status : ", ArtemDeviceHelper.getInstance().getEcgBluetooth().getConnectionStatus() + "");
            if (ArtemDeviceHelper.getInstance().getEcgBluetooth().getConnectionStatus() == ConnectionStatus.CONNECTED) {
                Intent in = new Intent(DeviceSelectionActivity.this, BluetoothEcgActivity.class);
                startActivity(in);
            } else {
                showdialogue("Connecting...");
                ArtemDeviceHelper.getInstance().getEcgBluetooth().connectDevice();
            }
        });
        binding.btnMultiParaBluetooth.setOnClickListener(view -> {

            if (ContextCompat.checkSelfPermission(DeviceSelectionActivity.this, BLUETOOTH_CONNECT) == PackageManager.PERMISSION_DENIED) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    ActivityCompat.requestPermissions(DeviceSelectionActivity.this, new String[]{BLUETOOTH_CONNECT}, 2);
                    return;
                }
            } else {
                ArtemDeviceHelper.getInstance().getMultiParaBluetooth();
                ArtemDeviceHelper.getInstance().getMultiParaBluetooth().setArtemBluetoothDeviceUpdatesCallback(this);
                device = "MP";
                Log.d("Connection Status : ", ArtemDeviceHelper.getInstance().getMultiParaBluetooth().getConnectionStatus() + "");
                if (ArtemDeviceHelper.getInstance().getMultiParaBluetooth().getConnectionStatus() == ConnectionStatus.CONNECTED) {
                    Intent in = new Intent(DeviceSelectionActivity.this, BluetoothMultiParaActivity.class);
                    startActivity(in);
                } else {
                    showdialogue("Connecting...");
                    ArtemDeviceHelper.getInstance().getMultiParaBluetooth().connectDevice();
                }
            }
        });

        binding.btnNewAlgo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                readRawEcgDataFromFile(heartRate, AlgoType.Optimized);
            }
        });
        binding.btnOldAlgo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                readRawEcgDataFromFile(heartRate, AlgoType.Standard);
            }
        });
    }

    private void readRawEcgDataFromFile(HeartRate heartRate, AlgoType algoType) {
        try {
            String fileName = "";

            switch (heartRate) {
                case HEART_RATE_30:
                    fileName = "SIMMULATOR/CARDIOSIM_II_ECG/Heart_Rate_30.txt";
                    break;

                case HEART_RATE_45:
                    fileName = "SIMMULATOR/CARDIOSIM_II_ECG/Heart_Rate_45.txt";
                    break;
                case HEART_RATE_60:
                    fileName = "SIMMULATOR/CARDIOSIM_II_ECG/Heart_Rate_60.txt";
                    break;

                case HEART_RATE_75:
                    fileName = "SIMMULATOR/CARDIOSIM_II_ECG/Heart_Rate_75.txt";
                    break;

                case HEART_RATE_90:
                    fileName = "SIMMULATOR/CARDIOSIM_II_ECG/Heart_Rate_90.txt";
                    break;

                case HEART_RATE_105:
                    fileName = "SIMMULATOR/CARDIOSIM_II_ECG/Heart_Rate_105.txt";
                    break;

                case HEART_RATE_120:
                    fileName = "SIMMULATOR/CARDIOSIM_II_ECG/Heart_Rate_120.txt";
                    break;

                case HEART_RATE_135:
                    fileName = "SIMMULATOR/CARDIOSIM_II_ECG/Heart_Rate_135.txt";
                    break;

                case HEART_RATE_150:
                    fileName = "SIMMULATOR/CARDIOSIM_II_ECG/Heart_Rate_150.txt";
                    break;

                case HEART_RATE_180:
                    fileName = "SIMMULATOR/CARDIOSIM_II_ECG/Heart_Rate_180.txt";
                    break;
                default:
                    fileName = "";
                    break;
            }
            RawECGDataParser parser = new RawECGDataParser();
            _efWithoutScaleList = new ArrayList<>();
            FilterHelper _filterHelper = new FilterHelper();
            _efWithoutScaleList = new ArrayList<>();
            _rawEcgSamples = new LinkedList<>();
            InputStream is = getAssets().open(fileName);
            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                System.out.println("Line : " + line);
                _rawEcgSamples.add(parser._usbEcgRawDataToSamplesString(line));
            }
            reader.close();
            int counter = 0;
            System.out.println("_rawEcgSamples.size() : " + _rawEcgSamples.size());
            for (int i = 0; i < _rawEcgSamples.size(); i++) {
                System.out.println("Sample " + i + " : " + _rawEcgSamples.get(i));

                if (counter == 5000) break;
                double[] filteredSample = _filterHelper.getEcgFilteredSamples(_rawEcgSamples.get(i), false);
                _efWithoutScaleList.add(filteredSample);
                counter++;
            }
            if (algoType == AlgoType.Standard) _calculateHrMeasurementsByStandardCode();
            else if (algoType == AlgoType.Optimized) {
                _calculateHrMeasurementsByOptimizedCode();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void _calculateHrMeasurementsByOptimizedCode() {
        QRS qrs = new QRS();
        try {
            EcgsLeadData[] ecgLeadSamples = new EcgsLeadData[5000];
            StringBuilder ecgRawDataBuilder = new StringBuilder();
            for (int index = 0; index < _efWithoutScaleList.size(); index++) {
                double[] withoutScaleSamples = _efWithoutScaleList.get(index);
                ecgLeadSamples[index] = new EcgsLeadData(Arrays.stream(withoutScaleSamples).mapToInt(element -> (int) (element * 0.05)).toArray());
                Log.d("ecgLeadSamples[index] : ", ecgLeadSamples[index].toString());
                ecgRawDataBuilder.append(StringUtils.commaSeparatedString(withoutScaleSamples)).append("\n");
            }
            InterpretationResult interpretationResult = qrs.findInterpretationResult(ecgLeadSamples);
            Log.d("interpretationResult : ", interpretationResult.jsonString() + "");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void _calculateHrMeasurementsByStandardCode() {
        QRSUnOptimized qrsUnOptimized = new QRSUnOptimized();
        try {
            EcgsLeadDataOld[] ecgLeadSamples = new EcgsLeadDataOld[5000];
            StringBuilder ecgRawDataBuilder = new StringBuilder();
            for (int index = 0; index < _efWithoutScaleList.size(); index++) {
                double[] withoutScaleSamples = _efWithoutScaleList.get(index);
                ecgLeadSamples[index] = new EcgsLeadDataOld(Arrays.stream(withoutScaleSamples).mapToInt(element -> (int) (element * 0.05)).toArray());
                Log.d("ecgLeadSamples[index] : ", ecgLeadSamples[index].toString());
                ecgRawDataBuilder.append(StringUtils.commaSeparatedString(withoutScaleSamples)).append("\n");
            }
            qrsUnOptimized._init(ecgLeadSamples);
            InterpretationResultOld interpretationResult = qrsUnOptimized.findPositiveNegativeQrs();
            Log.d("interpretationResult : ", interpretationResult.jsonString() + "");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * This method use to set library version name
     */
    private void setLibraryVersionName() {
        binding.tvLibraryVersionName.setText("Artem Device Library : " + ArtemDeviceHelper.getInstance().getLibraryVersion());
        ArtemDeviceHelper.getInstance().getMultiParaBluetooth();
    }

    @SuppressLint("MissingPermission")
    void scanningBluetooth() {
    }

    @Override
    public void onConnectionSuccessFul() {

        Toast.makeText(getApplicationContext(), "Connection SuccessFul " + device, Toast.LENGTH_SHORT).show();
        closeDialogue();

        if (device.equals("ECG")) {
            Log.d("Connection Status : ", ArtemDeviceHelper.getInstance().getEcgBluetooth().getConnectionStatus() + "");
            Intent in = new Intent(DeviceSelectionActivity.this, BluetoothEcgActivity.class);
            startActivity(in);
        } else if (device.equals("MP")) {
            Log.d("Connection Status : ", ArtemDeviceHelper.getInstance().getMultiParaBluetooth().getConnectionStatus() + "");
            Intent in = new Intent(DeviceSelectionActivity.this, BluetoothMultiParaActivity.class);
            startActivity(in);
        }

    }

    @Override
    public void onConnectionFail(BluetoothConnectionError error) {
        closeDialogue();
        Toast.makeText(getApplicationContext(), "Connection Fail " + error, Toast.LENGTH_SHORT).show();

    }

    @Override
    public void onConnectionLost() {
        closeDialogue();
        Toast.makeText(getApplicationContext(), "Connection Lost", Toast.LENGTH_SHORT).show();

    }

    @Override
    public void onStartCaptureECG() {

    }

    @Override
    public void onStopCaptureECG() {

    }

    private void closeDialogue() {
        DeviceSelectionActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                //Do your UI operations like dialog opening or Toast here
                if (ringProgressDialog != null && ringProgressDialog.isShowing()) {
                    ringProgressDialog.dismiss();
                }
            }
        });


    }

    private void showdialogue(String str1) {
        final String str = str1;
        DeviceSelectionActivity.this.runOnUiThread(new Runnable() {
            public void run() {
                //Do your UI operations like dialog opening or Toast here
                ringProgressDialog = ProgressDialog.show(DeviceSelectionActivity.this, "Please wait ...", str, true);
                ringProgressDialog.setCancelable(true);
            }
        });

    }
}