package ru.ironlog.app.backup

import org.json.JSONObject

/** Versioned envelope. Database snapshot/restore must be implemented transactionally before release. */
object BackupEnvelope {
    const val FORMAT_VERSION = 1
    fun validate(json: String): JSONObject {
        val root = JSONObject(json)
        require(root.optInt("formatVersion", -1) == FORMAT_VERSION) { "Неподдерживаемая версия резервной копии" }
        require(root.has("exportedAt") && root.has("payload")) { "Файл резервной копии повреждён или неполон" }
        require(root.get("payload") is JSONObject) { "Некорректный раздел данных" }
        return root
    }
}
