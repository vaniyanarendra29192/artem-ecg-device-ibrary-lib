#ifndef CALCULATED_OBJECT_H
#define CALCULATED_OBJECT_H

class CalculetedObject {
private:
    double imax;
    double ptqon;
    double ptj;
    double ptst;
    double pttend;
    double valmin;
    double valmax;
    double valt;
    double valqrs;

public:
    CalculetedObject(double Imax, double Ptqon, double Ptj, double Ptst,
                     double Pttend, double Valmin, double Valmax, double Valt,
                     double Valqrs)
        : imax(Imax), ptqon(Ptqon), ptj(Ptj), ptst(Ptst), pttend(Pttend),
          valmin(Valmin), valmax(Valmax), valt(Valt), valqrs(Valqrs) {}

    // Getters
    double getImax() const { return imax; }
    double getPtqon() const { return ptqon; }
    double getPtj() const { return ptj; }
    double getPtst() const { return ptst; }
    double getPttend() const { return pttend; }
    double getValmin() const { return valmin; }
    double getValmax() const { return valmax; }
    double getValt() const { return valt; }
    double getValqrs() const { return valqrs; }

    // Setters
    void setImax(double imax) { this->imax = imax; }
    void setPtqon(double ptqon) { this->ptqon = ptqon; }
    void setPtj(double ptj) { this->ptj = ptj; }
    void setPtst(double ptst) { this->ptst = ptst; }
    void setPttend(double pttend) { this->pttend = pttend; }
    void setValmin(double valmin) { this->valmin = valmin; }
    void setValmax(double valmax) { this->valmax = valmax; }
    void setValt(double valt) { this->valt = valt; }
    void setValqrs(double valqrs) { this->valqrs = valqrs; }
};

#endif // CALCULATED_OBJECT_H
