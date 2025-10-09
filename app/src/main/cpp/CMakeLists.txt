cmake_minimum_required(VERSION 3.22.1)

project(native_lib)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(
        native-lib
        SHARED
        native-lib.cpp)

find_library(
        log-lib
        log)

target_link_libraries(
        native-lib
        ${log-lib})

# OpenCV integration placeholder (to be enabled when OpenCV is added)
# set(OpenCV_DIR ${CMAKE_SOURCE_DIR}/../../../../opencv/sdk/native/jni)
# find_package(OpenCV REQUIRED)
# target_include_directories(native-lib PRIVATE ${OpenCV_INCLUDE_DIRS})
# target_link_libraries(native-lib ${OpenCV_LIBS})

