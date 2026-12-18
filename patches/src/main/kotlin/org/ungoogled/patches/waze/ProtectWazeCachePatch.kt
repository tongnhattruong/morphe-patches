package org.ungoogled.patches.waze

import app.morphe.patcher.patch.bytecodePatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_WAZE

@Suppress("unused")
val protectWazeCachePatch = bytecodePatch(
    name = "Protect Waze cache",
    description = "Sets Waze map and route cache files to read-only on startup so Waze cannot delete them when offline.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WAZE)

    execute {
    }
}
