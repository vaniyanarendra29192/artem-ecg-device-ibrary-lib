#ifndef TANA_H
#define TANA_H

#include <vector>

class Tana {
private:
    std::vector<int> pts;
    bool qrsok;
    bool pok;
    bool tok;
    int ttype;
    int ptype;
    double papos;
    double paneg;
    double tapos;
    double taneg;
    int spt;
    int len;
    double hrat;
    double rr;
    double qrs;
    float st;
    float stslop;
    float pd;
    float pr;
    double qt;
    double qtc;
    double qa;
    double qd;
    double ra;
    double sa;
    double sd;
    double vat;

public:
    // Default constructor
    Tana() : pts(std::vector<int>(5000, -1)), qrsok(false), pok(false), tok(false),
             ttype(0), ptype(0), papos(0.0), paneg(0.0), tapos(0.0), taneg(0.0),
             spt(0), len(0), hrat(0.0), rr(0.0), qrs(0.0), st(0.0f), stslop(0.0f),
             pd(0.0f), pr(0.0f), qt(0.0), qtc(0.0), qa(0.0), qd(0.0), ra(0.0), 
             sa(0.0), sd(0.0), vat(0.0) {}

    Tana(const std::vector<int>& pts2, bool i, bool Pok, bool Tok, int Ttype, int Ptype,
         double Papos, double Paneg, double Tapos, double Taneg, int Spt, int Len,
         double Hrat, double Rr, double Qrs, float St, float Stslop, float Pd,
         float Pr, double Qt, double Qtc, double Qa, double Qd, double Ra, double Sa,
         double Sd, double Vat)
        : pts(pts2), qrsok(i), pok(Pok), tok(Tok), ttype(Ttype), ptype(Ptype),
          papos(Papos), paneg(Paneg), tapos(Tapos), taneg(Taneg), spt(Spt), len(Len),
          hrat(Hrat), rr(Rr), qrs(Qrs), st(St), stslop(Stslop), pd(Pd),
          pr(Pr), qt(Qt), qtc(Qtc), qa(Qa), qd(Qd), ra(Ra), sa(Sa),
          sd(Sd), vat(Vat) {}

    // Getters
    std::vector<int>& getPts() { return pts; }
    const std::vector<int>& getPts() const { return pts; }
    bool getQrsok() const { return qrsok; }
    bool getPok() const { return pok; }
    bool getTok() const { return tok; }
    int getTtype() const { return ttype; }
    int getPtype() const { return ptype; }
    double getPapos() const { return papos; }
    double getPaneg() const { return paneg; }
    double getTapos() const { return tapos; }
    double getTaneg() const { return taneg; }
    int getSpt() const { return spt; }
    int getLen() const { return len; }
    double getHrat() const { return hrat; }
    double getRr() const { return rr; }
    double getQrs() const { return qrs; }
    float getSt() const { return st; }
    float getStslop() const { return stslop; }
    float getPd() const { return pd; }
    float getPr() const { return pr; }
    double getQt() const { return qt; }
    double getQtc() const { return qtc; }
    double getQa() const { return qa; }
    double getQd() const { return qd; }
    double getRa() const { return ra; }
    double getSa() const { return sa; }
    double getSd() const { return sd; }
    double getVat() const { return vat; }

    // Setters
    void setPts(const std::vector<int>& pts) { this->pts = pts; }
    void setQrsok(bool qrsok) { this->qrsok = qrsok; }
    void setPok(bool pok) { this->pok = pok; }
    void setTok(bool tok) { this->tok = tok; }
    void setTtype(int ttype) { this->ttype = ttype; }
    void setPtype(int ptype) { this->ptype = ptype; }
    void setPapos(double papos) { this->papos = papos; }
    void setPaneg(double paneg) { this->paneg = paneg; }
    void setTapos(double tapos) { this->tapos = tapos; }
    void setTaneg(double taneg) { this->taneg = taneg; }
    void setSpt(int spt) { this->spt = spt; }
    void setLen(int len) { this->len = len; }
    void setHrat(double hrat) { this->hrat = hrat; }
    void setRr(double rr) { this->rr = rr; }
    void setQrs(double qrs) { this->qrs = qrs; }
    void setSt(float st) { this->st = st; }
    void setStslop(float stslop) { this->stslop = stslop; }
    void setPd(float pd) { this->pd = pd; }
    void setPr(float pr) { this->pr = pr; }
    void setQt(double qt) { this->qt = qt; }
    void setQtc(double qtc) { this->qtc = qtc; }
    void setQa(double qa) { this->qa = qa; }
    void setQd(double qd) { this->qd = qd; }
    void setRa(double ra) { this->ra = ra; }
    void setSa(double sa) { this->sa = sa; }
    void setSd(double sd) { this->sd = sd; }
    void setVat(double vat) { this->vat = vat; }
};

#endif // TANA_H
