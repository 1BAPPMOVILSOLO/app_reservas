package cl.duoc.reservaespacios.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitCliente {
    private const val BASE_URL = "http://10.0.2.2:8081/api/v1/"

    // api externa de feriados (Nager.Date), no necesita clave
    private const val URL_FERIADOS = "https://date.nager.at/api/v3/"


    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(
            ApiService::class.java
        )
    }

    val feriadosApi: FeriadosApiService by lazy {
        Retrofit.Builder()
            .baseUrl(URL_FERIADOS)
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(
            FeriadosApiService::class.java
        )
    }
}
