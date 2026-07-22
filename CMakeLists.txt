cmake_minimum_required(VERSION 3.20)
project(ChanlunX VERSION 1.0 LANGUAGES CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)
set(CMAKE_CXX_EXTENSIONS OFF)

# Hide symbols by default on Unix; CHANLUNX_API marks exports.
if(NOT MSVC)
    set(CMAKE_CXX_VISIBILITY_PRESET hidden)
    set(CMAKE_VISIBILITY_INLINES_HIDDEN ON)
endif()

# ============================================================
# 1. 核心算法静态库：chanlunx_core
# ============================================================
set(CORE_SRCS
    Bi.cpp
    Duan.cpp
    ZhongShu.cpp
    KxianChuLi.cpp
    BiChuLi.cpp
)
add_library(chanlunx_core STATIC ${CORE_SRCS})
target_include_directories(chanlunx_core PUBLIC ${CMAKE_CURRENT_SOURCE_DIR})

# ============================================================
# 2. 共享库：ChanlunX
#    Windows -> ChanlunX.dll
#    macOS   -> libChanlunX.dylib
#    Linux   -> libChanlunX.so
# ============================================================
set(DLL_SRCS Main.cpp)
add_library(ChanlunX SHARED ${DLL_SRCS})
target_link_libraries(ChanlunX PRIVATE chanlunx_core)
target_compile_definitions(ChanlunX PRIVATE CHANLUNX_BUILD)
target_include_directories(ChanlunX PUBLIC ${CMAKE_CURRENT_SOURCE_DIR})

# Keep a stable Mach-O / ELF soname style name for Java System.load / JNA.
set_target_properties(ChanlunX PROPERTIES
    OUTPUT_NAME "ChanlunX"
    PREFIX "lib"
    WINDOWS_EXPORT_ALL_SYMBOLS OFF
)

if(APPLE)
    set_target_properties(ChanlunX PROPERTIES
        MACOSX_RPATH ON
        INSTALL_NAME_DIR "@rpath"
    )
endif()

# On Windows, Tongdaxin historically expects ChanlunX.dll (no lib prefix).
if(WIN32)
    set_target_properties(ChanlunX PROPERTIES PREFIX "")
endif()

# ============================================================
# 3. GoogleTest 测试框架 (FetchContent，无外部依赖)
# ============================================================
include(FetchContent)
FetchContent_Declare(
    googletest
    GIT_REPOSITORY https://github.com/google/googletest.git
    GIT_TAG v1.14.0
)
set(gtest_force_shared_crt ON CACHE BOOL "" FORCE)
FetchContent_MakeAvailable(googletest)

enable_testing()
add_executable(chanlunx_test tests/chanlunx_test.cpp ${CORE_SRCS})
target_include_directories(chanlunx_test PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})
target_link_libraries(chanlunx_test PRIVATE GTest::gtest_main)

include(GoogleTest)
gtest_discover_tests(chanlunx_test)

# ============================================================
# 4. Optional C smoke test against the shared library ABI
# ============================================================
add_executable(chanlunx_abi_smoke tests/chanlunx_abi_smoke.cpp)
target_include_directories(chanlunx_abi_smoke PRIVATE ${CMAKE_CURRENT_SOURCE_DIR})
target_link_libraries(chanlunx_abi_smoke PRIVATE ChanlunX)
add_test(NAME chanlunx_abi_smoke COMMAND chanlunx_abi_smoke)

# ============================================================
# MSVC: CRT 运行时选择
# - chanlunx_core / ChanlunX: /MT (插件自包含，不依赖宿主 CRT)
# - chanlunx_test: /MD (与 GoogleTest 动态 CRT 保持一致)
# ============================================================
if(MSVC)
    foreach(lib chanlunx_core ChanlunX)
        target_compile_options(${lib} PRIVATE /MT /utf-8)
    endforeach()
    target_compile_options(chanlunx_test PRIVATE /MD /utf-8)
endif()
