package com.ufo.dossier.core.assets

import com.ufo.dossier.resources.Res
import com.ufo.dossier.resources.artifact_apg73_jam_log
import com.ufo.dossier.resources.artifact_atflir_gimbal
import com.ufo.dossier.resources.artifact_bridge_seismograph
import com.ufo.dossier.resources.artifact_burn_ring_soil
import com.ufo.dossier.resources.artifact_cattle_tag
import com.ufo.dossier.resources.artifact_cec_relay
import com.ufo.dossier.resources.artifact_custody_receipt
import com.ufo.dossier.resources.artifact_encrypted_floppy
import com.ufo.dossier.resources.artifact_flight_manifest
import com.ufo.dossier.resources.artifact_geiger_spike
import com.ufo.dossier.resources.artifact_gofast_ir_frame
import com.ufo.dossier.resources.artifact_gun_camera_still
import com.ufo.dossier.resources.artifact_implant_xray
import com.ufo.dossier.resources.artifact_metamaterial_shard
import com.ufo.dossier.resources.artifact_phosphor_scales
import com.ufo.dossier.resources.artifact_radar_tape
import com.ufo.dossier.resources.artifact_redacted_memo
import com.ufo.dossier.resources.artifact_river_radar
import com.ufo.dossier.resources.artifact_silverwing_cipher
import com.ufo.dossier.resources.artifact_spy1_track_plot
import com.ufo.dossier.resources.portrait_aerospace_engineer
import com.ufo.dossier.resources.portrait_bridge_inspector
import com.ufo.dossier.resources.portrait_cmdr_callahan
import com.ufo.dossier.resources.portrait_cpo_delgado
import com.ufo.dossier.resources.portrait_fighter_pilot
import com.ufo.dossier.resources.portrait_local_journalist
import com.ufo.dossier.resources.portrait_man_in_black
import com.ufo.dossier.resources.portrait_mi6_liaison
import com.ufo.dossier.resources.portrait_project_director
import com.ufo.dossier.resources.portrait_radar_operator
import com.ufo.dossier.resources.portrait_rancher
import com.ufo.dossier.resources.portrait_sheriff
import com.ufo.dossier.resources.portrait_victor_sloane
import com.ufo.dossier.resources.portrait_whistleblower
import com.ufo.dossier.resources.scene_arroyo_freeze_frame
import com.ufo.dossier.resources.scene_crash_perimeter
import com.ufo.dossier.resources.scene_desert_hangar
import com.ufo.dossier.resources.scene_dm_hangar9_freeze
import com.ufo.dossier.resources.scene_dm_motel_freeze
import com.ufo.dossier.resources.scene_dm_pasture_freeze
import com.ufo.dossier.resources.scene_forest_clearing
import com.ufo.dossier.resources.scene_h18_bunker_freeze
import com.ufo.dossier.resources.scene_h18_tarmac_freeze
import com.ufo.dossier.resources.scene_nimitz_cover
import com.ufo.dossier.resources.scene_nm_cic_freeze
import com.ufo.dossier.resources.scene_nm_deck_freeze
import com.ufo.dossier.resources.scene_nm_ready_room_freeze
import com.ufo.dossier.resources.scene_point_pleasant_cover
import com.ufo.dossier.resources.scene_pp_bridge_freeze
import com.ufo.dossier.resources.scene_pp_newsroom_freeze
import com.ufo.dossier.resources.scene_pp_tnt_freeze
import com.ufo.dossier.resources.scene_rc_bunker_freeze
import com.ufo.dossier.resources.scene_rc_east_gate_freeze
import com.ufo.dossier.resources.scene_rc_forest_freeze
import org.jetbrains.compose.resources.DrawableResource

enum class AssetKind {
    PORTRAIT,
    ARTIFACT,
    SCENE,
}

/**
 * Exhaustive registry mapping all 54 bundled WebP assets to their Compose Multiplatform
 * [DrawableResource] with deterministic fallback resolution.
 */
enum class DossierAsset(
    val key: String,
    val displayName: String,
    val kind: AssetKind,
    val resource: DrawableResource,
) {
    // Portraits (14)
    PORTRAIT_AEROSPACE_ENGINEER(
        key = "portrait_aerospace_engineer",
        displayName = "Aerospace Engineer",
        kind = AssetKind.PORTRAIT,
        resource = Res.drawable.portrait_aerospace_engineer,
    ),
    PORTRAIT_BRIDGE_INSPECTOR(
        key = "portrait_bridge_inspector",
        displayName = "Bridge Inspector",
        kind = AssetKind.PORTRAIT,
        resource = Res.drawable.portrait_bridge_inspector,
    ),
    PORTRAIT_CMDR_CALLAHAN(
        key = "portrait_cmdr_callahan",
        displayName = "Carrier Strike Fighter Pilot",
        kind = AssetKind.PORTRAIT,
        resource = Res.drawable.portrait_cmdr_callahan,
    ),
    PORTRAIT_CPO_DELGADO(
        key = "portrait_cpo_delgado",
        displayName = "Aegis Radar Chief",
        kind = AssetKind.PORTRAIT,
        resource = Res.drawable.portrait_cpo_delgado,
    ),
    PORTRAIT_FIGHTER_PILOT(
        key = "portrait_fighter_pilot",
        displayName = "Fighter Pilot",
        kind = AssetKind.PORTRAIT,
        resource = Res.drawable.portrait_fighter_pilot,
    ),
    PORTRAIT_LOCAL_JOURNALIST(
        key = "portrait_local_journalist",
        displayName = "Local Journalist",
        kind = AssetKind.PORTRAIT,
        resource = Res.drawable.portrait_local_journalist,
    ),
    PORTRAIT_MAN_IN_BLACK(
        key = "portrait_man_in_black",
        displayName = "Unidentified Liaison",
        kind = AssetKind.PORTRAIT,
        resource = Res.drawable.portrait_man_in_black,
    ),
    PORTRAIT_MI6_LIAISON(
        key = "portrait_mi6_liaison",
        displayName = "MI6 Liaison",
        kind = AssetKind.PORTRAIT,
        resource = Res.drawable.portrait_mi6_liaison,
    ),
    PORTRAIT_PROJECT_DIRECTOR(
        key = "portrait_project_director",
        displayName = "Project Director",
        kind = AssetKind.PORTRAIT,
        resource = Res.drawable.portrait_project_director,
    ),
    PORTRAIT_RADAR_OPERATOR(
        key = "portrait_radar_operator",
        displayName = "NORAD Radar Operator",
        kind = AssetKind.PORTRAIT,
        resource = Res.drawable.portrait_radar_operator,
    ),
    PORTRAIT_RANCHER(
        key = "portrait_rancher",
        displayName = "Desert Rancher",
        kind = AssetKind.PORTRAIT,
        resource = Res.drawable.portrait_rancher,
    ),
    PORTRAIT_SHERIFF(
        key = "portrait_sheriff",
        displayName = "County Sheriff",
        kind = AssetKind.PORTRAIT,
        resource = Res.drawable.portrait_sheriff,
    ),
    PORTRAIT_VICTOR_SLOANE(
        key = "portrait_victor_sloane",
        displayName = "Pentagon Access Liaison",
        kind = AssetKind.PORTRAIT,
        resource = Res.drawable.portrait_victor_sloane,
    ),
    PORTRAIT_WHISTLEBLOWER(
        key = "portrait_whistleblower",
        displayName = "Program Whistleblower",
        kind = AssetKind.PORTRAIT,
        resource = Res.drawable.portrait_whistleblower,
    ),

    // Artifacts (20)
    ARTIFACT_APG73_JAM_LOG(
        key = "artifact_apg73_jam_log",
        displayName = "APG-73 Jamming Printout",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_apg73_jam_log,
    ),
    ARTIFACT_ATFLIR_GIMBAL(
        key = "artifact_atflir_gimbal",
        displayName = "ATFLIR Targeting-Pod Cartridge",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_atflir_gimbal,
    ),
    ARTIFACT_BRIDGE_SEISMOGRAPH(
        key = "artifact_bridge_seismograph",
        displayName = "Silver Bridge Strain Seismograph",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_bridge_seismograph,
    ),
    ARTIFACT_BURN_RING_SOIL(
        key = "artifact_burn_ring_soil",
        displayName = "Vitrified Soil Sample",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_burn_ring_soil,
    ),
    ARTIFACT_CATTLE_TAG(
        key = "artifact_cattle_tag",
        displayName = "Irradiated Livestock Tag",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_cattle_tag,
    ),
    ARTIFACT_CEC_RELAY(
        key = "artifact_cec_relay",
        displayName = "CEC Encrypted Data Relay",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_cec_relay,
    ),
    ARTIFACT_CUSTODY_RECEIPT(
        key = "artifact_custody_receipt",
        displayName = "Wiped SPY-1 Custody Receipt",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_custody_receipt,
    ),
    ARTIFACT_ENCRYPTED_FLOPPY(
        key = "artifact_encrypted_floppy",
        displayName = "Encrypted 3.5\" Floppy",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_encrypted_floppy,
    ),
    ARTIFACT_FLIGHT_MANIFEST(
        key = "artifact_flight_manifest",
        displayName = "JANET Flight Manifest",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_flight_manifest,
    ),
    ARTIFACT_GEIGER_SPIKE(
        key = "artifact_geiger_spike",
        displayName = "Geiger Dosimeter Log",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_geiger_spike,
    ),
    ARTIFACT_GOFAST_IR_FRAME(
        key = "artifact_gofast_ir_frame",
        displayName = "Go Fast Infrared Frame",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_gofast_ir_frame,
    ),
    ARTIFACT_GUN_CAMERA_STILL(
        key = "artifact_gun_camera_still",
        displayName = "HUD Gun-Camera Still",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_gun_camera_still,
    ),
    ARTIFACT_IMPLANT_XRAY(
        key = "artifact_implant_xray",
        displayName = "Subdermal Implant X-Ray",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_implant_xray,
    ),
    ARTIFACT_METAMATERIAL_SHARD(
        key = "artifact_metamaterial_shard",
        displayName = "Bi/Mg Metamaterial Shard",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_metamaterial_shard,
    ),
    ARTIFACT_PHOSPHOR_SCALES(
        key = "artifact_phosphor_scales",
        displayName = "Bioluminescent Phosphor Scales",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_phosphor_scales,
    ),
    ARTIFACT_RADAR_TAPE(
        key = "artifact_radar_tape",
        displayName = "NORAD 9-Track Radar Reel",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_radar_tape,
    ),
    ARTIFACT_REDACTED_MEMO(
        key = "artifact_redacted_memo",
        displayName = "Redacted MJ-12 Directive",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_redacted_memo,
    ),
    ARTIFACT_RIVER_RADAR(
        key = "artifact_river_radar",
        displayName = "Ohio Valley Radar Plot",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_river_radar,
    ),
    ARTIFACT_SILVERWING_CIPHER(
        key = "artifact_silverwing_cipher",
        displayName = "Project Silverwing Cipher Case",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_silverwing_cipher,
    ),
    ARTIFACT_SPY1_TRACK_PLOT(
        key = "artifact_spy1_track_plot",
        displayName = "SPY-1B Track Plot",
        kind = AssetKind.ARTIFACT,
        resource = Res.drawable.artifact_spy1_track_plot,
    ),

    // Scenes (20)
    SCENE_ARROYO_FREEZE_FRAME(
        key = "scene_arroyo_freeze_frame",
        displayName = "Arroyo Seco Freeze-Frame",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_arroyo_freeze_frame,
    ),
    SCENE_CRASH_PERIMETER(
        key = "scene_crash_perimeter",
        displayName = "Crash Perimeter",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_crash_perimeter,
    ),
    SCENE_DESERT_HANGAR(
        key = "scene_desert_hangar",
        displayName = "Sector 4 Desert Hangar",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_desert_hangar,
    ),
    SCENE_DM_HANGAR9_FREEZE(
        key = "scene_dm_hangar9_freeze",
        displayName = "Sandia Hangar 9 Freeze-Frame",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_dm_hangar9_freeze,
    ),
    SCENE_DM_MOTEL_FREEZE(
        key = "scene_dm_motel_freeze",
        displayName = "Chama Motel War Room Freeze-Frame",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_dm_motel_freeze,
    ),
    SCENE_DM_PASTURE_FREEZE(
        key = "scene_dm_pasture_freeze",
        displayName = "Boone Ranch Pasture Freeze-Frame",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_dm_pasture_freeze,
    ),
    SCENE_FOREST_CLEARING(
        key = "scene_forest_clearing",
        displayName = "Forest Clearing",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_forest_clearing,
    ),
    SCENE_H18_BUNKER_FREEZE(
        key = "scene_h18_bunker_freeze",
        displayName = "Sub-Level 3 Bunker Freeze-Frame",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_h18_bunker_freeze,
    ),
    SCENE_H18_TARMAC_FREEZE(
        key = "scene_h18_tarmac_freeze",
        displayName = "Hangar 18 Tarmac Freeze-Frame",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_h18_tarmac_freeze,
    ),
    SCENE_NIMITZ_COVER(
        key = "scene_nimitz_cover",
        displayName = "USS Nimitz & Tic Tac",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_nimitz_cover,
    ),
    SCENE_NM_CIC_FREEZE(
        key = "scene_nm_cic_freeze",
        displayName = "Princeton Aegis CIC Freeze-Frame",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_nm_cic_freeze,
    ),
    SCENE_NM_DECK_FREEZE(
        key = "scene_nm_deck_freeze",
        displayName = "Nimitz Flight Deck Freeze-Frame",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_nm_deck_freeze,
    ),
    SCENE_NM_READY_ROOM_FREEZE(
        key = "scene_nm_ready_room_freeze",
        displayName = "Nimitz Ready Room Freeze-Frame",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_nm_ready_room_freeze,
    ),
    SCENE_POINT_PLEASANT_COVER(
        key = "scene_point_pleasant_cover",
        displayName = "Silver Bridge & TNT Area",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_point_pleasant_cover,
    ),
    SCENE_PP_BRIDGE_FREEZE(
        key = "scene_pp_bridge_freeze",
        displayName = "Silver Bridge North Tower Freeze-Frame",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_pp_bridge_freeze,
    ),
    SCENE_PP_NEWSROOM_FREEZE(
        key = "scene_pp_newsroom_freeze",
        displayName = "Point Pleasant Newsroom Freeze-Frame",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_pp_newsroom_freeze,
    ),
    SCENE_PP_TNT_FREEZE(
        key = "scene_pp_tnt_freeze",
        displayName = "TNT Igloo 4 Freeze-Frame",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_pp_tnt_freeze,
    ),
    SCENE_RC_BUNKER_FREEZE(
        key = "scene_rc_bunker_freeze",
        displayName = "Bentwaters Bunker Freeze-Frame",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_rc_bunker_freeze,
    ),
    SCENE_RC_EAST_GATE_FREEZE(
        key = "scene_rc_east_gate_freeze",
        displayName = "East Gate Checkpoint Freeze-Frame",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_rc_east_gate_freeze,
    ),
    SCENE_RC_FOREST_FREEZE(
        key = "scene_rc_forest_freeze",
        displayName = "Rendlesham Forest Freeze-Frame",
        kind = AssetKind.SCENE,
        resource = Res.drawable.scene_rc_forest_freeze,
    ),
}

object DossierAssetRegistry {
    private val byKey: Map<String, DossierAsset> = DossierAsset.entries.associateBy { it.key }

    val allKeys: List<String> = DossierAsset.entries.map { it.key }
    val portraitKeys: List<String> =
        DossierAsset.entries.filter { it.kind == AssetKind.PORTRAIT }.map { it.key }
    val artifactKeys: List<String> =
        DossierAsset.entries.filter { it.kind == AssetKind.ARTIFACT }.map { it.key }
    val sceneKeys: List<String> =
        DossierAsset.entries.filter { it.kind == AssetKind.SCENE }.map { it.key }

    fun findOrFallback(key: String?, fallback: DossierAsset = DossierAsset.ARTIFACT_REDACTED_MEMO): DossierAsset {
        if (key.isNullOrBlank()) return fallback
        return byKey[key.trim().lowercase()] ?: fallback
    }

    fun resolve(key: String?, fallback: DossierAsset = DossierAsset.ARTIFACT_REDACTED_MEMO): DrawableResource =
        findOrFallback(key, fallback).resource

    fun resolveScene(key: String?): DrawableResource = resolve(key, fallback = DossierAsset.SCENE_DESERT_HANGAR)

    fun resolvePortrait(key: String?): DrawableResource = resolve(key, fallback = DossierAsset.PORTRAIT_RADAR_OPERATOR)

    fun resolveArtifact(key: String?): DrawableResource = resolve(key, fallback = DossierAsset.ARTIFACT_REDACTED_MEMO)
}
