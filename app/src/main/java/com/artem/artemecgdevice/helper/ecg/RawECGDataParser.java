package com.artem.artemecgdevice.helper.ecg;

import com.artem.artemecgdevice.helper.ecg.samplemodels.ArtemEcgDeviceSample;
import com.artem.artemecgdevice.helper.ecg.samplemodels.ArtemEcgFileSample;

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

}
