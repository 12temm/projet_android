package com.example.countries

import retrofit2.Call
import retrofit2.http.GET

interface CountryApi {
    @GET("v3.1/all?fields=name,capital,region,currencies,population,flags,languages,translations,latlng")
    fun getAllCountries(): Call<List<Country>>
}