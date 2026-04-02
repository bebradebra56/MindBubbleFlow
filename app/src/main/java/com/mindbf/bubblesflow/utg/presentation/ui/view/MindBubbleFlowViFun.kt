package com.mindbf.bubblesflow.utg.presentation.ui.view

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MindBubbleFlowViFun(private val context: Context) {
    fun mindBubbleFlowSavePhoto() : Uri {
        val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US)
        val df = sdf.format(Date())
        val dir = context.filesDir.absoluteFile
        if (!dir.exists()) {
            dir.mkdir()
        }
        return FileProvider.getUriForFile(
            context,
            "com.mindbf.bubblesflow.fileprovider",
            File(dir, "/$df.jpg")
        )
    }

}