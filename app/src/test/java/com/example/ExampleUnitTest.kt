package com.example

import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testVisualSearchRanking_exactBarcodeMatch() {
    val items = listOf(
        com.example.modules.baretur.data.model.MasterItem(
            sku = "SKU-001",
            barcode = "8991234567890",
            nama = "Mainan Dinosaurus T-Rex Hijau",
            kategori = "MAINAN"
        ),
        com.example.modules.baretur.data.model.MasterItem(
            sku = "SKU-002",
            barcode = "8999999999999",
            nama = "Buku Tulis Batik 38 Lembar",
            kategori = "ATK"
        )
    )

    val analysis = com.example.modules.baretur.util.VisualSearchAnalysis(
        detectedBarcode = "8991234567890",
        detectedProductName = "Dinosaurus",
        detectedCategory = "MAINAN",
        detectedKeywords = listOf("dinosaurus", "t-rex"),
        detectedColors = listOf("hijau")
    )

    val results = kotlinx.coroutines.runBlocking {
        com.example.modules.baretur.util.VisualSearchEngine.rankVisualMatches(analysis, items)
    }
    assertTrue("Harus menemukan setidaknya 1 item", results.isNotEmpty())
    assertEquals("Item pertama harus SKU-001", "SKU-001", results.first().item.sku)
    assertTrue("Skor kemiripan barcode harus sangat tinggi", results.first().similarityScore >= 90)
    assertTrue("Alasan cocok harus memuat barcode", results.first().matchReasons.any { it.contains("Barcode") })
  }

  @Test
  fun testVisualSearchRanking_keywordAndColorMatchWithoutBarcode() {
    val items = listOf(
        com.example.modules.baretur.data.model.MasterItem(
            sku = "SKU-BTL-01",
            barcode = "8991112223334",
            nama = "Botol Minum Tumbler Anak Pink",
            kategori = "HOUSEHOLD"
        ),
        com.example.modules.baretur.data.model.MasterItem(
            sku = "SKU-TAS-01",
            barcode = "8995556667778",
            nama = "Tas Ransel Sekolah Hitam",
            kategori = "FASHION"
        )
    )

    val analysis = com.example.modules.baretur.util.VisualSearchAnalysis(
        detectedBarcode = null,
        detectedProductName = "Botol Minum",
        detectedCategory = "HOUSEHOLD",
        detectedKeywords = listOf("botol", "minum", "tumbler"),
        detectedColors = listOf("pink")
    )

    val results = kotlinx.coroutines.runBlocking {
        com.example.modules.baretur.util.VisualSearchEngine.rankVisualMatches(analysis, items)
    }
    assertEquals("Hasil teratas harus botol minum", "SKU-BTL-01", results.first().item.sku)
    assertTrue("Skor harus tinggi karena nama, kategori dan warna cocok", results.first().similarityScore >= 70)
  }

  @Test
  fun testVisualSearchRanking_sku8017900000093_glockWaterGun() {
    val items = listOf(
        com.example.modules.baretur.data.model.MasterItem(
            sku = "8017900000093",
            barcode = "",
            nama = "0012 Glock Water Gun",
            kategori = "MAINAN"
        ),
        com.example.modules.baretur.data.model.MasterItem(
            sku = "8010000000591",
            barcode = "",
            nama = "1100 Water Gun",
            kategori = "MAINAN"
        ),
        com.example.modules.baretur.data.model.MasterItem(
            sku = "8010000000263",
            barcode = "",
            nama = "010D1/D2 Dinosaur Toy Gun",
            kategori = "MAINAN"
        ),
        com.example.modules.baretur.data.model.MasterItem(
            sku = "8010000001486",
            barcode = "",
            nama = "1062 Pistol Yugi",
            kategori = "MAINAN"
        )
    )

    val analysis = com.example.modules.baretur.util.VisualSearchAnalysis(
        detectedBarcode = null,
        detectedProductName = "Pistol Air 1911 / Water Gun",
        detectedCategory = "MAINAN",
        detectedKeywords = listOf("water gun", "pistol air", "glock", "1911", "gun", "tembakan air"),
        detectedOcrTexts = listOf("1911", "OPS-M.R.P CAL.45", "12CM", "13.5CM", "3 POIN")
    )

    val results = kotlinx.coroutines.runBlocking {
        com.example.modules.baretur.util.VisualSearchEngine.rankVisualMatches(analysis, items)
    }
    assertTrue("Hasil tidak boleh kosong", results.isNotEmpty())
    assertEquals("Hasil pertama harus SKU 8017900000093 (0012 Glock Water Gun)", "8017900000093", results.first().item.sku)
    assertTrue("Skor kemiripan harus sangat tinggi (>= 80%)", results.first().similarityScore >= 80)
    assertTrue("Alasan cocok harus menyebutkan model/kata", results.first().matchReasons.any { it.contains("WATER GUN") || it.contains("GLOCK") })
  }

  @Test
  fun testVisualSearchRanking_sku8021200000005_prettyDoll() {
    val items = listOf(
        com.example.modules.baretur.data.model.MasterItem(
            sku = "8021200000005",
            barcode = "6920243175386",
            nama = "17538 Preety Doll",
            kategori = "MAINAN"
        ),
        com.example.modules.baretur.data.model.MasterItem(
            sku = "8020000000616",
            barcode = "",
            nama = "0019 Toys 19 Inch Doll",
            kategori = "MAINAN"
        )
    )

    val analysis = com.example.modules.baretur.util.VisualSearchAnalysis(
        detectedBarcode = null,
        detectedProductName = "Preety Doll 11\"",
        detectedCategory = "MAINAN",
        detectedKeywords = listOf("doll", "pretty", "barbie", "boneka"),
        detectedOcrTexts = listOf("PREMIUM TOYS", "TOYS 11\" DOLL", "Pr-17538", "Love Pretty", "Solid Moving Joint", "Rp: 24.500", "QTY: 96")
    )

    val results = kotlinx.coroutines.runBlocking {
        com.example.modules.baretur.util.VisualSearchEngine.rankVisualMatches(analysis, items)
    }
    assertTrue("Hasil tidak boleh kosong", results.isNotEmpty())
    assertEquals("Hasil pertama harus SKU 8021200000005 (17538 Preety Doll)", "8021200000005", results.first().item.sku)
    assertTrue("Skor harus >= 90%", results.first().similarityScore >= 90)
    assertTrue("Harus mencocokkan kode model 17538", results.first().matchReasons.any { it.contains("17538") })
  }

  @Test
  fun testVisualSearchRanking_sku8011700000335_policeGunSet() {
    val items = listOf(
        com.example.modules.baretur.data.model.MasterItem(
            sku = "8011700000335",
            barcode = "",
            nama = "1551 Police Gun Set SJT",
            kategori = "MAINAN"
        ),
        com.example.modules.baretur.data.model.MasterItem(
            sku = "8010000001000",
            barcode = "",
            nama = "Pistol Polisi Biasa",
            kategori = "MAINAN"
        )
    )

    val analysis = com.example.modules.baretur.util.VisualSearchAnalysis(
        detectedBarcode = null,
        detectedProductName = "Special Weapon and Tactics Gun Set",
        detectedCategory = "MAINAN",
        detectedKeywords = listOf("police", "polisi", "gun", "tactics", "weapon"),
        detectedOcrTexts = listOf("Special Weapon and Tactics", "DT 1551", "RP 9.075", "SNI")
    )

    val results = kotlinx.coroutines.runBlocking {
        com.example.modules.baretur.util.VisualSearchEngine.rankVisualMatches(analysis, items)
    }
    assertTrue("Hasil tidak boleh kosong", results.isNotEmpty())
    assertEquals("Hasil pertama harus SKU 8011700000335 (1551 Police Gun Set SJT)", "8011700000335", results.first().item.sku)
    assertTrue("Skor harus >= 90%", results.first().similarityScore >= 90)
    assertTrue("Harus mencocokkan kode model 1551", results.first().matchReasons.any { it.contains("1551") })
  }

  @Test
  fun testVisualSearchRanking_sku8053200000008_backpackBBag() {
    val items = listOf(
        com.example.modules.baretur.data.model.MasterItem(
            sku = "8053200000008",
            barcode = "",
            nama = "10461 Rsl ABG Polos B Bag Co",
            kategori = "FASHION"
        ),
        com.example.modules.baretur.data.model.MasterItem(
            sku = "8053200000013",
            barcode = "",
            nama = "10448 Rsl ABG Polos B Bag Co",
            kategori = "FASHION"
        )
    )

    val analysis = com.example.modules.baretur.util.VisualSearchAnalysis(
        detectedBarcode = null,
        detectedProductName = "Backpack B Bag",
        detectedCategory = "FASHION",
        detectedKeywords = listOf("backpack", "ransel", "tas", "b bag", "abg"),
        detectedOcrTexts = listOf("10461", "Authentic B BAG", "BEST SELECTION")
    )

    val results = kotlinx.coroutines.runBlocking {
        com.example.modules.baretur.util.VisualSearchEngine.rankVisualMatches(analysis, items)
    }
    assertTrue("Hasil tidak boleh kosong", results.isNotEmpty())
    assertEquals("Hasil pertama harus SKU 8053200000008 (10461 Rsl ABG Polos B Bag Co)", "8053200000008", results.first().item.sku)
    assertTrue("Skor harus >= 90%", results.first().similarityScore >= 90)
    assertTrue("Harus mencocokkan nomor 10461", results.first().matchReasons.any { it.contains("10461") })
  }

  @Test
  fun testVisualSearchRanking_sku8040000000691_guitarLittleBand() {
    val items = listOf(
        com.example.modules.baretur.data.model.MasterItem(
            sku = "8040000000691",
            barcode = "",
            nama = "06 Gitar Little Band",
            kategori = "MAINAN"
        ),
        com.example.modules.baretur.data.model.MasterItem(
            sku = "8040000000881",
            barcode = "",
            nama = "109H-3 Guitar Electronic",
            kategori = "MAINAN"
        )
    )

    val analysis = com.example.modules.baretur.util.VisualSearchAnalysis(
        detectedBarcode = null,
        detectedProductName = "Gitar Little Band Mainan",
        detectedCategory = "MAINAN",
        detectedKeywords = listOf("gitar", "guitar", "little band", "little bands", "musik"),
        detectedOcrTexts = listOf("Little Bands", "12.000/pcs", "SNI")
    )

    val results = kotlinx.coroutines.runBlocking {
        com.example.modules.baretur.util.VisualSearchEngine.rankVisualMatches(analysis, items)
    }
    assertTrue("Hasil tidak boleh kosong", results.isNotEmpty())
    assertEquals("Hasil pertama harus SKU 8040000000691 (06 Gitar Little Band)", "8040000000691", results.first().item.sku)
    assertTrue("Skor harus >= 85%", results.first().similarityScore >= 85)
    assertTrue("Harus mencocokkan model LITTLE BAND", results.first().matchReasons.any { it.contains("LITTLE BAND") })
  }
}
