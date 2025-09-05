#include <iostream>
#include <fstream>
#include <vector>
#include <array>
#include <chrono>
#include <iomanip>
#include <sstream>

#include "cpp/utils/RawECGDataParser.h"
#include "cpp/filter/FilterHelper.h"
#include "cpp/interpretation/QRS.h"
#include "cpp/utils/ArtemEcgDeviceSample.h"

const std::string DATA_FILE_PATH = "java/ecg_raw_data.txt";

std::string getCurrentTimestamp() {
    auto now = std::chrono::system_clock::now();
    auto time_t = std::chrono::system_clock::to_time_t(now);
    std::tm tm = *std::localtime(&time_t);
    std::ostringstream oss;
    oss << std::put_time(&tm, "%Y-%m-%d %H:%M:%S");
    return oss.str();
}

void logInfo(const std::string& message) {
    std::cout << "[INFO] " << getCurrentTimestamp() << " " << message << std::endl;
}

void logError(const std::string& message) {
    std::cerr << "[ERROR] " << getCurrentTimestamp() << " " << message << std::endl;
}

void logWarning(const std::string& message) {
    std::cout << "[WARN] " << getCurrentTimestamp() << " " << message << std::endl;
}

class CalculateMeasurements {
private:
    FilterHelper _filterHelper;
    std::vector<std::array<double, 12>> _efWithoutScaleList;

    void _calculateHrMeasurements() {
        QRS qrs;
        std::vector<EcgsLeadData> ecgLeadSamples(_efWithoutScaleList.size());
        std::ostringstream ecgRawDataBuilder;

        for (size_t index = 0; index < _efWithoutScaleList.size(); ++index) {
            const auto& withoutScaleSamples = _efWithoutScaleList[index];
            std::array<int, 12> scaledSamples;
            for (int i = 0; i < 12; ++i) {
                scaledSamples[i] = static_cast<int>(withoutScaleSamples[i] * 0.05);
            }
            ecgLeadSamples[index] = EcgsLeadData(scaledSamples);
            // Build raw data string if needed
            for (double val : withoutScaleSamples) {
                ecgRawDataBuilder << val << ",";
            }
            ecgRawDataBuilder << "\n";
        }

        logInfo("Building ECG lead data from filtered samples...");

        std::cout << "\n=== Starting QRS Analysis ===" << std::endl;
        std::cout << "Processing " << _efWithoutScaleList.size() << " ECG lead samples..." << std::endl;

        InterpretationResult result = qrs.findInterpretationResult(ecgLeadSamples);
        std::cout << "QRS analysis completed successfully. " << result.jsonString() << std::endl;
    }

    void processSamples(const std::vector<ArtemEcgDeviceSample>& samples) {
        logInfo("=== ECG Sample Analysis ===");

        if (samples.empty()) {
            logWarning("No valid ECG samples found in the data file");
            return;
        }

        for (size_t i = 0; i < samples.size() - 1; ++i) {
            const ArtemEcgDeviceSample& sample = samples[i];
            std::array<double, 12> filteredSample = _filterHelper.getEcgFilteredSamples(const_cast<ArtemEcgDeviceSample&>(sample), false);
            _efWithoutScaleList.push_back(filteredSample);
        }
        _calculateHrMeasurements();
    }

public:
    void readAndProcessEcgData() {
        logInfo("Starting ECG data reading process...");

        std::ifstream file(DATA_FILE_PATH, std::ios::binary | std::ios::ate);
        if (!file.is_open()) {
            logError("ECG data file not found: " + DATA_FILE_PATH);
            return;
        }

        std::streamsize size = file.tellg();
        file.seekg(0, std::ios::beg);

        std::vector<char> buffer(size);
        if (!file.read(buffer.data(), size)) {
            logError("Error reading file content");
            return;
        }

        logInfo("Successfully read file: " + DATA_FILE_PATH + " (" + std::to_string(size) + " bytes)");

        RawECGDataParser parser;
        std::vector<ArtemEcgDeviceSample> samples = parser.usbEcgRawDataToSamples(buffer);

        logInfo("Parsed " + std::to_string(samples.size()) + " ECG samples from the file");

        processSamples(samples);

        logInfo("ECG data processing completed successfully");
    }
};

int main() {
    CalculateMeasurements reader;
    reader.readAndProcessEcgData();
    return 0;
}
