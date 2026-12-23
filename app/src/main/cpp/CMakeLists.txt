cmake_minimum_required(VERSION 3.22.1)
project(studio_audio LANGUAGES CXX)
find_package(oboe REQUIRED CONFIG)
add_library(studio_audio SHARED NativeProbe.cpp)
target_compile_features(studio_audio PRIVATE cxx_std_17)
target_link_libraries(studio_audio PRIVATE oboe::oboe)
# NDK r28 already aligns 16 KB. Keep the requirement explicit.
target_link_options(studio_audio PRIVATE "-Wl,-z,max-page-size=16384")
