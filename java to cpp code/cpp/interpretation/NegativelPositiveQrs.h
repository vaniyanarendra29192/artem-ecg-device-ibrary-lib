#ifndef NEGATIVELPOSITIVE_QRS_H
#define NEGATIVELPOSITIVE_QRS_H

class NegativelPositiveQrs {
private:
    float n;
    float p;

public:
    NegativelPositiveQrs(float lNegativeQrs, float lPositiveQrs) 
        : n(lNegativeQrs), p(lPositiveQrs) {}

    float getN() const { return n; }
    void setN(float n) { this->n = n; }
    
    float getP() const { return p; }
    void setP(float p) { this->p = p; }
};

#endif // NEGATIVELPOSITIVE_QRS_H
