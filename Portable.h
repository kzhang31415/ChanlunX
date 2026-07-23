#ifndef __PORTABLE_H__
#define __PORTABLE_H__

/*
 * Cross-platform shims for the Tongdaxin / Dazhihui plugin ABI.
 * On Windows this maps to the usual Win32 types; on macOS/Linux it
 * provides compatible typedefs so the shared library can be built as
 * libChanlunX.dylib / libChanlunX.so and called from Java (JNA/JNI).
 */

#if defined(_WIN32)
#ifndef WIN32_LEAN_AND_MEAN
#define WIN32_LEAN_AND_MEAN
#endif
#include <windows.h>
#else
#ifdef __cplusplus
#include <cstdint>
#else
#include <stdint.h>
#endif

typedef int BOOL;
typedef unsigned char BYTE;
typedef unsigned short WORD;
typedef unsigned int DWORD;
typedef void *HANDLE;
typedef void *LPVOID;

#ifndef TRUE
#define TRUE 1
#endif
#ifndef FALSE
#define FALSE 0
#endif

#ifndef CALLBACK
#define CALLBACK
#endif
#ifndef WINAPI
#define WINAPI
#endif
#ifndef APIENTRY
#define APIENTRY
#endif
#endif

/* Shared-library export visibility */
#if defined(_WIN32)
#ifdef CHANLUNX_BUILD
#define CHANLUNX_API __declspec(dllexport)
#else
#define CHANLUNX_API __declspec(dllimport)
#endif
#else
#if defined(CHANLUNX_BUILD)
#define CHANLUNX_API __attribute__((visibility("default")))
#else
#define CHANLUNX_API
#endif
#endif

#endif /* __PORTABLE_H__ */
