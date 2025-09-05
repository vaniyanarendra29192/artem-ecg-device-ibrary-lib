#ifndef ARTEM_ECG_DEVICE_SAMPLE_H
#define ARTEM_ECG_DEVICE_SAMPLE_H

#include "Sample.h"
#include <array>
#include <string>
#include <sstream>

class ArtemEcgDeviceSample : public Sample {
private:
    std::array<int, 8> rawSample;

    int getLead3(int sampleFirst, int sampleSecond) {
        return (sampleSecond - sampleFirst) + 8388608;
    }

    int getAvrLead(int sampleFirst, int sampleSecond) {
        return -(sampleFirst + sampleSecond) / 2;
    }

    int getAvlLead(int sampleFirst, int sampleSecond) {
        return (sampleFirst - (sampleSecond / 2));
    }

    int getAvfLead(int sampleFirst, int sampleSecond) {
        return (sampleSecond - (sampleFirst / 2));
    }

public:
    ArtemEcgDeviceSample(const std::array<int, 8>& sample) : rawSample(sample) {}
    
    ArtemEcgDeviceSample() : rawSample({0, 0, 0, 0, 0, 0, 0, 0}) {}

    int getL1() override { return rawSample[0]; }
    int getL2() override { return rawSample[1]; }
    int getL3() override { return getLead3(rawSample[0], rawSample[1]); }
    int getLAvr() override { return getAvrLead(rawSample[0], rawSample[1]); }
    int getLAvl() override { return getAvlLead(rawSample[0], rawSample[1]); }
    int getLAvf() override { return getAvfLead(rawSample[0], rawSample[1]); }
    int getLV1() override { return rawSample[2]; }
    int getLV2() override { return rawSample[3]; }
    int getLV3() override { return rawSample[4]; }
    int getLV4() override { return rawSample[5]; }
    int getLV5() override { return rawSample[6]; }
    int getLV6() override { return rawSample[7]; }

    std::string toString() {
        std::ostringstream oss;
        oss << "[";
        for (size_t i = 0; i < rawSample.size(); ++i) {
            oss << rawSample[i];
            if (i < rawSample.size() - 1) oss << ", ";
        }
        oss << "]";
        return oss.str();
    }
};

#endif // ARTEM_ECG_DEVICE_SAMPLE_H
