cmake_minimum_required(VERSION 3.18)
project(tkbhunspell CXX)

set(CMAKE_CXX_STANDARD 14)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

set(HUNSPELL_SRC "" CACHE PATH "Hunspell source tree")

if (NOT EXISTS "${HUNSPELL_SRC}/src/hunspell/hunspell.hxx")
    message(FATAL_ERROR "HUNSPELL_SRC must point at a Hunspell checkout")
endif()

set(HS ${HUNSPELL_SRC}/src/hunspell)

add_library(hunspell STATIC
    ${HS}/affentry.cxx
    ${HS}/affixmgr.cxx
    ${HS}/csutil.cxx
    ${HS}/filemgr.cxx
    ${HS}/hashmgr.cxx
    ${HS}/hunspell.cxx
    ${HS}/hunspelltrace.cxx
    ${HS}/hunzip.cxx
    ${HS}/phonet.cxx
    ${HS}/replist.cxx
    ${HS}/suggestmgr.cxx
)

target_include_directories(hunspell PUBLIC ${HS})
target_compile_definitions(hunspell PUBLIC HUNSPELL_STATIC NDEBUG)

target_compile_options(hunspell PRIVATE
    -Os
    -ffunction-sections
    -fdata-sections
    -fvisibility=hidden
    -w
)

add_library(tkbhunspell SHARED tkb_hunspell_jni.cpp)

target_link_libraries(tkbhunspell PRIVATE hunspell)

target_compile_options(tkbhunspell PRIVATE
    -Os
    -fvisibility=hidden
    -ffunction-sections
    -fdata-sections
)

target_link_options(tkbhunspell PRIVATE
    -Wl,--no-undefined
    -Wl,--gc-sections
    -Wl,-z,max-page-size=16384
)
