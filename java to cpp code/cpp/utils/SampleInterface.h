#ifndef SAMPLE_INTERFACE_H
#define SAMPLE_INTERFACE_H

class SampleInterface {
public:
    virtual ~SampleInterface() = default;
    virtual int getL1() = 0;
    virtual int getL2() = 0;
    virtual int getL3() = 0;
    virtual int getLAvr() = 0;
    virtual int getLAvl() = 0;
    virtual int getLAvf() = 0;
    virtual int getLV1() = 0;
    virtual int getLV2() = 0;
    virtual int getLV3() = 0;
    virtual int getLV4() = 0;
    virtual int getLV5() = 0;
    virtual int getLV6() = 0;
};

#endif // SAMPLE_INTERFACE_H
