package core.cache.misc

class FilesContainer : Container() {
    var filesIndexes = IntArray(0)
    val fileCapacity: Int get() = (filesIndexes.lastOrNull() ?: -1) + 1
}
