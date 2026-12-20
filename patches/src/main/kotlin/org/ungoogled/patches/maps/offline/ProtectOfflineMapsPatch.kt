package org.ungoogled.patches.maps.offline

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.ungoogled.patches.maps.ui.applicationStartHookPatch
import org.ungoogled.patches.maps.ui.sharedExtensionPatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS

private const val PROTECTOR = "Lorg/ungoogled/ui/OfflineProtector;"

internal object OfflineDbPathFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    strings = listOf("notLoggedInAccount", "gmm_offline-", "gmm_offline.db"),
)

@Suppress("unused")
val protectOfflineMapsPatch = bytecodePatch(
    name = "Protect offline maps",
    description = "Protects downloaded offline map files and caches the active offline map database path so Maps keeps offline maps accessible even when signed out or offline.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch)

    execute {
        OfflineDbPathFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val returns = instructions.indices
                .filter { instructions[it].opcode == Opcode.RETURN_OBJECT }
                .reversed()
            for (index in returns) {
                val reg = (instructions[index] as OneRegisterInstruction).registerA
                addInstructions(
                    index,
                    """
                        invoke-static { v$reg }, $PROTECTOR->resolveOfflineDb(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$reg
                    """,
                )
            }
        }
    }
}
