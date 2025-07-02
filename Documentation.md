# Artem ECG Device Library (artem_ecg_device_library.aar) - Android Integration Guide

## Overview

This guide provides comprehensive instructions for integrating the `artem_ecg_device_library.aar` library into your Android native project for ECG (Electrocardiogram) data capture, visualization, and analysis using Artem ECG devices.

** Library Version: 1.0.1**

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Installation](#installation)
3. [Library Integration](#library-integration)
4. [Core Components](#core-components)
5. [Implementation Guide](#implementation-guide)
6. [Code Examples](#code-examples)
7. [Features](#features)

## Prerequisites

- **Android Studio**: 4.0 or higher
- **Minimum SDK**: 29 (Android 10)
- **Target SDK**: 34 (Android 14)
- **Java**: 1.8 or higher
- **Gradle**: 7.0 or higher

## Installation

### 1. Add AAR Library to Your Project

1. Copy the `artem_ecg_device_library.aar` file to your app's `libs` folder:
   ```
   app/libs/artem_ecg_device_library.aar
   ```

2. Add the dependency in your `app/build.gradle` file:

```gradle
dependencies {
    implementation files("libs/artem_ecg_device_library.aar")
}
```

### 2. Configure Build Settings

Update your `app/build.gradle`:

```gradle
android {
    namespace = "com.your.package.name"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.your.package.name"
        minSdk = 29
        targetSdk = 34
        versionCode = 1
        versionName = "1.0.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}
```

## Library Integration


### Quick Integration Steps

1. **Initialize the Library** - Call `ArtemDeviceHelper.getInstance()` in your Application class
2. **Declare Helper & Implement Callback Interfaces** - Declare `private ArtemEcgUsb ecgUsbHelper = ArtemDeviceHelper.getInstance().getEcgUsb();` and implement `ArtemEcgUpdates`, `ArtemUsbDeviceUpdates`, `ArtemVisualiserUpdates`
3. **Setup ECG Visualizer & Callback** - Initialize `ArtemECGVisualiser` and register callbacks
4. **Handle Device Operations** - Handle Operation e.g : start device, stop device, generarte ECG
5. **Process ECG Data** - Handle graph generation and measurement data in callbacks

### 1. Initialize the Library

Initialize the ArtemDeviceHelper singleton in your Application class for better performance and lifecycle management:

```java
public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        
        // Initialize Artem Device Helper singleton
        ArtemDeviceHelper.getInstance();
        
        // Get and log library version
        String version = ArtemDeviceHelper.getInstance().getLibraryVersion();
        Log.d("ArtemECG", "Library version: " + version);
    }
}
```

**Register Application class in AndroidManifest.xml:**

```xml
<application
    android:name=".MyApplication"
    android:allowBackup="true"
    android:icon="@mipmap/ic_launcher"
    android:label="@string/app_name"
    android:theme="@style/AppTheme">
    
    <!-- Your activities -->
    
</application>
```


### 2. Declare Helper & Implement Required Interfaces

First, declare the ECG USB helper at the class level, then implement the three callback interfaces to handle device events:

```java
public class YourEcgActivity extends AppCompatActivity implements 
    ArtemEcgUpdates,           // For ECG data and graph callbacks
    ArtemUsbDeviceUpdates,     // For USB device status updates
    ArtemVisualiserUpdates {   // For visualizer loading status
    
    // Declare ECG USB helper at class level for cleaner code
    private ArtemEcgUsb ecgUsbHelper = ArtemDeviceHelper.getInstance().getEcgUsb();
    
    // Your activity implementation
}
```

**Interface Descriptions:**

- **ArtemEcgUpdates**: Receives callbacks for ECG data processing, graph generation, and measurement results
- **ArtemUsbDeviceUpdates**: Handles USB device connection, disconnection, and serial port status changes
- **ArtemVisualiserUpdates**: Manages visualizer loading states and completion events

### 3. Set Up ECG Visualizer

Initialize the ArtemECGVisualiser component and register callbacks:

```java
private ArtemECGVisualiser ecgVisualiser;

private void initECGVisualiserAndCallBacks() {
    // Find the visualizer component in your layout
    ecgVisualiser = findViewById(R.id.artemECGVisualiser);
    
    // Register all callbacks with the ECG USB helper
    // This single method call registers all three callback interfaces
    ecgUsbHelper.setArtemEcgVisualiser(ecgVisualiser, this, this, this);

}
```

**Layout XML (res/layout/activity_ecg.xml):**
Add the ArtemECGVisualiser component to your layout file:

```xml
<FrameLayout
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <com.artem.artemecgdevice.helper.visualiser.ArtemECGVisualiser
        android:id="@+id/artemECGVisualiser"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:layout_gravity="right" />
</FrameLayout>
```

### 4. Start ECG Device

Call the `startDevice()` method to start the ECG capture process:

```java
// Start ECG device
 ecgUsbHelper.startDevice();

```

### 5. Stop ECG Device

Call the `stopDevice()` method to stop the ECG capturing process:

```java
// Stop ECG device
    ecgUsbHelper.stopDevice();
```

### 6. Generate ECG Graph

Call the `startCollectingDataWithVisualiser()` method to start the generate ECG process:

```java
// Start collecting data with visualizer
ecgUsbHelper.startCollectingDataWithVisualiser();
```

### 7. Receive ECG Graph Data

Handle the generated ECG graph in the callback:

```java
@Override
public void onEcgGraphGenerated(String base64PngImage, String base64GraphImage) {
    // Store the graph data
    this.imageBase64Graph = base64GraphImage;
    
    // Save to preferences or database
    // pref.setECGGraph(base64GraphImage);
    
    // Process on UI thread
    runOnUiThread(new Runnable() {
        @Override
        public void run() {
            // Display or save the graph
            displayEcgGraph(base64GraphImage);
        }
    });
}
```

### 8. Receive ECG Measurements

Handle ECG measurement data:

```java
@Override
public void onMeasurementData(InterpretationResult interpretationResult) {
    // Stop device after getting measurements
    ecgUsbHelper.stopDevice();
    
    // Store interpretation result
    this.interpretationResult = interpretationResult;
    
    // Extract measurements
    String heartRate = interpretationResult.getHr();
    String prInterval = interpretationResult.getPr();
    String qtInterval = interpretationResult.getQt();
    String qtcInterval = interpretationResult.getQtc();
    String qrsDuration = interpretationResult.getQrs();
    String rrInterval = interpretationResult.getRr();
    String stSegment = interpretationResult.getSt();
    String pAxis = interpretationResult.getPxis();
    String qrsAxis = interpretationResult.getQxis();
    String tAxis = interpretationResult.getTxis();
 
}
```

### 9. Receive Raw ECG Data

Handle raw ECG data samples:

```java
@Override
public void onRecordedRawEcgData(String rawEcgData) {
    // Store raw ECG data
    this.rawEcgData = rawEcgData;
    
    // Process raw data if needed
    // parseRawEcgData(rawEcgData);
}

## Core Components

### 1. ArtemDeviceHelper
The main entry point for all ECG device operations.

### 2. ArtemECGVisualiser
Visualiser component for real-time ECG visualization.

### 3. Callback Interfaces
- `ArtemEcgUpdates`: ECG data and graph generation callbacks
- `ArtemUsbDeviceUpdates`: USB device connection status callbacks
- `ArtemVisualiserUpdates`: Visualizer loading status callbacks

### 4. Data Models
- `InterpretationResult`: ECG measurement results
- `ArtemUsbDeviceStatus`: USB device status enumeration
- `ConnectionStatus`: Connection status enumeration

## Implementation Guide

### 1. Create ECG Activity

```java
public class EcgActivity extends AppCompatActivity implements 
    ArtemEcgUpdates, ArtemUsbDeviceUpdates, ArtemVisualiserUpdates {
    
    private ArtemECGVisualiser ecgVisualiser;
    private Button btnStartDevice, btnGenerateGraph;
    private TextView tvConnectionStatus;
    private ArtemEcgUsb ecgUsbHelper = ArtemDeviceHelper.getInstance().getEcgUsb();
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ecg);
        
        initViews();
        initECGVisualiser();
        setupClickListeners();
    }
    
    private void initViews() {
        ecgVisualiser = findViewById(R.id.artemECGVisualiser);
        btnStartDevice = findViewById(R.id.btnStartDevice);
        btnGenerateGraph = findViewById(R.id.btnGenerateGraph);
        tvConnectionStatus = findViewById(R.id.tvConnectionStatus);
    }
    
    private void initECGVisualiser() {
        ecgUsbHelper.setArtemEcgVisualiser(ecgVisualiser, this, this, this);
    }
}
```

### 2. Implement Callback Methods

```java
@Override
public void onUsbStatusChangeEvent(ArtemUsbDeviceStatus status) {
    switch (status) {
        case ACTION_USB_DEVICE_ATTACHED:
            onUsbAttached();
            break;
        case ACTION_USB_DEVICE_DETACHED:
            onDeviceDetached();
            break;
        case SERIAL_PORT_CONNECTED:
            onSerialPortConnected();
            break;
        case SERIAL_PORT_CLOSED:
            onSerialPortClosed();
            break;
    }
}

@Override
public void onEcgGraphGenerated(String base64PngImage, String base64GraphImage) {
    // Handle generated ECG graph
    // Save or display the graph
}

@Override
public void onMeasurementData(InterpretationResult interpretationResult) {
    // Process ECG measurements
    String heartRate = interpretationResult.getHr();
    String pr = interpretationResult.getPr();
    String qt = interpretationResult.getQt();
    // ... other measurements
}
```

### 3. Handle Device Operations

```java
private void setupClickListeners() {
    btnStartDevice.setOnClickListener(v -> {
        if (btnStartDevice.getText().toString().equals("Start Capture ECG")) {
            ecgUsbHelper.startDevice();
        } else {
            ecgUsbHelper.stopDevice();
        }
    });
    
    btnGenerateGraph.setOnClickListener(v -> {
        ecgUsbHelper.startCollectingDataWithVisualiser();
    });
}
```

## Code Examples

### Complete Activity Implementation

```java
public class HospitronicEcgActivity extends AppCompatActivity implements 
    ArtemEcgUpdates, ArtemUsbDeviceUpdates, ArtemVisualiserUpdates {
    
    private ArtemECGVisualiser ecgVisualiser;
    private Button btnStartEcgDevice, btnGenerateEcgGraph;
    private TextView tvEcgDeviceConnectionInformation;
    private InterpretationResult interpretationResult;
    private String imageBase64Graph, rawEcgData;
    private ArtemEcgUsb ecgUsbHelper = ArtemDeviceHelper.getInstance().getEcgUsb();
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ecg);
        
        init();
        initECGVisualiserAndCallBacks();
        setUpClickListeners();
    }
    
    private void init() {
        tvEcgDeviceConnectionInformation = findViewById(R.id.tvDeviceConnectionInformation);
        btnStartEcgDevice = findViewById(R.id.btnStartDevice);
        btnGenerateEcgGraph = findViewById(R.id.btnGenerateEcgGraph);
        
        // Initially hide buttons until device is connected
        btnStartEcgDevice.setVisibility(View.GONE);
        btnGenerateEcgGraph.setVisibility(View.GONE);
        tvEcgDeviceConnectionInformation.setVisibility(View.VISIBLE);
    }
    
    private void initECGVisualiserAndCallBacks() {
        ecgVisualiser = findViewById(R.id.artemECGVisualiser);
        ecgUsbHelper.setArtemEcgVisualiser(ecgVisualiser, this, this, this);
    }
    
    // ... implement all callback methods as shown above
}
```

### Layout XML

```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical">
    
    <TextView
        android:id="@+id/tvDeviceConnectionInformation"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:text="Please connect ECG device"
        android:textAlignment="center"
        android:padding="16dp" />
    
    <com.artem.artemecgdevice.helper.visualiser.ArtemECGVisualiser
        android:id="@+id/artemECGVisualiser"
        android:layout_width="match_parent"
        android:layout_height="0dp"
        android:layout_weight="1" />
    
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal"
        android:padding="16dp">
        
        <Button
            android:id="@+id/btnGenerateEcgGraph"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:text="Generate ECG"
            android:layout_marginEnd="8dp" />
        
        <Button
            android:id="@+id/btnStartDevice"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:text="Start Capture ECG"
            android:layout_marginStart="8dp" />
    </LinearLayout>
</LinearLayout>
```

## Features

### 1. Real-time ECG Visualization
- Live ECG waveform display
- Multi-lead ECG support

### 2. ECG Data Capture
- Raw ECG data collection
- Automatic signal processing
- Noise filtering and enhancement

### 3. ECG Analysis
- Automatic measurement calculation
- Heart rate detection
- Interval measurements (PR, QT, QRS, etc.)
- Axis calculations

### 4. Data Export
- Base64 encoded graph images
- Raw data export
- PDF report generation
- Image file saving

### 5. Device Management
- USB device auto-detection
- Connection status monitoring
- Device control (start/stop)
- Error handling

## API Reference

### ArtemDeviceHelper

```java
// Get singleton instance
ArtemDeviceHelper.getInstance()

// Get ECG USB helper
ecgUsbHelper

// Get library version
String getLibraryVersion()
```

### ECG Operations

```java
// Start ECG device
void startDevice()

// Stop ECG device
void stopDevice()

// Start data collection with visualizer
void startCollectingDataWithVisualiser()

// Check connection status
ConnectionStatus getUsbConnectionStatus()

// Check serial port status
boolean isSerialPortConnected()
```

### InterpretationResult Methods

```java
String getHr()      // Heart Rate
String getPr()      // PR Interval
String getQt()      // QT Interval
String getQtc()     // QT Corrected
String getQrs()     // QRS Duration
String getRr()      // RR Interval
String getSt()      // ST Segment
String getPxis()    // P Axis
String getQxis()    // QRS Axis
String getTxis()    // T Axis
```


## Version History

- **v1.0.1**: Current stable release
- Features include real-time visualization, data capture, and analysis
- Supports USB ECG devices
- Android 10+ compatibility

---

**Note**: This library is specifically designed for Artem ECG devices. Ensure your hardware is compatible before implementation.

## Contact Us

For technical support, contact us on: [https://artemhealthtech.com/contact-us](https://artemhealthtech.com/contact-us)
