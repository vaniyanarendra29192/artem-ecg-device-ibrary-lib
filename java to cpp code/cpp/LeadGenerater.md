# LeadGenerater C++ Class Documentation

## Overview
The `LeadGenerater` class in C++ processes raw ECG (electrocardiogram) data, generates derived 12-lead ECG values, applies digital filtering to each lead, and outputs the final processed data. It uses the `Ecg_Filters` and `EcgParameters` classes for signal processing and filter configuration.

---

## Class: LeadGenerater

### Fields
- **dividparam**: `int` — Used for scaling/normalizing the output values.
- **minusparam**: `int` — Used for scaling/normalizing the output values.
- **addparam**: `int` — Used for scaling/normalizing the output values.
- **ecgp**: `EcgParameters` — Holds filter window and parameter values for all leads.
- **ecgParametersLead1`...`ecgParametersLead12**: `Ecg_Filters` — One filter instance per ECG lead, each initialized with the same `EcgParameters`.

### Method: `void processLeadData(const std::string& data)`
#### Business Logic (Step-by-step):
1. **Input Cleaning**
   - Removes all occurrences of `A,` and `,@` from the input string.
   - Removes all spaces.
   - Trims leading and trailing commas if present.
   - Prints the cleaned data.

2. **Splitting Data**
   - Splits the cleaned string by commas into a vector of 8 string values (raw ECG leads).

3. **Derived Lead Calculation**
   - If there are exactly 8 values:
     - Calculates:
       - `lead3 = (lead2 - lead1) + 8388608`
       - `avr = -((lead1 + lead2) / 2)`
       - `avl = lead1 - (lead2 / 2)`
       - `avf = lead2 - (lead1 / 2)`
     - Constructs a 12-lead vector: `[lead1, lead2, lead3, avr, avl, avf, lead3..lead8]`
     - Joins these into a comma-separated string and prints it.

4. **Filtering**
   - Splits the 12-lead string into a vector of 12 string values.
   - For each lead, applies:
     - Low-pass filter: `ecgParametersLeadN.lowPassFilter(value)`
     - High-pass filter: `ecgParametersLeadN.highPassFilter(result_of_low_pass)`
   - Joins the filtered results into a comma-separated string and prints it as "Filtered Data".

5. **Scaling/Normalization**
   - Splits the filtered string into a vector.
   - For each value, applies the scaling function `sacl`:
     - `sacl(val) = (minusparam - std::stod(val)) / dividparam + addparam;`
   - Joins the scaled results into a comma-separated string and prints it as "Final 12-lead processed data".

6. **Error Handling**
   - If the cleaned data does not split into 8 values, prints an error message.

### Method: `double sacl(const std::string& val)`
- Scales and normalizes a filtered ECG value for output.
- Formula: `(minusparam - std::stod(val)) / dividparam + addparam;`

---

## Dependencies
- **Ecg_Filters**: Implements digital low-pass and high-pass filters for ECG signals. Each instance maintains its own buffer and state.
- **EcgParameters**: Holds filter window sizes and other parameters for ECG signal processing. Used to initialize each `Ecg_Filters` instance.

---

## Example Usage
```cpp
LeadGenerater lg;
std::string testData = "A,8390282,8381502,8388197,8385430,8386067,8390207,8386866,8388733,@";
lg.processLeadData(testData);
```

---

## Summary
- The `LeadGenerater` class orchestrates ECG data cleaning, lead derivation, digital filtering, and output scaling for 12-lead ECG systems.
- It is tightly coupled with `Ecg_Filters` for signal processing and `EcgParameters` for configuration.
- Designed for 12-lead ECG, but can be adapted for other configurations by changing the number of filter instances and parameter logic.
