package com.artem.aretmecgsample;

import android.bluetooth.BluetoothDevice;
import android.text.SpannableString;
import android.text.style.UnderlineSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.artem.artemecgdevice.helper.bluetoothUtils.ModelBluetooth;

import java.util.ArrayList;
import java.util.Set;


/**
 * Created by Narendra on 02-09-2016.
 */

public class bluetooth_adapter extends RecyclerView.Adapter<bluetooth_adapter.MyViewHolder> {

    ArrayList<ModelBluetooth> bluetoothDeviceList;
    public static ClickListener clickListener;




    public interface ClickListener {
        void onItemClick(int position, View v,ModelBluetooth obj);
    }
    public void setOnItemClickListener(ClickListener clickListener) {
        this.clickListener = clickListener;
    }


    public class MyViewHolder extends RecyclerView.ViewHolder {

        public TextView tvBluetoothName;

        public MyViewHolder(View view) {
            super(view);
            tvBluetoothName = (TextView) view.findViewById(R.id.tvBluetoothName);


        }
    }

    public bluetooth_adapter(ArrayList<ModelBluetooth> referingDrList) {
        this.bluetoothDeviceList = referingDrList;
        notifyDataSetChanged();
    }

    public ArrayList<ModelBluetooth> getReferingDrList() {

        return this.bluetoothDeviceList;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout.raw_bluetooth, parent, false);
        return new MyViewHolder(itemView);

    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, final int position) {

        final ModelBluetooth obj = bluetoothDeviceList.get(position);
        holder.tvBluetoothName.setText(obj.getBluetoothName());
        holder.tvBluetoothName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                clickListener.onItemClick(position, v,obj);
            }
        });


    }


    @Override
    public int getItemCount() {
        return bluetoothDeviceList.size();
    }
}
