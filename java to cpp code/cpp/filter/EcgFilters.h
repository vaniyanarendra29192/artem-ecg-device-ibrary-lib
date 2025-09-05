#ifndef ECG_FILTERS_H
#define ECG_FILTERS_H

#include "EcgParameters.h"
#include <vector>

class EcgFilters {
private:
    EcgParameters ecgParameters;
    long previousLpfiltValue = 0L;
    long previousPreviousLpfiltValue = 0L;
    std::vector<int> lpfiltBuffer;
    int lpfiltIndex = 0;
    long previousHpfiltValue = 0L;
    std::vector<int> hpfiltBuffer;
    int hpfiltIndex = 0;

public:
    EcgFilters(const EcgParameters& paramEcgParameters) 
        : ecgParameters(paramEcgParameters),
          lpfiltBuffer(paramEcgParameters.getLowPassFilterWindow()),
          hpfiltBuffer(paramEcgParameters.getHighPassFilterWindow()) {
    }

    double lowPassFilter(double paramInt) {
        int lpfiltHalfWindowIndex = lpfiltIndex - ecgParameters.getLowPassFilterWindow() / 2;
        if (lpfiltHalfWindowIndex < 0) {
            lpfiltHalfWindowIndex += ecgParameters.getLowPassFilterWindow();
        }
        
        long lpfiltValue = static_cast<long>((previousLpfiltValue << 1) - previousPreviousLpfiltValue + paramInt - 
                                           (static_cast<long>(lpfiltBuffer[lpfiltHalfWindowIndex]) << 1) + 
                                           lpfiltBuffer[lpfiltIndex]);
        
        previousPreviousLpfiltValue = previousLpfiltValue;
        previousLpfiltValue = lpfiltValue;
        
        int filteredValue = static_cast<int>(lpfiltValue / (ecgParameters.getLowPassFilterWindow() * 
                                                           ecgParameters.getLowPassFilterWindow() / 4));
        
        lpfiltBuffer[lpfiltIndex] = static_cast<int>(paramInt);
        
        if (++lpfiltIndex == ecgParameters.getLowPassFilterWindow()) {
            lpfiltIndex = 0;
        }
        
        return filteredValue;
    }

    double highPassFilter(double paramInt) {
        previousHpfiltValue += static_cast<long>(paramInt - hpfiltBuffer[hpfiltIndex]);

        int hpfiltHalfWindowIndex = hpfiltIndex - ecgParameters.getHighPassFilterWindow() / 2;
        if (hpfiltHalfWindowIndex < 0) {
            hpfiltHalfWindowIndex += ecgParameters.getHighPassFilterWindow();
        }
        
        int filteredValue = static_cast<int>(hpfiltBuffer[hpfiltHalfWindowIndex] - 
                                           (previousHpfiltValue / ecgParameters.getHighPassFilterWindow()));
        
        hpfiltBuffer[hpfiltIndex] = static_cast<int>(paramInt);
        
        if (++hpfiltIndex == ecgParameters.getHighPassFilterWindow()) {
            hpfiltIndex = 0;
        }

        return filteredValue;
    }
};

#endif // ECG_FILTERS_H
