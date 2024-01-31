package com.artem.artemecgdevice.helper.ecg;

import android.util.Base64;

import com.artem.artemecgdevice.helper.ecg.samplemodels.ArtemEcgDeviceSample;
import com.artem.artemecgdevice.helper.ecg.samplemodels.ArtemEcgFileSample;
import com.artem.artemecgdevice.helper.ecg.samplemodels.ArtemMultiParaDeviceSample;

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
    StringBuilder sampleBuilder = new StringBuilder();
    String buffer = "";
    List<String> listIgnoresMultiPara = Arrays.asList("", " ", "readEmissivity 0.00 0\n", "readEmissivity 0.00\n", "readEmissivity 0.75 1\n", "USB_Multipara_Starting", "readEmissivity 0.75\n");
    List<String> listIgnoresECG = Arrays.asList("", " ");

    public List<ArtemEcgDeviceSample> ftdiRawEcgDataToSamples(byte[] rawEcgBytes) {
        sampleBuilder.append(buffer).append(new String(rawEcgBytes, StandardCharsets.UTF_8));
        if (sampleBuilder.length() > 10) {
            LinkedList<String> sampleList = new LinkedList<>(Arrays.asList(sampleBuilder.toString().split("@")));
            buffer = sampleList.removeLast();
            List<ArtemEcgDeviceSample> rawEcgSamples = new ArrayList<>();

            for (int index = 0; index < sampleList.size(); index++) {
                int[] sample = _stringToIntArrayFTDI(sampleList.get(index));
                if (sample.length == 8) {
                    rawEcgSamples.add(new ArtemEcgDeviceSample(sample));
                }
            }
            sampleBuilder.setLength(0);
            return rawEcgSamples;
        }

        return new ArrayList<>();
    }

    private int[] _stringToIntArrayFTDI(String sample) {
        return Arrays.stream(sample.trim().replace("A,", "").split(",")).mapToInt(element -> {
            try {
                return Integer.parseInt(element);
            } catch (NumberFormatException ex) {
                return -1;
            }
        }).toArray();
    }

    public ArtemEcgDeviceSample cdcRawEcgDataToSamples(byte[] rawEcgBytes) {
        int[] sample = _stringToIntArrayCdcRawData(new String(rawEcgBytes, StandardCharsets.UTF_8));
        if (sample.length == 8) {
            return new ArtemEcgDeviceSample(sample);
        } else {
            return new ArtemEcgDeviceSample();
        }
    }

    public ArtemMultiParaDeviceSample multiParaRawDataToSamples(byte[] rawMultiParaBytes) {
        return _rawByteToString(_decodeMultiParaRawData(rawMultiParaBytes));
    }

    private byte[] _decodeMultiParaRawData(byte[] rawMultiParaBytes) {
        return Base64.decode((byte[]) rawMultiParaBytes, Base64.DEFAULT);
    }

    private int[] _stringToIntArrayCdcRawData(String sample) {
        return Arrays.stream(sample.replace("A,", "").replace(",@\n", "").split(",")).mapToInt(element -> {
            try {
                return Integer.parseInt(element);
            } catch (NumberFormatException ex) {
                return -1;
            }
        }).toArray();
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

    int _applyLeftShiftOperation(int val1, int val2, int val3) {
        return val1 << 16 | val2 << 8 | val3;
    }

    int _applyLeftShiftOperationTemperature(int val1, int val2) {
        return val1 << 8 | val2;
    }

    int _applyXOROperation(int value) {
        return value ^ 0x800000;
    }

    int _convertHexToInt(byte value) {
        return value & 0xFF;
    }

    public ArtemMultiParaDeviceSample _rawByteToString(byte[] rawByteArray) {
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
                int ch1 = _applyLeftShiftOperation(byte0, byte1, byte2);
                int ch2 = _applyLeftShiftOperation(byte3, byte4, byte5);
                int ch3 = _applyLeftShiftOperation(byte6, byte7, byte8);
                int ch4 = _applyLeftShiftOperation(byte9, byte10, byte11);
                int ch5 = _applyLeftShiftOperation(byte12, byte13, byte14);
                int ch6 = _applyLeftShiftOperation(byte15, byte16, byte17);
                int ch7 = _applyLeftShiftOperation(byte18, byte19, byte20);
                int ch8 = _applyLeftShiftOperation(byte21, byte22, byte23);
                int ch1_XOR = _applyXOROperation(ch1);
                int ch2_XOR = _applyXOROperation(ch2);
                int ch3_XOR = _applyXOROperation(ch3);
                int ch4_XOR = _applyXOROperation(ch4);
                int ch5_XOR = _applyXOROperation(ch5);
                int ch6_XOR = _applyXOROperation(ch6);
                int ch7_XOR = _applyXOROperation(ch7);
                int ch8_XOR = _applyXOROperation(ch8);
                int byte24 = _convertHexToInt(rawByteArray[24]);
                int byte25 = _convertHexToInt(rawByteArray[25]);
                int temperatureCalculated = _applyLeftShiftOperationTemperature(byte25, byte24);
                String temperatureStore = "0";
                if (temperatureCalculated != 0) {
                    temperatureStore = "" + temperatureCalculated;
                    temperatureStore = temperatureStore.substring(0, 2) + "." + temperatureStore.substring(2);
                }
                int byte26 = _convertHexToInt(rawByteArray[26]);
                int byte27 = _convertHexToInt(rawByteArray[27]);
                int byte28 = _convertHexToInt(rawByteArray[28]);
                int byte29 = _convertHexToInt(rawByteArray[29]);
                int byte30 = _convertHexToInt(rawByteArray[30]);

                int[] sample = _stringToIntArrayCdcRawData("A," + ch1_XOR + "," + ch2_XOR + "," + ch3_XOR + "," + ch4_XOR + "," + ch5_XOR + "," + ch6_XOR + "," + ch7_XOR + "," + ch8_XOR);
                ArtemEcgDeviceSample artemEcgDeviceSample;
                if (sample.length == 8) {
                    artemEcgDeviceSample = new ArtemEcgDeviceSample(sample);
                } else {
                    artemEcgDeviceSample = new ArtemEcgDeviceSample();
                }
                return new ArtemMultiParaDeviceSample(artemEcgDeviceSample, byte26, byte27, byte28, byte30, byte29, temperatureStore);
            }
        } catch (Exception e) {
            return new ArtemMultiParaDeviceSample();
        }
        return new ArtemMultiParaDeviceSample();
    }

}
