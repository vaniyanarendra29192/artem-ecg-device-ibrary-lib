#ifndef ECG_PARAMETERS_H
#define ECG_PARAMETERS_H

class EcgParameters {
protected:
    int sampleRate;
    double sampleIntervalMs;
    int lowPassWindow;
    int highPassWindow;
    int movingAverageWindow;
    const int movingAverageWindowFinal;
    int refractoryPeriodWindow;
    int lowPassFilterWindow;
    int highPassFilterWindow;
    const int highPassFilterWindowFinal;

public:
    EcgParameters(int sampleRate) 
        : sampleRate(sampleRate),
          sampleIntervalMs(1000.0 / sampleRate),
          lowPassWindow(static_cast<int>(10.0 / sampleIntervalMs + 0.5)),
          highPassWindow(static_cast<int>(80.0 / sampleIntervalMs + 0.5)),
          movingAverageWindow(static_cast<int>(600.0 / sampleIntervalMs + 0.5)),
          movingAverageWindowFinal(movingAverageWindow),
          refractoryPeriodWindow(lowPassWindow),
          lowPassFilterWindow(2 * lowPassWindow),
          highPassFilterWindowFinal(highPassWindow) {
        this->highPassFilterWindow = this->movingAverageWindow;
    }

    // Getters
    int getSampleRate() const { return sampleRate; }
    double getSampleIntervalMs() const { return sampleIntervalMs; }
    int getLowPassWindow() const { return lowPassWindow; }
    int getHighPassWindow() const { return highPassWindow; }
    int getMovingAverageWindow() const { return movingAverageWindow; }
    int getMovingAverageWindowFinal() const { return movingAverageWindowFinal; }
    int getRefractoryPeriodWindow() const { return refractoryPeriodWindow; }
    int getLowPassFilterWindow() const { return lowPassFilterWindow; }
    int getHighPassFilterWindow() const { return highPassFilterWindow; }
    int getHighPassFilterWindowFinal() const { return highPassFilterWindowFinal; }
};

#endif // ECG_PARAMETERS_H
