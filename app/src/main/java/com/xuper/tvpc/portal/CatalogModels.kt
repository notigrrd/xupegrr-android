package com.xuper.tvpc.portal

// Modelos espejo de service/*.js pero sin acoplar al portal actual.
data class Title(
  val id: String,
  val name: String,
  val poster: String = "",
  val kind: String = "vod", // vod | live
  val year: Int = 0
)

data class Episode(val id: String, val n: Int, val playUrl: String = "")

data class Channel(
  val code: String,
  val name: String,
  val streamUrl: String = "",
  val group: String = ""
)
