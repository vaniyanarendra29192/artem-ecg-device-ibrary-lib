#ifndef RAW_ECG_DATA_PARSER_H
#define RAW_ECG_DATA_PARSER_H

#include "ArtemEcgDeviceSample.h"
#include <vector>
#include <string>
#include <sstream>
#include <deque>
#include <algorithm>
#include <cctype>

class RawECGDataParser {
private:
    std::string buffer = "";

    std::vector<int> stringToIntArray(const std::string& sample) {
        std::vector<int> result;
        std::string cleanSample = sample;
        
        // Trim whitespace
        cleanSample.erase(cleanSample.begin(), std::find_if(cleanSample.begin(), cleanSample.end(), [](unsigned char ch) {
            return !std::isspace(ch);
        }));
        cleanSample.erase(std::find_if(cleanSample.rbegin(), cleanSample.rend(), [](unsigned char ch) {
            return !std::isspace(ch);
        }).base(), cleanSample.end());
        
        // Replace "A," with empty string
        size_t pos = cleanSample.find("A,");
        if (pos != std::string::npos) {
            cleanSample.erase(pos, 2);
        }
        
        std::istringstream iss(cleanSample);
        std::string token;
        
        while (std::getline(iss, token, ',')) {
            try {
                result.push_back(std::stoi(token));
            } catch (const std::exception&) {
                result.push_back(-1);
            }
        }
        
        return result;
    }

public:
    std::vector<ArtemEcgDeviceSample> usbEcgRawDataToSamples(const std::vector<char>& rawEcgBytes) {
        std::string dataStr(rawEcgBytes.begin(), rawEcgBytes.end());
        std::string combined = buffer + dataStr;
        
        if (combined.length() > 10) {
            std::deque<std::string> sampleList;
            std::istringstream iss(combined);
            std::string token;
            
            while (std::getline(iss, token, '@')) {
                sampleList.push_back(token);
            }
            
            if (!sampleList.empty()) {
                buffer = sampleList.back();
                sampleList.pop_back();
            }
            
            std::vector<ArtemEcgDeviceSample> rawEcgSamples;
            
            for (const std::string& sampleStr : sampleList) {
                std::vector<int> sample = stringToIntArray(sampleStr);
                if (sample.size() == 8) {
                    std::array<int, 8> sampleArray;
                    std::copy(sample.begin(), sample.end(), sampleArray.begin());
                    rawEcgSamples.emplace_back(sampleArray);
                }
            }
            
            return rawEcgSamples;
        }
        
        return std::vector<ArtemEcgDeviceSample>();
    }
};

#endif // RAW_ECG_DATA_PARSER_H
