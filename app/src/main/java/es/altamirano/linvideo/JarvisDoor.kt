package es.altamirano.linvideo

import es.altamirano.common.jarvis.JarvisLink
import es.altamirano.linvideo.model.Edition
import es.altamirano.linvideo.model.MediaKind
import es.altamirano.linvideo.search.Search
import es.altamirano.linvideo.search.SearchCategory
import es.altamirano.linvideo.search.SearchScope
import es.altamirano.linvideo.search.SearchSource
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lo que Jarvis (el asistente) puede hacer aquí: buscar un vídeo o una canción, descargarlo y decir cómo
 * van las descargas. Ver `JarvisLink` en droid-common: sólo contesta a la app de Jarvis, comprobando su firma.
 */
class JarvisDoor : JarvisLink() {
    override val app = Edition.NAME
    override val about = "Descarga vídeo y audio de YouTube y otras webs al móvil de Bruno, y busca en ellas."

    override val orders = listOf(
        Order(
            "buscar", "Busca vídeos o audios y devuelve título, autor, duración y enlace de cada uno (no descarga nada).",
            mapOf(
                "texto" to "lo que se busca",
                "donde" to "youtube (por defecto), soundcloud, dailymotion, peertube, archive, mixcloud, reddit; «video» o «audio» buscan en todas las de ese tipo",
                "cuantos" to "por defecto 8",
            ),
        ),
        Order(
            "descargar", "Pone a descargar un enlace (de «buscar» o cualquier otro) con los ajustes de la app. Devuelve el id de la descarga.",
            mapOf("url" to "el enlace de la página del vídeo", "tipo" to "video | audio (opcional: sin él, lo que Bruno tenga puesto en la app)", "titulo" to "opcional, para verlo en la cola"),
        ),
        Order("descargas", "Cómo va la cola: cada descarga con su estado, el porcentaje y, si falló, por qué."),
        Order("cancelar", "Cancela una descarga en curso o en espera.", mapOf("id" to "el id que dio «descargar» o «descargas»")),
    )

    override fun run(order: String, args: JSONObject): JSONObject {
        val hub = (context!!.applicationContext as LinVideoApp).hub
        return when (order) {
            "buscar" -> {
                val text = args.optString("texto")
                val where = args.optString("donde").lowercase().ifBlank { "youtube" }
                // Sólo vídeo y audio: lo demás que sabe buscar la app no se le ofrece al asistente.
                val scope = SearchScope.parse(where)?.takeIf { s -> s.sources.none { it.category == SearchCategory.ADULT } }
                    ?: return JSONObject().put("error", "no sé buscar en «$where»")
                val limit = args.optInt("cuantos", 8).coerceIn(1, 20)
                val found = if (Edition.ONLY_YOUTUBE || scope.source != null) {
                    Search.search(text, if (Edition.ONLY_YOUTUBE) SearchSource.YOUTUBE else scope.source!!, limit)
                } else {
                    runBlocking { Search.searchMany(text, scope.sources, limitPerSource = 4) }.results.take(limit)
                }
                JSONObject().put("resultados", JSONArray(found.map {
                    JSONObject().put("titulo", it.title).put("url", it.pageUrl).put("web", it.source.title).apply {
                        it.uploader?.let { u -> put("autor", u) }
                        it.durationText?.let { d -> put("duracion", d) }
                        it.viewsText?.let { v -> put("visitas", v) }
                    }
                }))
            }
            "descargar" -> {
                val url = args.optString("url").trim()
                if (!url.startsWith("http://") && !url.startsWith("https://")) return JSONObject().put("error", "falta el enlace (url)")
                val kind = when (args.optString("tipo").lowercase()) {
                    "audio" -> MediaKind.AUDIO_ORIGINAL
                    "video", "vídeo" -> MediaKind.VIDEO_MAX
                    else -> null
                }
                val entry = hub.add(url, kind, title = args.optString("titulo"))
                JSONObject().put("ok", true).put("id", entry.id).put("tipo", entry.kind.title).put("carpeta", entry.destination)
            }
            "descargas" -> JSONObject().put("descargas", JSONArray(hub.queue.snapshot().map {
                JSONObject().put("id", it.id).put("titulo", it.displayTitle).put("estado", it.state.title)
                    .put("porcentaje", (it.fraction * 100).toInt()).apply {
                        if (it.error.isNotBlank()) put("error", it.error)
                        if (it.files.isNotEmpty()) put("archivos", JSONArray(it.files.map { f -> f.name }))
                    }
            }))
            "cancelar" -> {
                val item = hub.queue.find(args.optString("id")) ?: return JSONObject().put("error", "no hay ninguna descarga con ese id")
                hub.queue.cancel(item)
                JSONObject().put("ok", true)
            }
            else -> JSONObject().put("error", "no sé qué es «$order»")
        }
    }
}
