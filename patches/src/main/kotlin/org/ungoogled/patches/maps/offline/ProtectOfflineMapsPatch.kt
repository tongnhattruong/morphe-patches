package org.ungoogled.patches.maps.offline

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import org.ungoogled.patches.maps.ui.applicationStartHookPatch
import org.ungoogled.patches.maps.ui.markPatched
import org.ungoogled.patches.maps.ui.sharedExtensionPatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS

private const val PROTECTOR = "Lorg/ungoogled/ui/OfflineProtector;"

@Suppress("unused")
val protectOfflineMapsPatch = bytecodePatch(
    name = "Protect offline maps",
    description = "Sets downloaded offline map files to read-only on startup so Google Maps cannot delete them when offline or when microG account verification fails.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch)

    execute {
        markPatched("protectOfflinePatched")
    }
}
