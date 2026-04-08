package com.example.countries
data class Country(
    val name: CountryName,
    val capital: List<String>?,
    val flags: CountryFlags,
    val population: Long,
    val region: String,
    val currencies: Map<String, Currency>?,
    val coatOfArms: CountryFlags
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