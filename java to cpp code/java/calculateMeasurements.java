import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import filter.FilterHelper;
import interpretation.EcgsLeadData;
import interpretation.InterpretationResult;
import interpretation.QRS;
import utils.ArtemEcgDeviceSample;
import utils.RawECGDataParser;
import utils.StringUtils;

/**
 * ECG Data Reader Program
 * Reads ECG raw data from file and prints formatted logs to console
 */
public class calculateMeasurements {
    
    private static final String DATA_FILE_PATH = "ecg_raw_data.txt";
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private FilterHelper _filterHelper = new FilterHelper();
    private final List<double[]> _efWithoutScaleList = new ArrayList<>();
    public static void main(String[] args) {
        calculateMeasurements reader = new calculateMeasurements();
        reader.readAndProcessEcgData();
    }
    
    /**
     * Main method to read and process ECG data from file
     */
    public void readAndProcessEcgData() {
        logInfo("Starting ECG data reading process...");
        
        try {
            // Check if file exists
            if (!Files.exists(Paths.get(DATA_FILE_PATH))) {
                logError("ECG data file not found: " + DATA_FILE_PATH);
                return;
            }
            
            // Read file content
            byte[] fileContent = Files.readAllBytes(Paths.get(DATA_FILE_PATH));
            logInfo("Successfully read file: " + DATA_FILE_PATH + " (" + fileContent.length + " bytes)");
            
            // Parse ECG data using existing parser
            RawECGDataParser parser = new RawECGDataParser();
            List<ArtemEcgDeviceSample> samples = parser._usbEcgRawDataToSamples(fileContent);
            
            logInfo("Parsed " + samples.size() + " ECG samples from the file");
            
            // Process and log sample data
            processSamples(samples);
            
            logInfo("ECG data processing completed successfully");
            
        } catch (IOException e) {
            logError("Error reading ECG data file: " + e.getMessage());
            e.printStackTrace();
        } catch (Exception e) {
            logError("Unexpected error during ECG data processing: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Process and log ECG samples
     */
    private void processSamples(List<ArtemEcgDeviceSample> samples) {
        logInfo("=== ECG Sample Analysis ===");
        
        if (samples.isEmpty()) {
            logWarning("No valid ECG samples found in the data file");
            return;
        }
        
        for (int i = 0; i < samples.size()-1; i++) {
            ArtemEcgDeviceSample sample = samples.get(i);
           // System.out.println("ECG Sample " + sample.toString());
           // System.out.println("i Value " + i);
            double[] filteredSample = _filterHelper.getEcgFilteredSamples(sample, false);
            _efWithoutScaleList.add(filteredSample);

        }
        _calculateHrMeasurements();

    }
       private void _calculateHrMeasurements() {
        QRS qrs = new QRS();
        try {
            EcgsLeadData[] ecgLeadSamples = new EcgsLeadData[5000];
            StringBuilder ecgRawDataBuilder = new StringBuilder();
            for (int index = 0; index < _efWithoutScaleList.size(); index++) {
                double[] withoutScaleSamples = _efWithoutScaleList.get(index);
                ecgLeadSamples[index] = new EcgsLeadData(Arrays.stream(withoutScaleSamples).mapToInt(element -> (int) (element * 0.05)).toArray());
                ecgRawDataBuilder.append(StringUtils.commaSeparatedString(withoutScaleSamples)).append("\n");
            }

            logInfo("Building ECG lead data from filtered samples...");

            System.out.println("\n=== Starting QRS Analysis ===");
            System.out.println("Processing " + _efWithoutScaleList.size() + " ECG lead samples...");


            InterpretationResult result = qrs.findInterpretationResult(ecgLeadSamples);
            System.out.println("QRS analysis completed successfully. " + result.jsonString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    

    
  
    
    /**
     * Log info message with timestamp
     */
    private void logInfo(String message) {
        System.out.println("[INFO] " + getCurrentTimestamp() + " " + message);
    }
    
    /**
     * Log warning message with timestamp
     */
    private void logWarning(String message) {
        System.out.println("[WARN] " + getCurrentTimestamp() + " " + message);
    }
    
    /**
     * Log error message with timestamp
     */
    private void logError(String message) {
        System.err.println("[ERROR] " + getCurrentTimestamp() + " " + message);
    }
    
    /**
     * Get current timestamp as formatted string
     */
    private String getCurrentTimestamp() {
        return LocalDateTime.now().format(TIME_FORMATTER);
    }
}
