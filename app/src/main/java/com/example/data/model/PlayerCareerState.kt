package com.example.data.model

data class PlayerCareerState(
  val playerName: String, val nationality: String, val position: String, val clubId: String,
  val season: Int = 1, val overall: Int = 65, val pace: Int = 65, val shooting: Int = 65, val passing: Int = 65,
  val appearances: Int = 0, val goals: Int = 0, val assists: Int = 0, val cleanSheets: Int = 0,
  val trainingPoints: Int = 3, val salaryK: Int = 8, val transferOffers: List<String> = emptyList(),
)
