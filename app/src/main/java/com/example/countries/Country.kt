package com.example.countries
data class Country(
    val name: CountryName,
    val capital: List<String>?,
    val flags: CountryFlags,
    val translations: Map<String, Translation>?,
    val population: Long,
    val region: String,
    val currencies: Map<String, Currency>?,
    val languages: Map<String, String>?,
    var isVisited: Boolean = false,
    val latlng: List<Double> = emptyList()
)

data class CountryName(
    val common: String
)

data class CountryFlags(
    val png: String
)

data class Currency(
    val name: String, val symbol: String
)
data class Translation(
    val common: String,
    val official: String
)