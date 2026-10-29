package com.example.modules.pi.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class StoreInfo(
    @Json(name = "namaToko") val namaToko: String,
    @Json(name = "kodeToko") val kodeToko: String? = null
)

@JsonClass(generateAdapter = true)
data class MasterTokoResponse(
    @Json(name = "ok") val ok: Boolean = false,
    @Json(name = "stores") val stores: List<StoreInfo> = emptyList(),
    @Json(name = "message") val message: String? = null
)

@JsonClass(generateAdapter = true)
data class HistoryItem(
    @Json(name = "idPi") val idPi: String,
    @Json(name = "waktuSimpan") val waktuSimpan: String? = null,
    @Json(name = "tanggalPi") val tanggalPi: String? = null,
    @Json(name = "kodeToko") val kodeToko: String? = null,
    @Json(name = "namaToko") val namaToko: String? = null,
    @Json(name = "groupPi") val groupPi: String? = null,
    @Json(name = "canEdit") val canEdit: Boolean = true,
    @Json(name = "reportUrl") val reportUrl: String? = null
)

@JsonClass(generateAdapter = true)
data class HistoryResponse(
    @Json(name = "ok") val ok: Boolean = false,
    @Json(name = "records") val records: List<HistoryItem> = emptyList(),
    @Json(name = "message") val message: String? = null
)

@JsonClass(generateAdapter = true)
data class ChecklistItem(
    @Json(name = "no") val no: String = "",
    @Json(name = "uraian") val uraian: String = "",
    @Json(name = "dueDate") val dueDate: String = "",
    @Json(name = "target") val target: String = "100%",
    @Json(name = "realisasi") val realisasi: String = "100%",
    @Json(name = "keterangan") val keterangan: String = "Done",
    @Json(name = "kind") val kind: String = "task" // "section" or "task"
)

@JsonClass(generateAdapter = true)
data class TableData(
    @Json(name = "index") val index: Int,
    @Json(name = "title") val title: String,
    @Json(name = "rows") val rows: List<List<String>> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ChecklistRowsPayload(
    @Json(name = "sebelum") val sebelum: List<ChecklistItem> = emptyList(),
    @Json(name = "saat") val saat: List<ChecklistItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ChecklistPercentagesPayload(
    @Json(name = "sebelum") val sebelum: String = "95%",
    @Json(name = "saat") val saat: String = "97%"
)

@JsonClass(generateAdapter = true)
data class PhotosPayload(
    @Json(name = "stokBuffer1") val stokBuffer1: String = "",
    @Json(name = "stokBuffer2") val stokBuffer2: String = "",
    @Json(name = "stokDisplay1") val stokDisplay1: String = "",
    @Json(name = "stokDisplay2") val stokDisplay2: String = "",
    @Json(name = "logo") val logo: String = ""
)

@JsonClass(generateAdapter = true)
data class ExtraControl(
    @Json(name = "key") val key: String,
    @Json(name = "label") val label: String,
    @Json(name = "value") val value: String
)

@JsonClass(generateAdapter = true)
data class PiPayload(
    @Json(name = "idPi") val idPi: String,
    @Json(name = "judul") val judul: String = "BERITA ACARA PHYSICAL INVENTORY (PI)",
    @Json(name = "waktuClient") val waktuClient: String,
    @Json(name = "namaToko") val namaToko: String,
    @Json(name = "tglPiDisplay") val tglPiDisplay: String,
    @Json(name = "periodeDisplay") val periodeDisplay: String,
    @Json(name = "selisih") val selisih: String,
    @Json(name = "fields") val fields: Map<String, String>,
    @Json(name = "extraControls") val extraControls: List<ExtraControl> = emptyList(),
    @Json(name = "tables") val tables: List<TableData> = emptyList(),
    @Json(name = "checklistRows") val checklistRows: ChecklistRowsPayload,
    @Json(name = "checklistPercentages") val checklistPercentages: ChecklistPercentagesPayload,
    @Json(name = "photos") val photos: PhotosPayload,
    @Json(name = "tabelGlobal") val tabelGlobal: TableData,
    @Json(name = "checklistSebelum") val checklistSebelum: TableData,
    @Json(name = "checklistSaat") val checklistSaat: TableData,
    @Json(name = "laporanStok") val laporanStok: TableData,
    @Json(name = "catatan") val catatan: String
)

@JsonClass(generateAdapter = true)
data class DetailResponse(
    @Json(name = "ok") val ok: Boolean = false,
    @Json(name = "data") val data: PiPayload? = null,
    @Json(name = "message") val message: String? = null
)
