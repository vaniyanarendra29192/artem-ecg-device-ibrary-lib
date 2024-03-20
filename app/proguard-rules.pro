# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# If your project uses WebView with JS, uncomment the following
# and specify the fully qualified class name to the JavaScript interface
# class:
#-keepclassmembers class fqcn.of.javascript.interface.for.webview {
#   public *;
#}

# Uncomment this to preserve the line number information for
# debugging stack traces.
#-keepattributes SourceFile,LineNumberTable

# If you keep the line number information, uncomment this to
# hide the original source file name.
#-renamesourcefileattribute SourceFile

-keep class com.artem.artemecgdevice.helper.serialcommunication.usb.driver.** { *; }
-keepclasseswithmembers class com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserConstants{
public *;
}
-keepclasseswithmembers class com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserConstants{
public *;
}
-keepclasseswithmembers class com.artem.artemecgdevice.ArtemUsbDeviceHelper{
public *;
private *;
}
-keepclasseswithmembers class com.artem.artemecgdevice.ArtemBluetoothDeviceHelper{
public *;
private *;
}
-keepclasseswithmembers class com.artem.artemecgdevice.ArtemDeviceHelper{
public *;
private *;
}
-keepclasseswithmembers class com.artem.artemecgdevice.helper.enumeration.ArtemUsbDeviceStatus{
public *;
}
-keepclasseswithmembers class com.artem.artemecgdevice.helper.bluetoothUtils.BluetoothUtil{
public *;
}
-keepclasseswithmembers class com.artem.artemecgdevice.helper.bluetoothUtils.DeviceScanListener{
public *;
}
-keepclasseswithmembers class com.artem.artemecgdevice.helper.bluetoothUtils.BluetoothConnectionCallBack{
public *;
}

-keepclasseswithmembers class com.artem.artemecgdevice.helper.ecg.ArtemEcgUpdates{
public *;
}-keepclasseswithmembers class com.artem.artemecgdevice.helper.interpretation.InterpretationResult{
public *;
}-keepclasseswithmembers class com.artem.artemecgdevice.helper.ecg.GraphHelper{
public *;
}-keepclasseswithmembers class com.artem.artemecgdevice.helper.visualiser.ArtemECGVisualiser{
public *;
}-keepclasseswithmembers class com.artem.artemecgdevice.helper.serialcommunication.usb.ArtemUsbDeviceUpdates{
public *;
}-keepclasseswithmembers class com.artem.artemecgdevice.helper.visualiser.ArtemVisualiserUpdates{
public *;
}
-keepclasseswithmembers class com.artem.artemecgdevice.helper.enumeration.DeviceType{
public *;
}
-keepclasseswithmembers class com.artem.artemecgdevice.helper.ecg.ArtemMultiParaUpdates{
public *;
}
-keepclasseswithmembers class com.artem.artemecgdevice.helper.enumeration.ConnectionStatus{
public *;
}
-keepclasseswithmembers class com.artem.artemecgdevice.helper.enumeration.MultiParaCommand{
public *;
}
-keepclasseswithmembers class com.artem.artemecgdevice.helper.visualiser.ViewTypeVisualiser{
public *;
}
-keepclasseswithmembers class com.artem.artemecgdevice.helper.enumeration.EcgCommand{
public *;
}
-keepclasseswithmembers class com.artem.artemecgdevice.helper.bluetoothUtils.BluetoothConnectionError{
public *;
}
-allowaccessmodification
-useuniqueclassmembernames
-keeppackagenames

-keep class **$Properties