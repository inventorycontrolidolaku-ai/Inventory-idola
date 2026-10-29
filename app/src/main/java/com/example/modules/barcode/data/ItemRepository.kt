package com.example.modules.barcode.data

import kotlinx.coroutines.flow.Flow

class ItemRepository(
    private val itemDao: ItemDao,
    private val gasService: GoogleAppsScriptService = GoogleAppsScriptService()
) {
    fun getAllItems(): Flow<List<Item>> = itemDao.getAllItems()

    fun searchItems(query: String): Flow<List<Item>> = itemDao.searchItems(query)

    suspend fun getItemBySku(sku: String): Item? = itemDao.getItemBySku(sku)

    suspend fun getItemByBarcode(barcode: String): Item? = itemDao.getItemByBarcode(barcode)

    suspend fun getItemByBarcodeOrSku(code: String): Item? = itemDao.getItemByBarcodeOrSku(code)

    suspend fun getItemById(id: Long): Item? = itemDao.getItemById(id)

    suspend fun insertItem(item: Item): Long = itemDao.insertItem(item)

    suspend fun insertItems(items: List<Item>): List<Long> = itemDao.insertItems(items)

    suspend fun updateItem(item: Item) = itemDao.updateItem(item)

    suspend fun deleteItem(item: Item) = itemDao.deleteItem(item)

    suspend fun syncFromGas(endpoint: String = GoogleAppsScriptService.DEFAULT_ENDPOINT): Result<Int> {
        val result = gasService.getMasterBarang(endpoint)
        return result.map { remoteItems ->
            val localItems = remoteItems.map { r ->
                Item(
                    sku = r.sku,
                    barcode = r.barcode,
                    name = r.nama,
                    price = r.harga,
                    category = "Gas Sync"
                )
            }
            itemDao.insertItems(localItems).size
        }
    }
}
