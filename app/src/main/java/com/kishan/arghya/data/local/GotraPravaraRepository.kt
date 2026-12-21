package com.kishan.arghya.data.local

import android.content.Context
import com.kishan.arghya.data.model.GotraPravaraPreset
import com.kishan.arghya.data.model.VedaCategoryNode
import com.kishan.arghya.data.model.VedaShakhaOption
import com.kishan.arghya.data.model.VedaShakhaPreset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class LineageCatalog(
    val vedaShakhas: List<VedaShakhaPreset> = emptyList(),
    val vedaTree: List<VedaCategoryNode> = emptyList(),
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

        val treeArr = root.optJSONArray("vedaTree")
        val vedaTree = if (treeArr != null) {
            List(treeArr.length()) { i ->
                val catObj = treeArr.getJSONObject(i)
                val shakhaArr = catObj.getJSONArray("shakhas")
                val shakhas = List(shakhaArr.length()) { j ->
                    val sObj = shakhaArr.getJSONObject(j)
                    VedaShakhaOption(
                        id = sObj.getString("id"),
                        label = sObj.getString("label"),
                        devanagari = sObj.getString("devanagari"),
                        iast = sObj.getString("iast")
                    )
                }
                VedaCategoryNode(
                    id = catObj.getString("id"),
                    title = catObj.getString("title"),
                    titleDevanagari = catObj.getString("titleDevanagari"),
                    shakhas = shakhas
                )
            }
        } else {
            emptyList()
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
        LineageCatalog(vedaShakhas = vedas, vedaTree = vedaTree, gotras = gotras)
    }
}
