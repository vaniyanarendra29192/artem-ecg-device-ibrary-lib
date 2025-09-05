#ifndef TRACE_H
#define TRACE_H

#include <string>
#include <vector>

class Trace {
private:
    std::string name;
    int st;
    int beg;
    int end;
    int y;
    std::vector<int> arr;
    int filled;
    int gain;
    int age;

public:
    // Default constructor
    Trace() : name(""), st(0), beg(0), end(0), y(0), arr(), filled(0), gain(0), age(0) {}

    Trace(const std::string& Name, int St, int Beg, int End, int Y, 
          const std::vector<int>& poGlobDurations, int Filled, int Gain, int Age)
        : name(Name), st(St), beg(Beg), end(End), y(Y), arr(poGlobDurations),
          filled(Filled), gain(Gain), age(Age) {}

    // Getters
    const std::string& getName() const { return name; }
    int getSt() const { return st; }
    int getBeg() const { return beg; }
    int getEnd() const { return end; }
    int getY() const { return y; }
    std::vector<int>& getArr() { return arr; }
    const std::vector<int>& getArr() const { return arr; }
    int getFilled() const { return filled; }
    int getGain() const { return gain; }
    int getAge() const { return age; }

    // Setters
    void setName(const std::string& name) { this->name = name; }
    void setSt(int st) { this->st = st; }
    void setBeg(int beg) { this->beg = beg; }
    void setEnd(int end) { this->end = end; }
    void setY(int y) { this->y = y; }
    void setArr(const std::vector<int>& arr) { this->arr = arr; }
    void setFilled(int filled) { this->filled = filled; }
    void setGain(int gain) { this->gain = gain; }
    void setAge(int age) { this->age = age; }
};

#endif // TRACE_H
