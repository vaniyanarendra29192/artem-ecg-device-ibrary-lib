#ifndef FILTER_HELPER_H
#define FILTER_HELPER_H

#include "EcgFilters.h"
#include "EcgParameters.h"
#include "../utils/Sample.h"
#include <array>
#include <memory>

class FilterHelper {
private:
    std::unique_ptr<EcgFilters> filterL1;
    std::unique_ptr<EcgFilters> filterL2;
    std::unique_ptr<EcgFilters> filterL3;
    std::unique_ptr<EcgFilters> filterLAvr;
    std::unique_ptr<EcgFilters> filterLAvl;
    std::unique_ptr<EcgFilters> filterLAvf;
    std::unique_ptr<EcgFilters> filterLV1;
    std::unique_ptr<EcgFilters> filterLV2;
    std::unique_ptr<EcgFilters> filterLV3;
    std::unique_ptr<EcgFilters> filterLV4;
    std::unique_ptr<EcgFilters> filterLV5;
    std::unique_ptr<EcgFilters> filterLV6;
    
    int divideParam;
    int minusParam;
    int addParam;

public:
    FilterHelper() : minusParam(120), addParam(50) {
        EcgParameters ecgp(800);
        filterL1 = std::make_unique<EcgFilters>(ecgp);
        filterL2 = std::make_unique<EcgFilters>(ecgp);
        filterL3 = std::make_unique<EcgFilters>(ecgp);
        filterLAvr = std::make_unique<EcgFilters>(ecgp);
        filterLAvl = std::make_unique<EcgFilters>(ecgp);
        filterLAvf = std::make_unique<EcgFilters>(ecgp);
        filterLV1 = std::make_unique<EcgFilters>(ecgp);
        filterLV2 = std::make_unique<EcgFilters>(ecgp);
        filterLV3 = std::make_unique<EcgFilters>(ecgp);
        filterLV4 = std::make_unique<EcgFilters>(ecgp);
        filterLV5 = std::make_unique<EcgFilters>(ecgp);
        filterLV6 = std::make_unique<EcgFilters>(ecgp);
        setDivideParam(300);
    }

    /**
     * This Function set deviceParam Value
     * value = 300 for ECG Graph
     * value = 140 for ECG Strip
     */
    void setDivideParam(int deviceParam) {
        this->divideParam = deviceParam;
    }

    std::array<double, 12> getEcgFilteredSamples(Sample& sampleData, bool withScale) {
        if (withScale) {
            return {
                scale(filterL1->highPassFilter(filterL1->lowPassFilter(sampleData.getL1()))),
                scale(filterL2->highPassFilter(filterL2->lowPassFilter(sampleData.getL2()))),
                scale(filterL3->highPassFilter(filterL3->lowPassFilter(sampleData.getL3()))),
                scale(filterLAvr->highPassFilter(filterLAvr->lowPassFilter(sampleData.getLAvr()))),
                scale(filterLAvl->highPassFilter(filterLAvl->lowPassFilter(sampleData.getLAvl()))),
                scale(filterLAvf->highPassFilter(filterLAvf->lowPassFilter(sampleData.getLAvf()))),
                scale(filterLV1->highPassFilter(filterLV1->lowPassFilter(sampleData.getLV1()))),
                scale(filterLV2->highPassFilter(filterLV2->lowPassFilter(sampleData.getLV2()))),
                scale(filterLV3->highPassFilter(filterLV3->lowPassFilter(sampleData.getLV3()))),
                scale(filterLV4->highPassFilter(filterLV4->lowPassFilter(sampleData.getLV4()))),
                scale(filterLV5->highPassFilter(filterLV5->lowPassFilter(sampleData.getLV5()))),
                scale(filterLV6->highPassFilter(filterLV6->lowPassFilter(sampleData.getLV6())))
            };
        } else {
            return {
                filterL1->highPassFilter(filterL1->lowPassFilter(sampleData.getL1())),
                filterL2->highPassFilter(filterL2->lowPassFilter(sampleData.getL2())),
                filterL3->highPassFilter(filterL3->lowPassFilter(sampleData.getL3())),
                filterLAvr->highPassFilter(filterLAvr->lowPassFilter(sampleData.getLAvr())),
                filterLAvl->highPassFilter(filterLAvl->lowPassFilter(sampleData.getLAvl())),
                filterLAvf->highPassFilter(filterLAvf->lowPassFilter(sampleData.getLAvf())),
                filterLV1->highPassFilter(filterLV1->lowPassFilter(sampleData.getLV1())),
                filterLV2->highPassFilter(filterLV2->lowPassFilter(sampleData.getLV2())),
                filterLV3->highPassFilter(filterLV3->lowPassFilter(sampleData.getLV3())),
                filterLV4->highPassFilter(filterLV4->lowPassFilter(sampleData.getLV4())),
                filterLV5->highPassFilter(filterLV5->lowPassFilter(sampleData.getLV5())),
                filterLV6->highPassFilter(filterLV6->lowPassFilter(sampleData.getLV6()))
            };
        }
    }

    double scale(double val) {
        return (minusParam - val) / divideParam + addParam;
    }
};

#endif // FILTER_HELPER_H
