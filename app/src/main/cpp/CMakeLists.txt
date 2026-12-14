cmake_minimum_required(VERSION 3.22.1)
project(aov_menu LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 20)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(aov_menu SHARED
    features.cpp
    jni_bridge.cpp
)

find_library(log-lib log)
target_link_libraries(aov_menu PRIVATE ${log-lib})
