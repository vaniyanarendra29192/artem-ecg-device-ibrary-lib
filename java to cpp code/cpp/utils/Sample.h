#ifndef SAMPLE_H
#define SAMPLE_H

#include "SampleInterface.h"

class Sample : public SampleInterface {
public:
    virtual ~Sample() = default;
    
    int getL1() override { return 0; }
    int getL2() override { return 0; }
    int getL3() override { return 0; }
    int getLAvr() override { return 0; }
    int getLAvl() override { return 0; }
    int getLAvf() override { return 0; }
    int getLV1() override { return 0; }
    int getLV2() override { return 0; }
    int getLV3() override { return 0; }
    int getLV4() override { return 0; }
    int getLV5() override { return 0; }
    int getLV6() override { return 0; }
};

#endif // SAMPLE_H
