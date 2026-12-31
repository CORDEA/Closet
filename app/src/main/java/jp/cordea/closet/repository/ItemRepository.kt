package jp.cordea.closet.repository

import jp.cordea.closet.data.Item
import jp.cordea.closet.data.ItemType
import jp.cordea.closet.data.local.ItemDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Items as the app uses them. [Item.imagePath] is an absolute path here;
 * the database holds the file name only (see [ThumbnailRepository.toStoredPath]).
 */
@Singleton
class ItemRepository @Inject constructor(
    private val dao: ItemDao,
    private val thumbnailRepository: ThumbnailRepository
) {
    suspend fun findAll(): List<Item> = withContext(Dispatchers.IO) {
        dao.findAll().map { it.fromStored() }
    }

    /** Items whose title contains [query], literally: `%` and `_` are not wildcards. */
    suspend fun findBy(query: String, types: Set<ItemType>, tags: Set<String>): List<Item> =
        withContext(Dispatchers.IO) {
            // No type selected means no type filter. `type IN ()` would match no row.
            val items = dao.findBy(
                "%${query.escapeLike()}%",
                types.ifEmpty { ItemType.entries.toSet() }
            )
            items.filter { it.tags.containsAll(tags) }.map { it.fromStored() }
        }

    suspend fun find(id: String): Item = withContext(Dispatchers.IO) { dao.find(id).fromStored() }

    suspend fun insert(item: Item) = withContext(Dispatchers.IO) { dao.insert(item.toStored()) }

    suspend fun update(item: Item) = withContext(Dispatchers.IO) { dao.update(item.toStored()) }

    suspend fun delete(id: String) = withContext(Dispatchers.IO) { dao.delete(id) }

    private fun Item.toStored() = copy(imagePath = thumbnailRepository.toStoredPath(imagePath))

    private fun Item.fromStored() = copy(imagePath = thumbnailRepository.resolve(imagePath))
}

/** Escapes a LIKE pattern for `ESCAPE '\'`. */
private fun String.escapeLike(): String =
    replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")
