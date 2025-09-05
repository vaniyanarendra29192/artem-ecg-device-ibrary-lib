cmake_minimum_required(VERSION 3.10)
project(ECGAnalysis)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

# Include directories
include_directories(. cpp)

# Source files
set(SOURCES
    calculateMeasurements.cpp
    cpp/interpretation/AnalysisObjectConstant.cpp
    cpp/interpretation/Interpretation1.cpp
)

# Create the executable
add_executable(calculateMeasurements ${SOURCES})

# Compiler flags
target_compile_options(calculateMeasurements PRIVATE
    -Wall -Wextra -O2
)
