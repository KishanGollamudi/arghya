package com.kishan.arghya.data.local

import android.content.Context
import com.kishan.arghya.data.model.GotraPravaraPreset
import com.kishan.arghya.data.model.VedaShakhaPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class LineageCatalog(
    val vedaShakhas: List<VedaShakhaPreset> = emptyList(),
    val gotras: List<GotraPravaraPreset> = emptyList()
)

class GotraPravaraRepository(private val context: Context) {

    suspend fun loadCatalog(): LineageCatalog = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open("gotra_pravara.json")
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val root = JSONObject(jsonText)

        val vedaArr = root.getJSONArray("vedaShakhas")
        val vedas = List(vedaArr.length()) { i ->
            val obj = vedaArr.getJSONObject(i)
            VedaShakhaPreset(
                devanagari = obj.getString("devanagari"),
                iast = obj.getString("iast")
            )
        }

        val gotraArr = root.getJSONArray("gotras")
        val gotras = List(gotraArr.length()) { i ->
            val obj = gotraArr.getJSONObject(i)
            GotraPravaraPreset(
                id = obj.getString("id"),
                gotraDevanagari = obj.getString("gotraDevanagari"),
                gotraIast = obj.getString("gotraIast"),
                pravaraDevanagari = obj.getString("pravaraDevanagari"),
                pravaraIast = obj.getString("pravaraIast"),
                rishis = obj.getString("rishis")
            )
        }
        LineageCatalog(vedaShakhas = vedas, gotras = gotras)
    }
}
