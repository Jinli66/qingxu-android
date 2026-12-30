package com.qingxu.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.qingxu.app.domain.BackgroundTarget
import com.qingxu.app.domain.CropMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

class BackgroundRepository(
    private val context: Context,
    private val settingsStore: SettingsStore,
) {
    private val directory: File = File(context.filesDir, "backgrounds").also { it.mkdirs() }

    fun appliedFile(target: BackgroundTarget): File = File(directory, "${target.key}_background.img")

    fun previewFile(target: BackgroundTarget): File = File(directory, "${target.key}_preview.img")

    fun hasPending(target: BackgroundTarget): Boolean = previewFile(target).isFile

    suspend fun readFromUri(uri: Uri): Result<ByteArray> = withContext(Dispatchers.IO) {
        runCatching {
            val input = context.contentResolver.openInputStream(uri)
                ?: error("无法读取所选图片")
            input.use { readLimited(it) }
        }
    }

    suspend fun downloadFromUrl(rawUrl: String): Result<ByteArray> = withContext(Dispatchers.IO) {
        runCatching {
            val url = URL(rawUrl.trim())
            require(url.protocol == "https") { "仅支持 https 图片链接" }
            val connection = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 12_000
                readTimeout = 25_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "QingXu-Android/1.0")
            }
            try {
                if (connection.responseCode !in 200..299) error("图片加载失败（HTTP ${connection.responseCode}）")
                val declared = connection.contentLengthLong
                if (declared > MAX_BACKGROUND_BYTES) error("图片超过 5 MB，请重新选择")
                connection.inputStream.use { readLimited(it) }
            } finally {
                connection.disconnect()
            }
        }
    }

    suspend fun stagePreview(target: BackgroundTarget, bytes: ByteArray): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                validateImageBytes(bytes).getOrThrow()
                val temp = File(directory, "${target.key}_preview.tmp")
                temp.writeBytes(bytes)
                val preview = previewFile(target)
                if (preview.exists() && !preview.delete()) error("无法更新背景预览")
                if (!temp.renameTo(preview)) error("无法保存背景预览")
            }
        }

    fun clearPreview(target: BackgroundTarget) {
        previewFile(target).delete()
        File(directory, "${target.key}_preview.tmp").delete()
    }

    /**
     * Commits the staged preview (or restores the default background), then saves alpha and crop
     * in the same settings update. If no preview was staged and keepExisting is true, the already
     * applied image is preserved.
     */
    suspend fun commit(
        target: BackgroundTarget,
        useDefault: Boolean,
        imageAlpha: Float,
        cropMode: CropMode,
        preserveAppliedIfNoPreview: Boolean,
        currentlyPresent: Boolean,
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        runCatching {
            val preview = previewFile(target)
            val applied = appliedFile(target)
            val present = when {
                useDefault -> {
                    applied.delete()
                    preview.delete()
                    false
                }

                preview.isFile -> {
                    val temp = File(directory, "${target.key}_applied.tmp")
                    preview.inputStream().use { input ->
                        temp.outputStream().use { output -> input.copyTo(output) }
                    }
                    if (applied.exists() && !applied.delete()) error("无法替换已应用的背景")
                    if (!temp.renameTo(applied)) error("无法应用背景")
                    preview.delete()
                    true
                }

                preserveAppliedIfNoPreview -> currentlyPresent && applied.isFile
                else -> currentlyPresent && applied.isFile
            }
            settingsStore.setBackground(target, present, imageAlpha, cropMode)
            present
        }
    }

    fun cleanupPreviews() {
        directory.listFiles { file -> file.name.endsWith(".preview") || file.name.endsWith(".tmp") }
            ?.forEach { it.delete() }
    }

    fun loadScaledBitmap(file: File?, maxEdge: Int = 1600): Bitmap? {
        if (file == null || !file.isFile) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            var sample = 1
            while (bounds.outWidth / sample > maxEdge || bounds.outHeight / sample > maxEdge) sample *= 2
            val options = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            BitmapFactory.decodeFile(file.absolutePath, options)
        }.getOrNull()
    }

    private fun validateImageBytes(bytes: ByteArray): Result<Unit> = runCatching {
        require(bytes.isNotEmpty()) { "图片文件为空" }
        require(bytes.size <= MAX_BACKGROUND_BYTES) { "图片超过 5 MB，请重新选择" }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        require(bounds.outWidth > 0 && bounds.outHeight > 0) { "无法识别图片格式" }
        var sample = 1
        while (bounds.outWidth / sample > 512 || bounds.outHeight / sample > 512) sample *= 2
        val preview = BitmapFactory.decodeByteArray(
            bytes,
            0,
            bytes.size,
            BitmapFactory.Options().apply { inSampleSize = sample },
        )
        require(preview != null) { "图片文件已损坏或不完整" }
        preview.recycle()
    }

    private fun readLimited(input: InputStream): ByteArray {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(16 * 1024)
        var total = 0
        while (true) {
            val read = input.read(buffer)
            if (read < 0) break
            total += read
            if (total > MAX_BACKGROUND_BYTES) error("图片超过 5 MB，请重新选择")
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    companion object {
        const val MAX_BACKGROUND_BYTES = 5 * 1024 * 1024
    }
}
