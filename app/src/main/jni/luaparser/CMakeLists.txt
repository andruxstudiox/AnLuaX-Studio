cmake_minimum_required(VERSION 3.22.1)

# Android NDK already provides jni.h — do not find_package(JNI)
include_directories(${CMAKE_CURRENT_SOURCE_DIR}/../lua)
include_directories(${CMAKE_CURRENT_SOURCE_DIR}/../luajava)

add_library(luaparser SHARED
        luaparser_jni.c
)

target_link_libraries(luaparser
        lua
        luajava
        log
)

target_include_directories(luaparser PRIVATE
        ${CMAKE_CURRENT_SOURCE_DIR}/../lua
        ${CMAKE_CURRENT_SOURCE_DIR}/../luajava
)

target_compile_options(luaparser PRIVATE
        -std=c11
        -O2
        -fPIC
        -DANDROID
        -Wall
        -Wno-unused-parameter
        -Wno-unused-function
        -Wno-unused-variable
)

target_link_options(luaparser PRIVATE
        -Wl,--build-id=sha1
        -Wl,--no-undefined
        -Wl,-z,noexecstack
        -Wl,-z,relro
        -Wl,-z,now
)
