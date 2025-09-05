package utils;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;


/***
 *Created By Ankit
 **/
 public class RawECGDataParser {
    private final StringBuilder sampleBuilder = new StringBuilder();

    private String buffer = "";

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

    private int[] _stringToIntArray(String sample) {
        return Arrays.stream(sample.trim().replace("A,", "").split(",")).mapToInt(element -> {
            try {
                return Integer.parseInt(element);
            } catch (NumberFormatException ex) {
                return -1;
            }
        }).toArray();
    }


}
