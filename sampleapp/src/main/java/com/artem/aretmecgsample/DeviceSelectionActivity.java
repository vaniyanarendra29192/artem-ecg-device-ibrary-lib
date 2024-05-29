package com.artem.aretmecgsample;

import static android.Manifest.permission.BLUETOOTH_CONNECT;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.ProgressDialog;
import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.artem.aretmecgsample.databinding.ActivityDeviceSelectionBinding;
import com.artem.aretmecgsample.sampleActivity.ecg.BluetoothEcgActivity;
import com.artem.aretmecgsample.sampleActivity.ecg.UsbEcgActivity;
import com.artem.aretmecgsample.sampleActivity.multipara.BluetoothMultiParaActivity;
import com.artem.aretmecgsample.sampleActivity.multipara.UsbMultiParaActivity;
import com.artem.artemecgdevice.ArtemDeviceHelper;
import com.artem.artemecgdevice.helper.bluetoothUtils.BluetoothConnectionCallBack;
import com.artem.artemecgdevice.helper.bluetoothUtils.BluetoothConnectionError;
import com.artem.artemecgdevice.helper.bluetoothUtils.ModelBluetooth;
import com.artem.artemecgdevice.helper.enumeration.ConnectionStatus;

import java.util.ArrayList;
import java.util.Set;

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
    }

    /**
     *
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
        Toast.makeText(getApplicationContext(), "Please Check MultiPara is Turn ON " , Toast.LENGTH_SHORT).show();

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

    @Override
    public void onDeviceList(ArrayList<ModelBluetooth> deviceList) {
        closeDialogue();
        if (deviceList.size() == 0) {
            Toast.makeText(getApplicationContext(), "No Bluetooth List Found", Toast.LENGTH_LONG).show();
            return;
        }
        for (int i = 0; i < deviceList.size(); i++) {
            Log.d("bluetooth name : ", deviceList.get(i).getBluetoothName());
        }

        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_bluetooth_list);
        dialog.setCancelable(false);
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        lp.copyFrom(dialog.getWindow().getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        dialog.show();
        dialog.getWindow().setAttributes(lp);
        Button btnCancel = dialog.findViewById(R.id.btnCancel);
        RecyclerView rv_BluetoothList = dialog.findViewById(R.id.dialogRecycleView);
        rv_BluetoothList.setHasFixedSize(true);
        RecyclerView.LayoutManager mLayoutManager = new LinearLayoutManager(getApplicationContext());
        rv_BluetoothList.setLayoutManager(mLayoutManager);
        rv_BluetoothList.setItemAnimator(new DefaultItemAnimator());
        bluetooth_adapter adapter = new bluetooth_adapter(deviceList);
        rv_BluetoothList.setAdapter(adapter);
        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.cancel();
            }
        });
        adapter.setOnItemClickListener(new bluetooth_adapter.ClickListener() {
            @Override
            public void onItemClick(int position, View v, ModelBluetooth obj) {
                Log.d("Click : ",obj.getBluetoothName());
                Toast.makeText(getApplicationContext(),"Connecting...",Toast.LENGTH_LONG).show();
                ArtemDeviceHelper.getInstance().getMultiParaBluetooth().connectionEstablish(obj.getBluetoothAddress());
            }
        });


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