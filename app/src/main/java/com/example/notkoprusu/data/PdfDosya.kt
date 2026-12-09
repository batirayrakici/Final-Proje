package com.example.notkoprusu.data

import android.content.Context
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException

sealed class PdfSonuc {
    data class Gecerli(val ad: String, val boyut: Long, val sayfa: Int) : PdfSonuc()
    data class Hatali(val mesaj: String) : PdfSonuc()
}

object PdfDosya {
    /** Seçilen dosyayı inceler (IO iş parçacığında). */
    suspend fun incele(context: Context, uri: Uri): PdfSonuc = withContext(Dispatchers.IO) {
        try {
            val cr = context.contentResolver
            var ad = "dosya"; var boyut = -1L
            cr.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    if (!c.isNull(0)) ad = c.getString(0)
                    if (!c.isNull(1)) boyut = c.getLong(1)
                }
            }
            val ilk = cr.openInputStream(uri)?.use { s -> ByteArray(5).also { b -> s.read(b) } }
            // Boyut bilinmiyorsa (bazı sağlayıcılar vermez) sınır kadar okuyarak ölç
            if (boyut < 0) boyut = oku(context, uri)?.size?.toLong() ?: (PdfKurallari.MAX_BAYT + 1)
            PdfKurallari.hata(cr.getType(uri), ad, boyut, ilk)?.let { return@withContext PdfSonuc.Hatali(it) }

            val sayfa = cr.openFileDescriptor(uri, "r")?.use { pfd ->
                val r = PdfRenderer(pfd)
                try { r.pageCount } finally { r.close() }
            } ?: return@withContext PdfSonuc.Hatali("Dosya açılamadı")
            PdfKurallari.sayfaHatasi(sayfa)?.let { return@withContext PdfSonuc.Hatali(it) }
            PdfSonuc.Gecerli(ad, boyut, sayfa)
        } catch (e: SecurityException) {
            PdfSonuc.Hatali("PDF şifreli; şifresiz bir PDF seç")
        } catch (e: IOException) {
            PdfSonuc.Hatali("PDF bozuk ya da okunamadı")
        } catch (e: Exception) {
            PdfSonuc.Hatali("Dosya okunamadı")
        }
    }

    /** En çok MAX_BAYT + 1 bayt okur; sınırı aşarsa null döner (bellek taşmasın). */
    suspend fun oku(context: Context, uri: Uri): ByteArray? = withContext(Dispatchers.IO) {
        context.contentResolver.openInputStream(uri)?.use { s ->
            val out = ByteArrayOutputStream(); val buf = ByteArray(64 * 1024); var top = 0L
            while (true) {
                val n = s.read(buf); if (n < 0) break
                top += n; if (top > PdfKurallari.MAX_BAYT) return@withContext null
                out.write(buf, 0, n)
            }
            out.toByteArray()
        }
    }
}
