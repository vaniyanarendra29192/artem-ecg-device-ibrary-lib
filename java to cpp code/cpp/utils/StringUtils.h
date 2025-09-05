#ifndef STRING_UTILS_H
#define STRING_UTILS_H

#include <string>
#include <vector>
#include <sstream>

class StringUtils {
public:
    static std::string commaSeparatedString(const std::vector<double>& doubleArray) {
        std::ostringstream oss;
        for (size_t i = 0; i < doubleArray.size(); ++i) {
            oss << doubleArray[i];
            if (i < doubleArray.size() - 1) {
                oss << ",";
            }
        }
        return oss.str();
    }
    
    static std::string commaSeparatedString(const double* doubleArray, size_t size) {
        std::ostringstream oss;
        for (size_t i = 0; i < size; ++i) {
            oss << doubleArray[i];
            if (i < size - 1) {
                oss << ",";
            }
        }
        return oss.str();
    }
};

#endif // STRING_UTILS_H
