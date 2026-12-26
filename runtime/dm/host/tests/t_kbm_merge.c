#include "../android/kbm_merge.h"
#include <assert.h>
#include <limits.h>
#include <stdio.h>
int main(void) {
    assert(kbm_axis(INT_MIN)==-32767);
    assert(kbm_axis(INT_MAX)==32767);
    assert(kbm_merge(9000,0)==9000);
    assert(kbm_merge(0,-9000)==-9000);
    assert(kbm_merge(9000,-10000)==-10000);
    assert(kbm_merge(-9000,1000)==-9000);
    assert(kbm_merge(9000,-9000)==9000);
    assert(kbm_merge(0,0)==0);
    puts("kbm_merge: 8 assertions passed");
}
