package com.artem.artemecgdevice.helper.ecg;

import com.artem.artemecgdevice.helper.ecg.samplemodels.ArtemEcgDeviceSample;
import com.artem.artemecgdevice.helper.ecg.samplemodels.ArtemEcgFileSample;
import com.artem.artemecgdevice.helper.ecg.samplemodels.ArtemMultiParaDeviceSample;
import com.artem.artemecgdevice.helper.enumeration.MultiParaAcknowledgement;

import org.apache.commons.codec.binary.Base64;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

/***
 *Created By Ankit
 **/
public class RawECGDataParser {
    private final StringBuilder sampleBuilder = new StringBuilder();
    List<String> listIgnoresMultiPara = Arrays.asList(MultiParaAcknowledgement.getBatteryLevelZero.getCommandUsb(), MultiParaAcknowledgement.getBatteryLevelOne.getCommandUsb(), MultiParaAcknowledgement.getBatteryLevelTwo.getCommandUsb(), MultiParaAcknowledgement.getBatteryLevelThree.getCommandUsb(), MultiParaAcknowledgement.getBatteryLevelFour.getCommandUsb(), MultiParaAcknowledgement.getBatteryLevelFive.getCommandUsb(), MultiParaAcknowledgement.startMultiParaSuccessful.getCommandUsb(), MultiParaAcknowledgement.stopMultiParaSuccessful.getCommandUsb(), MultiParaAcknowledgement.startSpo2Successful.getCommandUsb(), MultiParaAcknowledgement.startTemperatureSuccessful.getCommandUsb(), MultiParaAcknowledgement.startBloodPressureSuccessful.getCommandUsb(), MultiParaAcknowledgement.stopBloodPressureSuccessful.getCommandUsb(), "", " ", "readEmissivity 0.00 0\n", "readEmissivity 0.00\n", "readEmissivity 0.75 1\n", "USB_Multipara_Starting", "readEmissivity 0.75\n");
    List<String> listIgnoresMultiParaBluetooth = Arrays.asList(MultiParaAcknowledgement.getBatteryLevelZero.getCommandBluetooth(), MultiParaAcknowledgement.getBatteryLevelOne.getCommandBluetooth(), MultiParaAcknowledgement.getBatteryLevelTwo.getCommandBluetooth(), MultiParaAcknowledgement.getBatteryLevelThree.getCommandBluetooth(), MultiParaAcknowledgement.getBatteryLevelFour.getCommandBluetooth(), MultiParaAcknowledgement.getBatteryLevelFive.getCommandBluetooth(), MultiParaAcknowledgement.startMultiParaSuccessful.getCommandBluetooth(), MultiParaAcknowledgement.stopMultiParaSuccessful.getCommandBluetooth(), MultiParaAcknowledgement.startSpo2Successful.getCommandBluetooth(), MultiParaAcknowledgement.startTemperatureSuccessful.getCommandBluetooth(), MultiParaAcknowledgement.startBloodPressureSuccessful.getCommandBluetooth(), MultiParaAcknowledgement.stopBloodPressureSuccessful.getCommandBluetooth(), "", " ", "readEmissivity 0.00 0\n", "readEmissivity 0.00\n", "readEmissivity 0.75 1\n", "USB_Multipara_Starting", "readEmissivity 0.75\n");
    List<String> listIgnoresECG = Arrays.asList("START_MULTIPARA_OK", "STOP_MULTIPARA_OK", "GET_SPO2_HEART_OK", "GET_TEMP_OK", "GET_BP_OK", "STOP_BP_OK");

    private byte[] bluetoothBufferArray = new byte[0];
    private String buffer = "";

    /**
     * Description : USB Communication Mode
     * ECG Raw data To Sample
     */
    public List<ArtemEcgDeviceSample> _usbEcgRawDataToSamples(byte[] rawEcgBytes) {
        sampleBuilder.append(buffer).append(new String(rawEcgBytes, StandardCharsets.UTF_8));
        if (sampleBuilder.length() > 10) {
            LinkedList<String> sampleList = new LinkedList<>(Arrays.asList(sampleBuilder.toString().split("@")));
            buffer = sampleList.removeLast();
            List<ArtemEcgDeviceSample> rawEcgSamples = new ArrayList<>();

            for (int index = 0; index < sampleList.size(); index++) {
                int[] sample = _stringToIntArray(sampleList.get(index));
                if (sample.length == 8) {
                    rawEcgSamples.add(new ArtemEcgDeviceSample(sample));
                }
            }
            sampleBuilder.setLength(0);
            return rawEcgSamples;
        }
        return new ArrayList<>();
    }

    public ArtemEcgDeviceSample _usbEcgRawDataToSamplesString(String rawEcgBytes) {
        ArtemEcgDeviceSample artemEcgDeviceSample = null;
            LinkedList<String> sampleList = new LinkedList<>(Arrays.asList(rawEcgBytes.split("@")));
            for (int index = 0; index < sampleList.size(); index++) {
                int[] sample = _stringToIntArray(sampleList.get(index));
                if (sample.length == 8) {
                    artemEcgDeviceSample = new ArtemEcgDeviceSample(sample);
                }
            }
        return artemEcgDeviceSample;
    }

    /**
     * Description : Bluetooth Communication Mode
     * ECG Raw data To Sample
     */
    public List<ArtemEcgDeviceSample> _bluetoothEcgRawDataToSamples(byte[] rawMultiParaBytes) {
        List<ArtemEcgDeviceSample> sampleList = new ArrayList<>();
        try {
            ByteArrayOutputStream collectedBytesSample = new ByteArrayOutputStream();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byteArrayOutputStream.write(bluetoothBufferArray);
            byteArrayOutputStream.write(rawMultiParaBytes);
            for (byte byteSample : byteArrayOutputStream.toByteArray()) {
                collectedBytesSample.write(byteSample);
                if (byteSample == 10) {
                    sampleList.add(_bluetoothEcgRawBytesParsing(_decodeBytes(collectedBytesSample.toByteArray())));
                    collectedBytesSample.reset();
                }
            }
            bluetoothBufferArray = collectedBytesSample.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return sampleList;
    }

    /**
     * Description : USB Communication Mode
     * MultiPara Raw data To Sample
     */
    public ArtemMultiParaDeviceSample _usbMultiParaRawDataToSamples(byte[] rawMultiParaBytes) {
        return _multiParaRawDataParsing(_decodeBytes(rawMultiParaBytes));
    }

    /**
     * Description : Bluetooth Communication Mode
     * MultiPara Raw data To Sample
     */
    public List<ArtemMultiParaDeviceSample> _bluetoothMultiParaRawDataToSamples(byte[] rawMultiParaBytes) {
        List<ArtemMultiParaDeviceSample> sampleList = new ArrayList<>();
        try {
            ByteArrayOutputStream collectedBytesSample = new ByteArrayOutputStream();
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byteArrayOutputStream.write(bluetoothBufferArray);
            bluetoothBufferArray = new byte[0];
            byteArrayOutputStream.write(rawMultiParaBytes);
            for (byte byteSample : byteArrayOutputStream.toByteArray()) {
                collectedBytesSample.write(byteSample);
                if (byteSample == 10) {
                    if (listIgnoresMultiParaBluetooth.contains(new String(collectedBytesSample.toByteArray(), StandardCharsets.UTF_8))) {
                        try {
                            sampleList.add(new ArtemMultiParaDeviceSample(new String(collectedBytesSample.toByteArray())));
                            collectedBytesSample.reset();
                        } catch (Exception e) {

                        }

                    } else {
                        try {
                            sampleList.add(_multiParaRawDataParsing(_decodeBytes(collectedBytesSample.toByteArray())));
                            collectedBytesSample.reset();
                        } catch (Exception e) {

                        }

                    }
                }
            }
            bluetoothBufferArray = collectedBytesSample.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        return sampleList;
    }

    public ArtemMultiParaDeviceSample _multiParaRawDataParsing(byte[] rawByteArray) {
        try {
            if (rawByteArray.length != 0) {
                int byte0 = _convertHexToInt(rawByteArray[0]);
                int byte1 = _convertHexToInt(rawByteArray[1]);
                int byte2 = _convertHexToInt(rawByteArray[2]);
                int byte3 = _convertHexToInt(rawByteArray[3]);
                int byte4 = _convertHexToInt(rawByteArray[4]);
                int byte5 = _convertHexToInt(rawByteArray[5]);
                int byte6 = _convertHexToInt(rawByteArray[6]);
                int byte7 = _convertHexToInt(rawByteArray[7]);
                int byte8 = _convertHexToInt(rawByteArray[8]);
                int byte9 = _convertHexToInt(rawByteArray[9]);
                int byte10 = _convertHexToInt(rawByteArray[10]);
                int byte11 = _convertHexToInt(rawByteArray[11]);
                int byte12 = _convertHexToInt(rawByteArray[12]);
                int byte13 = _convertHexToInt(rawByteArray[13]);
                int byte14 = _convertHexToInt(rawByteArray[14]);
                int byte15 = _convertHexToInt(rawByteArray[15]);
                int byte16 = _convertHexToInt(rawByteArray[16]);
                int byte17 = _convertHexToInt(rawByteArray[17]);
                int byte18 = _convertHexToInt(rawByteArray[18]);
                int byte19 = _convertHexToInt(rawByteArray[19]);
                int byte20 = _convertHexToInt(rawByteArray[20]);
                int byte21 = _convertHexToInt(rawByteArray[21]);
                int byte22 = _convertHexToInt(rawByteArray[22]);
                int byte23 = _convertHexToInt(rawByteArray[23]);
                int ch1 = _applyLeftShiftOperationWithXOR(byte0, byte1, byte2);
                int ch2 = _applyLeftShiftOperationWithXOR(byte3, byte4, byte5);
                int ch3 = _applyLeftShiftOperationWithXOR(byte6, byte7, byte8);
                int ch4 = _applyLeftShiftOperationWithXOR(byte9, byte10, byte11);
                int ch5 = _applyLeftShiftOperationWithXOR(byte12, byte13, byte14);
                int ch6 = _applyLeftShiftOperationWithXOR(byte15, byte16, byte17);
                int ch7 = _applyLeftShiftOperationWithXOR(byte18, byte19, byte20);
                int ch8 = _applyLeftShiftOperationWithXOR(byte21, byte22, byte23);
                int byte24 = _convertHexToInt(rawByteArray[24]);
                int byte25 = _convertHexToInt(rawByteArray[25]);
                int temperatureCalculated = _applyLeftShiftOperationTemperature(byte25, byte24);
                String temperatureStore = "0";
                if (temperatureCalculated != 0) {
                    temperatureStore = "" + temperatureCalculated;
                    if (temperatureStore.length() >= 3) {
                        temperatureStore = temperatureStore.substring(0, 2) + "." + temperatureStore.substring(2);
                    }
                }
                int byte26 = _convertHexToInt(rawByteArray[26]);
                int byte27 = _convertHexToInt(rawByteArray[27]);
                int byte28 = _convertHexToInt(rawByteArray[28]);
                int byte29 = _convertHexToInt(rawByteArray[29]);
                int byte30 = _convertHexToInt(rawByteArray[30]);
                int[] sample = {ch1, ch2, ch3, ch4, ch5, ch6, ch7, ch8};
                ArtemEcgDeviceSample artemEcgDeviceSample = null;
                if (sample.length == 8) {
                    artemEcgDeviceSample = new ArtemEcgDeviceSample(sample);
                }
                return new ArtemMultiParaDeviceSample(artemEcgDeviceSample, byte26, byte27, byte28, byte30, byte29, temperatureStore);
            }
        } catch (Exception e) {
            return new ArtemMultiParaDeviceSample();
        }
        return new ArtemMultiParaDeviceSample();
    }

    public ArtemEcgDeviceSample _bluetoothEcgRawBytesParsing(byte[] rawByteArray) {
        try {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(rawByteArray);
            while (byteArrayInputStream.available() > 0) {
                int ch1 = _applyLeftShiftOperationWithXOR(byteArrayInputStream.read(), byteArrayInputStream.read(), byteArrayInputStream.read());
                int ch2 = _applyLeftShiftOperationWithXOR(byteArrayInputStream.read(), byteArrayInputStream.read(), byteArrayInputStream.read());
                int ch3 = _applyLeftShiftOperationWithXOR(byteArrayInputStream.read(), byteArrayInputStream.read(), byteArrayInputStream.read());
                int ch4 = _applyLeftShiftOperationWithXOR(byteArrayInputStream.read(), byteArrayInputStream.read(), byteArrayInputStream.read());
                int ch5 = _applyLeftShiftOperationWithXOR(byteArrayInputStream.read(), byteArrayInputStream.read(), byteArrayInputStream.read());
                int ch6 = _applyLeftShiftOperationWithXOR(byteArrayInputStream.read(), byteArrayInputStream.read(), byteArrayInputStream.read());
                int ch7 = _applyLeftShiftOperationWithXOR(byteArrayInputStream.read(), byteArrayInputStream.read(), byteArrayInputStream.read());
                int ch8 = _applyLeftShiftOperationWithXOR(byteArrayInputStream.read(), byteArrayInputStream.read(), byteArrayInputStream.read());
                int[] sample = {ch1, ch2, ch3, ch4, ch5, ch6, ch7, ch8};
                return new ArtemEcgDeviceSample(sample);
            }

        } catch (Exception e) {
            return new ArtemEcgDeviceSample();
        }
        return new ArtemEcgDeviceSample();
    }

    private int[] _stringToIntArray(String sample) {
        return Arrays.stream(sample.trim().replace("A,", "").split(",")).mapToInt(element -> {
            try {
                return Integer.parseInt(element);
            } catch (NumberFormatException ex) {
                return -1;
            }
        }).toArray();
    }

    private byte[] _decodeBytes(byte[] bytes) {
        return Base64.decodeBase64(bytes);
    }

    private int[] _stringToIntArrayFileRawData(String sample) {
        return Arrays.stream(sample.split(",")).mapToInt(element -> {
            try {
                return (int) Double.parseDouble(element);
            } catch (NumberFormatException ex) {
                return -1;
            }
        }).toArray();
    }

    public List<ArtemEcgFileSample> fileRawEcgDataToSamples(String rawEcgString, String dataSeparator) {
        return Arrays.stream(rawEcgString.split(dataSeparator)).map(element -> new ArtemEcgFileSample(_stringToIntArrayFileRawData(element))).collect(Collectors.toList());
    }

    int _applyLeftShiftOperationWithXOR(int val1, int val2, int val3) {
        return (val1 << 16 | val2 << 8 | val3) ^ 0x800000;
    }

    int _applyLeftShiftOperationTemperature(int val1, int val2) {
        return val1 << 8 | val2;
    }

    int _convertHexToInt(byte value) {
        return value & 0xFF;
    }

}
