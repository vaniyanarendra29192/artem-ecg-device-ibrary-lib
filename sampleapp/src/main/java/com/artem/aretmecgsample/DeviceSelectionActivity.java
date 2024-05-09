package com.artem.aretmecgsample;

import static android.Manifest.permission.BLUETOOTH_CONNECT;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.artem.aretmecgsample.databinding.ActivityDeviceSelectionBinding;
import com.artem.aretmecgsample.sampleActivity.ecg.BluetoothEcgActivity;
import com.artem.aretmecgsample.sampleActivity.ecg.UsbEcgActivity;
import com.artem.aretmecgsample.sampleActivity.multipara.BluetoothMultiParaActivity;
import com.artem.aretmecgsample.sampleActivity.multipara.UsbMultiParaActivity;
import com.artem.artemecgdevice.ArtemDeviceHelper;
import com.artem.artemecgdevice.helper.bluetoothUtils.BluetoothConnectionCallBack;
import com.artem.artemecgdevice.helper.bluetoothUtils.BluetoothConnectionError;
import com.artem.artemecgdevice.helper.enumeration.ConnectionStatus;

public class DeviceSelectionActivity extends AppCompatActivity implements BluetoothConnectionCallBack {
    ActivityDeviceSelectionBinding binding;
    String device = "";
    private ProgressDialog ringProgressDialog;

    @RequiresApi(api = Build.VERSION_CODES.S)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDeviceSelectionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setLibraryVersionName();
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

            if (ContextCompat.checkSelfPermission(DeviceSelectionActivity.this, BLUETOOTH_CONNECT) == PackageManager.PERMISSION_DENIED)
            {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                {
                    ActivityCompat.requestPermissions(DeviceSelectionActivity.this, new String[]{BLUETOOTH_CONNECT}, 2);
                    return;
                }
            }
            else{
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