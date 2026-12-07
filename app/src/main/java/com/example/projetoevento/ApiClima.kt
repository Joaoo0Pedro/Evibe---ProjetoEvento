package com.example.projetoevento

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.text.Normalizer
import java.util.Locale

object ApiClima {

    data class RespostaClima(
        val daily: RespostaPrevisaoDiaria,
        val hourly: PrevisaoHoraria
    )

    data class RespostaPrevisaoDiaria(
        val time: List<String>,
        val temperature_2m_max: List<Double>,
        val temperature_2m_min: List<Double>,
        val precipitation_probability_max: List<Int?>,
        val wind_speed_10m_max: List<Double>,
        val weather_code: List<Int?>
    )

    data class PrevisaoHoraria(
        val time: List<String>,
        val relative_humidity_2m: List<Int>
    )

    data class PrevisaoDiaria(
        val time: List<String>,
        val temperature_2m_max: List<Double>,
        val temperature_2m_min: List<Double>,
        val relative_humidity_2m_mean: List<Double>,
        val precipitation_probability_max: List<Int?>,
        val wind_speed_10m_max: List<Double>,
        val weather_code: List<Int?>
    )

    data class DadosClima(
        val previsao: PrevisaoDiaria
    )

    data class RespostaGeocoding(
        val results: List<Cidade>?
    )

    data class Cidade(
        val name: String,
        val latitude: Double,
        val longitude: Double,
        val country: String?,
        val country_code: String?,
        val admin1: String?
    )

    interface ServicoClima {

        @GET("v1/forecast")
        suspend fun buscarClima(
            @Query("latitude") latitude: Double,
            @Query("longitude") longitude: Double,
            @Query("daily") daily: String =
                "temperature_2m_max,temperature_2m_min,precipitation_probability_max,wind_speed_10m_max,weather_code",
            @Query("hourly") hourly: String =
                "relative_humidity_2m",
            @Query("timezone") timezone: String =
                "America/Sao_Paulo",
            @Query("forecast_days") forecastDays: Int = 15
        ): RespostaClima
    }

    interface ServicoGeocoding {

        @GET("v1/search")
        suspend fun buscarCidade(
            @Query("name") nome: String,
            @Query("count") quantidade: Int = 10,
            @Query("language") idioma: String = "pt",
            @Query("format") formato: String = "json",
            @Query("countryCode") pais: String = "BR"
        ): RespostaGeocoding
    }

    private const val BASE_URL =
        "https://api.open-meteo.com/"

    private const val BASE_URL_GEOCODING =
        "https://geocoding-api.open-meteo.com/"

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val servico: ServicoClima =
        retrofit.create(ServicoClima::class.java)

    val retrofitGeocoding: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL_GEOCODING)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val servicoGeocoding: ServicoGeocoding =
        retrofitGeocoding.create(ServicoGeocoding::class.java)

    // Relaciona cada UF ao nome completo do estado.
    private val estados = mapOf(
        "AC" to "Acre",
        "AL" to "Alagoas",
        "AP" to "Amapá",
        "AM" to "Amazonas",
        "BA" to "Bahia",
        "CE" to "Ceará",
        "DF" to "Distrito Federal",
        "ES" to "Espírito Santo",
        "GO" to "Goiás",
        "MA" to "Maranhão",
        "MT" to "Mato Grosso",
        "MS" to "Mato Grosso do Sul",
        "MG" to "Minas Gerais",
        "PA" to "Pará",
        "PB" to "Paraíba",
        "PR" to "Paraná",
        "PE" to "Pernambuco",
        "PI" to "Piauí",
        "RJ" to "Rio de Janeiro",
        "RN" to "Rio Grande do Norte",
        "RS" to "Rio Grande do Sul",
        "RO" to "Rondônia",
        "RR" to "Roraima",
        "SC" to "Santa Catarina",
        "SP" to "São Paulo",
        "SE" to "Sergipe",
        "TO" to "Tocantins"
    )

    // Remove acentos e padroniza o texto para comparação.
    private fun normalizar(texto: String): String {

        return Normalizer.normalize(
            texto.trim(),
            Normalizer.Form.NFD
        )
            .replace("\\p{Mn}+".toRegex(), "")
            .lowercase(Locale.ROOT)
    }

    // Busca a previsão usando a cidade e a UF informadas.
    suspend fun buscarClimaPorCidade(
        nomeCidade: String,
        uf: String
    ): DadosClima {

        val nomeEstado = estados[uf.uppercase(Locale.ROOT)]
            ?: throw Exception("Estado inválido.")

        val respostaCidade =
            servicoGeocoding.buscarCidade(nomeCidade.trim())

        val cidade = respostaCidade.results?.firstOrNull { resultado ->

            val pertenceAoBrasil =
                resultado.country_code.equals("BR", ignoreCase = true) ||
                        resultado.country.equals("Brasil", ignoreCase = true)

            val estadoCorreto =
                resultado.admin1?.let {
                    normalizar(it) == normalizar(nomeEstado)
                } ?: false

            pertenceAoBrasil && estadoCorreto
        } ?: throw Exception(
            "Não encontramos essa cidade em $nomeEstado. Confira a cidade e a UF."
        )

        val respostaClima = servico.buscarClima(
            latitude = cidade.latitude,
            longitude = cidade.longitude
        )

        // Calcula a umidade média de cada dia.
        val umidadeMediaPorDia =
            respostaClima.daily.time.map { data ->

                val indicesDoDia =
                    respostaClima.hourly.time.indices.filter { indice ->

                        respostaClima.hourly.time[indice]
                            .startsWith("${data}T")
                    }

                val umidades = indicesDoDia.mapNotNull { indice ->

                    respostaClima.hourly.relative_humidity_2m
                        .getOrNull(indice)
                }

                if (umidades.isNotEmpty()) {
                    umidades.average()
                } else {
                    0.0
                }
            }

        // Organiza os dados para o aplicativo.
        val previsao = PrevisaoDiaria(
            time = respostaClima.daily.time,
            temperature_2m_max =
                respostaClima.daily.temperature_2m_max,
            temperature_2m_min =
                respostaClima.daily.temperature_2m_min,
            relative_humidity_2m_mean = umidadeMediaPorDia,
            precipitation_probability_max =
                respostaClima.daily.precipitation_probability_max,
            wind_speed_10m_max =
                respostaClima.daily.wind_speed_10m_max,
            weather_code =
                respostaClima.daily.weather_code
        )

        return DadosClima(
            previsao = previsao
        )
    }
}