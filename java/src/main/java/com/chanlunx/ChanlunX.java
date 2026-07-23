package com.chanlunx;

import com.sun.jna.Library;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;
import com.sun.jna.ptr.PointerByReference;

import java.util.Arrays;
import java.util.List;

/**
 * JNA bindings for libChanlunX.dylib / libChanlunX.so / ChanlunX.dll.
 *
 * <p>Build the native library first, then either put it on {@code java.library.path}
 * or pass an absolute path via {@link #load(String)}.
 */
public interface ChanlunX extends Library {

    /** Function table entry returned by {@link #RegisterTdxFunc}. */
    class PluginTCalcFuncInfo extends Structure {
        public short nFuncMark;
        public Pointer pCallFunc;

        public PluginTCalcFuncInfo() {
            super();
        }

        public PluginTCalcFuncInfo(Pointer p) {
            super(p);
            read();
        }

        @Override
        protected List<String> getFieldOrder() {
            return Arrays.asList("nFuncMark", "pCallFunc");
        }

        public static class ByReference extends PluginTCalcFuncInfo implements Structure.ByReference {
            public ByReference() {
                super();
            }

            public ByReference(Pointer p) {
                super(p);
            }
        }
    }

    boolean RegisterTdxFunc(PointerByReference pInfo);

    void Func1(int nCount, float[] pOut, float[] pHigh, float[] pLow, float[] pIgnore);

    void Func2(int nCount, float[] pOut, float[] pHigh, float[] pLow, float[] pIgnore);

    void Func3(int nCount, float[] pOut, float[] pIn, float[] pHigh, float[] pLow);

    void Func4(int nCount, float[] pOut, float[] pIn, float[] pHigh, float[] pLow);

    void Func5(int nCount, float[] pOut, float[] pIn, float[] pHigh, float[] pLow);

    void Func6(int nCount, float[] pOut, float[] pIn, float[] pHigh, float[] pLow);

    void Func7(int nCount, float[] pOut, float[] pIn, float[] pHigh, float[] pLow);

    void Func8(int nCount, float[] pOut, float[] pIn, float[] pHigh, float[] pLow);

    void Func9(int nCount, float[] pOut, float[] pIn, float[] pHigh, float[] pLow);

    boolean ChanlunCall(int nFuncMark, int nCount, float[] pOut, float[] a, float[] b, float[] c);

    static ChanlunX load() {
        // JNA maps "ChanlunX" -> libChanlunX.dylib on macOS, libChanlunX.so on Linux,
        // ChanlunX.dll on Windows.
        return Native.load("ChanlunX", ChanlunX.class);
    }

    static ChanlunX load(String absoluteLibraryPath) {
        return Native.load(absoluteLibraryPath, ChanlunX.class);
    }
}
