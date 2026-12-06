package com.nedaluof.data.model

data class NasheedTrack(
  val id: String,
  val slug: String,
  val title: String,
  val artist: String?,
  val durationSeconds: Int,
  val audioUrl: String,
  val coverUrl: String?,
  val license: String,
  val licenseUrl: String?,
  val sourceUrl: String?,
  val attributionText: String?,
  val language: String?,
  val tags: List<String>,
  val allowDownload: Boolean
)
