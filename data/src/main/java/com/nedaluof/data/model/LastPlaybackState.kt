package com.nedaluof.data.model

data class LastPlaybackState(
  val reciterId: Int,
  val reciterName: String,
  val suraId: Int,
  val suraName: String,
  val positionMs: Long
)
