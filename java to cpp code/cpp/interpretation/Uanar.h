#ifndef UANAR_H
#define UANAR_H

#include <vector>

class Uanar {
private:
    float age;
    double paxis;
    double qaxis;
    double taxis;
    double pd;
    double qrs;
    double qt;
    double qtc;
    double pr;
    double rr;
    double hr;
    float rrave;
    float rrmin;
    float rrmax;
    std::vector<float> res;

public:
    Uanar(float Age, int Paxis, int Qaxis, int Taxis, float Pd, float Qrs,
          double Qt, double Qtc, float Pr, float Rr, int Hr, float Rrave, float Rrmin,
          float Rrmax, const std::vector<float>& res2)
        : age(Age), paxis(Paxis), qaxis(Qaxis), taxis(Taxis), pd(Pd), qrs(Qrs),
          qt(Qt), qtc(Qtc), pr(Pr), rr(Rr), hr(Hr), rrave(Rrave), rrmin(Rrmin),
          rrmax(Rrmax), res(res2) {}

    // Getters
    float getAge() const { return age; }
    double getPaxis() const { return paxis; }
    double getQaxis() const { return qaxis; }
    double getTaxis() const { return taxis; }
    double getPd() const { return pd; }
    double getQrs() const { return qrs; }
    double getQt() const { return qt; }
    double getQtc() const { return qtc; }
    double getPr() const { return pr; }
    double getRr() const { return rr; }
    double getHr() const { return hr; }
    float getRrave() const { return rrave; }
    float getRrmin() const { return rrmin; }
    float getRrmax() const { return rrmax; }
    const std::vector<float>& getRes() const { return res; }

    // Setters
    void setAge(float age) { this->age = age; }
    void setPaxis(double paxis) { this->paxis = paxis; }
    void setQaxis(double qaxis) { this->qaxis = qaxis; }
    void setTaxis(double taxis) { this->taxis = taxis; }
    void setPd(double pd) { this->pd = pd; }
    void setQrs(double qrs) { this->qrs = qrs; }
    void setQt(double qt) { this->qt = qt; }
    void setQtc(double qtc) { this->qtc = qtc; }
    void setPr(double pr) { this->pr = pr; }
    void setRr(double rr) { this->rr = rr; }
    void setHr(double hr) { this->hr = hr; }
    void setRrave(float rrave) { this->rrave = rrave; }
    void setRrmin(float rrmin) { this->rrmin = rrmin; }
    void setRrmax(float rrmax) { this->rrmax = rrmax; }
    void setRes(const std::vector<float>& res) { this->res = res; }
};

#endif // UANAR_H
