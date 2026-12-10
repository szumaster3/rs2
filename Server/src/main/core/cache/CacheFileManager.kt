package core.cache

import core.cache.misc.ContainersInformation
import core.tools.StringUtils
import java.nio.ByteBuffer

/**
 * @author Dragonkk
 */
class CacheFileManager(
    val cacheFile: CacheFile,
    val information: ContainersInformation,
) {
    private val filesData: Array<Array<ByteArray?>?> = arrayOfNulls(information.containers.size)
    val containersSize: Int get() = information.containers.size

    fun getFilesSize(containerId: Int): Int = information.containers.getOrNull(containerId)?.fileCapacity ?: -1

    fun validContainer(containerId: Int): Boolean = information.containers.getOrNull(containerId) != null

    fun validFile(containerId: Int, fileId: Int): Boolean =
        (information.containers.getOrNull(containerId)?.filesIndexes?.binarySearch(fileId) ?: -1) >= 0

    fun getFileIds(containerId: Int): IntArray? = information.containers.getOrNull(containerId)?.filesIndexes

    fun getArchiveId(name: String?): Int {
        if (name == null) return -1
        val hash = StringUtils.getNameHash(name)
        return information.containersIndexes.firstOrNull { information.containers[it]?.nameHash == hash } ?: -1
    }

    private fun loadFilesData(archiveId: Int, keys: IntArray?): Boolean {
        val container = information.containers.getOrNull(archiveId) ?: return false
        val data = cacheFile.getContainerUnpackedData(archiveId, keys) ?: return false
        val ids = container.filesIndexes
        if (ids.isEmpty()) return false
        val files = arrayOfNulls<ByteArray>(container.fileCapacity)
        if (ids.size == 1) {
            files[ids[0]] = data
        } else {
            if (data.isEmpty()) return false
            val chunks = data.last().toInt() and 0xFF
            val tableLength = chunks.toLong() * ids.size * 4
            if (chunks == 0 || tableLength > data.size - 1L) return false
            val table = data.size - 1 - tableLength.toInt()
            val buffer = ByteBuffer.wrap(data).apply { position(table) }
            val sizes = IntArray(ids.size)
            var total = 0L
            repeat(chunks) {
                var size = 0L
                for (file in ids.indices) {
                    size += buffer.int
                    if (size !in 0L..table.toLong() || total + size > table) return false
                    sizes[file] += size.toInt()
                    total += size
                }
            }
            if (total != table.toLong()) return false
            val contents = Array(ids.size) { ByteArray(sizes[it]) }
            sizes.fill(0)
            buffer.position(table)
            var position = 0
            repeat(chunks) {
                var size = 0
                for (file in ids.indices) {
                    size += buffer.int
                    data.copyInto(contents[file], sizes[file], position, position + size)
                    sizes[file] += size
                    position += size
                }
            }
            for (file in ids.indices) files[ids[file]] = contents[file]
        }
        filesData[archiveId] = files
        return true
    }
    @JvmOverloads
    @Synchronized
    fun getFileData(containerId: Int, fileId: Int, xteaKeys: IntArray? = null): ByteArray? {
        if (!validFile(containerId, fileId)) return null
        if (filesData[containerId]?.get(fileId) == null && !loadFilesData(containerId, xteaKeys)) return null
        val files = filesData[containerId]!!
        val data = files[fileId]
        if (information.containers[containerId]!!.filesIndexes.size == 1) {
            filesData[containerId] = null
        } else {
            files[fileId] = null
        }
        return data
    }
}
