cmake_minimum_required(VERSION 3.22.1)
project("musicplay_analysis")
set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

add_library(musicplay_analysis SHARED
        analyzer/audio_analysis.cpp
        analyzer/tempo_analysis.cpp
        analyzer/resampler.cpp
        analyzer/dj_filter.cpp
        jni/analysis_jni.cpp
)

target_include_directories(musicplay_analysis PRIVATE analyzer)
target_compile_options(musicplay_analysis PRIVATE -O3 -fvisibility=hidden)
target_link_options(musicplay_analysis PRIVATE "-Wl,-z,max-page-size=16384")
find_library(log-lib log)
target_link_libraries(musicplay_analysis ${log-lib})

add_library(musicplaypass SHARED
        pass/usb_pass.cpp
        pass/exclusive_pass.cpp
        pass/store_guard.cpp
)
if(DEFINED STORE_GUARD_DIR)
    target_include_directories(musicplaypass PRIVATE "${STORE_GUARD_DIR}")
    target_compile_definitions(musicplaypass PRIVATE HAS_STORE_GUARD_DATA=1)
endif()
target_compile_options(musicplaypass PRIVATE -O2 -Wall -fvisibility=hidden)
target_link_libraries(musicplaypass log dl)
target_link_options(musicplaypass PRIVATE "-Wl,-z,max-page-size=16384")
