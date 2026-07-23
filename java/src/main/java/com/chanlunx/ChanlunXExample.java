package com.chanlunx;

import com.sun.jna.Pointer;
import com.sun.jna.ptr.PointerByReference;

/**
 * Minimal example: call standard Bi (Func2) then segment endpoints (Func3).
 *
 * <pre>
 *   # after building libChanlunX.dylib into build/
 *   export DYLD_LIBRARY_PATH=$PWD/build   # macOS
 *   # export LD_LIBRARY_PATH=$PWD/build   # Linux
 *   mvn -q -f java/pom.xml exec:java -Dexec.mainClass=com.chanlunx.ChanlunXExample
 * </pre>
 */
public final class ChanlunXExample {
    private ChanlunXExample() {
    }

    public static void main(String[] args) {
        ChanlunX lib = args.length > 0 ? ChanlunX.load(args[0]) : ChanlunX.load();

        PointerByReference tableRef = new PointerByReference();
        if (!lib.RegisterTdxFunc(tableRef)) {
            throw new IllegalStateException("RegisterTdxFunc failed");
        }
        Pointer table = tableRef.getValue();
        ChanlunX.PluginTCalcFuncInfo first = new ChanlunX.PluginTCalcFuncInfo(table);
        System.out.println("First table mark = " + first.nFuncMark);

        float[] high = {10f, 12f, 11f, 7f, 8f, 6f, 9f, 13f};
        float[] low = {9f, 8f, 7f, 6f, 5f, 4f, 7f, 10f};
        float[] ignore = {0f};
        float[] bi = new float[high.length];
        float[] duan = new float[high.length];

        // Preferred for Java: direct Func* or ChanlunCall dispatcher.
        lib.Func2(high.length, bi, high, low, ignore);
        lib.ChanlunCall(3, high.length, duan, bi, high, low);

        System.out.println("Bi2 marks:   " + java.util.Arrays.toString(bi));
        System.out.println("Duan marks:  " + java.util.Arrays.toString(duan));
    }
}
