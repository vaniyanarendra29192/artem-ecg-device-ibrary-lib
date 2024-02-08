package com.artem.artemecgdevice.helper.ecg;

import java.util.Arrays;
import java.util.stream.Collectors;

public class StringUtils {
    public static String commaSeparatedString(double[] doubleArray) {
        return Arrays.stream(doubleArray).mapToObj(String::valueOf).collect(Collectors.joining(","));
    }
}
