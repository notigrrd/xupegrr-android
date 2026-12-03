package com.xuper.tvpc.portal

data class Channel(
  val name: String,
  val url: String,
  val logo: String = "",
  val group: String = "",
  val source: String = "",
  val headers: Map<String, String> = emptyMap()
)

/** Parser M3U genérico (EXTINF + EXTVLCOPT), espejo de parseM3u() del servicio PC. */
object M3uParser {
  private val LOGO = Regex("tvg-logo=\"([^\"]*)\"")
  private val GROUP = Regex("group-title=\"([^\"]*)\"")

  fun parse(text: String, source: String): List<Channel> {
    val out = ArrayList<Channel>()
    var name: String? = null
    var logo = ""
    var group = ""
    val h = LinkedHashMap<String, String>()
    for (raw in text.lineSequence()) {
      val line = raw.trim()
      if (line.isEmpty()) continue
      when {
        line.startsWith("#EXTINF") -> {
          val comma = line.lastIndexOf(',')
          name = if (comma >= 0) line.substring(comma + 1).trim().ifEmpty { "Canal" } else "Canal"
          val meta = if (comma >= 0) line.substring(0, comma) else line
          logo = LOGO.find(meta)?.groupValues?.get(1).orEmpty()
          group = GROUP.find(meta)?.groupValues?.get(1).orEmpty().ifEmpty { "General" }
          h.clear()
        }
        line.startsWith("#EXTVLCOPT:http-user-agent=") ->
          h["User-Agent"] = line.substringAfter('=').trim()
        line.startsWith("#EXTVLCOPT:http-referrer=") ->
          h["Referer"] = line.substringAfter('=').trim()
        line.startsWith("#") -> Unit
        line.startsWith("http") -> {
          val n = name ?: "Canal ${out.size + 1}"
          out.add(
            Channel(
              name = n,
              url = line.substringBefore('|').trim(),
              logo = logo,
              group = group.ifEmpty { "General" },
              source = source,
              headers = HashMap(h)
            )
          )
          name = null; logo = ""; group = ""
        }
      }
    }
    return out
  }
}
