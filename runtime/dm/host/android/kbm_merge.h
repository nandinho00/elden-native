#pragma once
#include <stdint.h>
#include <stdlib.h>
/* Both sources use the same signed range. The strongest deflection wins,
 * just as the existing HID path merges physical pads and touch. */
static inline int32_t kbm_axis(int32_t v) {
    return v < -32767 ? -32767 : v > 32767 ? 32767 : v;
}
static inline int32_t kbm_merge(int32_t touch, int32_t kbm) {
    touch = kbm_axis(touch); kbm = kbm_axis(kbm);
    return abs(kbm) > abs(touch) ? kbm : touch;
}
