#include <stdio.h>
#include <string.h>
#include "ChanlunZb.h"

int main(void)
{
    float high[] = {10.0f, 12.0f, 11.0f, 7.0f};
    float low[] = {9.0f, 8.0f, 7.0f, 6.0f};
    float out[4];
    float ignore = 0.0f;
    PluginTCalcFuncInfo *table = NULL;
    int i;

    memset(out, 0, sizeof(out));

    if (!RegisterTdxFunc(&table) || table == NULL)
    {
        fprintf(stderr, "RegisterTdxFunc failed\n");
        return 1;
    }

    if (table[0].nFuncMark != 1 || table[0].pCallFunc == NULL)
    {
        fprintf(stderr, "function table missing Func1\n");
        return 2;
    }

    if (!ChanlunCall(2, 4, out, high, low, &ignore))
    {
        fprintf(stderr, "ChanlunCall(2) failed\n");
        return 3;
    }

    Func1(4, out, high, low, &ignore);

    printf("ABI smoke OK; Func1 marks:");
    for (i = 0; i < 4; i++)
    {
        printf(" %g", out[i]);
    }
    printf("\n");
    return 0;
}
