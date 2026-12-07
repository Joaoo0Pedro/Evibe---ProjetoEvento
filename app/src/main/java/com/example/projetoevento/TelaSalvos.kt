package com.example.projetoevento

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projetoevento.ui.theme.Branco
import com.example.projetoevento.ui.theme.LilasBotao
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@Composable
fun TelaSalvos(
    eventos: List<Evento>,
    onAlterar: (Evento) -> Unit,
    onApagar: (Evento) -> Unit,
    onVerClima: (Evento) -> Unit,
    climaCarregando: Boolean,
    climaAtual: ApiClima.DadosClima?,
    erroClima: String?,
    cidadeClima: String,
    dataEventoClima: String,
    onFecharClima: () -> Unit
) {

    var eventoParaApagar by rememberSaveable {
        mutableStateOf<Evento?>(null)
    }

    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(id = R.drawable.rave),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Text(
                text = "EVENTOS SALVOS",
                color = Branco,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
            )

            if (eventos.isEmpty()) {

                Text(
                    text = "Nenhum evento cadastrado ainda.",
                    color = Branco,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(
                        items = eventos,
                        key = { evento -> evento.id }
                    ) { evento ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor =
                                    Color.Black.copy(alpha = 0.65f)
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                Text(
                                    text = evento.nome,
                                    color = Branco,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "Data: ${evento.data}",
                                    color = Branco
                                )

                                val localCompleto =
                                    if (evento.estado.isNotBlank()) {
                                        "${evento.local} - ${evento.estado}"
                                    } else {
                                        evento.local
                                    }

                                Text(
                                    text = "Local: $localCompleto",
                                    color = Branco
                                )

                                Text(
                                    text = "Valor: R$ ${evento.valor}",
                                    color = Branco
                                )

                                Button(
                                    onClick = {
                                        onVerClima(evento)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LilasBotao
                                    )
                                ) {
                                    Text(
                                        text = "🌤️ Ver clima",
                                        color = Branco
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Button(
                                    onClick = {
                                        onAlterar(evento)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LilasBotao
                                    )
                                ) {
                                    Text(
                                        text = "Alterar",
                                        color = Branco
                                    )
                                }

                                Button(
                                    onClick = {
                                        eventoParaApagar = evento
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF8B2635)
                                    )
                                ) {
                                    Text(
                                        text = "Apagar",
                                        color = Branco
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    eventoParaApagar?.let { evento ->

        AlertDialog(
            onDismissRequest = {
                eventoParaApagar = null
            },
            title = {
                Text("Excluir evento?")
            },
            text = {
                Text(
                    "Deseja excluir o evento \"${evento.nome}\"?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onApagar(evento)
                        eventoParaApagar = null
                    }
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        eventoParaApagar = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Janela que exibe a previsão para o evento.
    if (cidadeClima.isNotBlank() || erroClima != null) {

        AlertDialog(
            onDismissRequest = onFecharClima,

            title = {
                Text("Previsão para $cidadeClima")
            },

            text = {
                when {

                    climaCarregando -> {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator()
                            Text("Buscando previsão do tempo...")
                        }
                    }

                    erroClima != null -> {
                        Text(erroClima)
                    }

                    climaAtual != null -> {

                        // Calcula a última data disponível na previsão.
                        val calendario = Calendar.getInstance(
                            TimeZone.getTimeZone("America/Sao_Paulo"),
                            Locale("pt", "BR")
                        )

                        calendario.add(Calendar.DAY_OF_YEAR, 14)

                        val dataLimiteFormatada = SimpleDateFormat(
                            "dd/MM/yyyy",
                            Locale("pt", "BR")
                        ).format(calendario.time)

                        // Converte dd/MM/yyyy para yyyy-MM-dd.
                        val partesData = dataEventoClima.split("/")

                        val dataIso = if (partesData.size == 3) {
                            "${partesData[2]}-${partesData[1].padStart(2, '0')}-${partesData[0].padStart(2, '0')}"
                        } else {
                            ""
                        }

                        // Formata a data com o dia da semana.
                        val dataFormatada = try {

                            val formatoEntrada = SimpleDateFormat(
                                "dd/MM/yyyy",
                                Locale("pt", "BR")
                            )

                            formatoEntrada.isLenient = false

                            val dataConvertida =
                                formatoEntrada.parse(dataEventoClima)

                            val formatoSaida = SimpleDateFormat(
                                "dd/MM/yyyy - EEEE",
                                Locale("pt", "BR")
                            )

                            dataConvertida?.let { data ->
                                formatoSaida.format(data)
                                    .replaceFirstChar { letra ->
                                        letra.titlecase(
                                            Locale("pt", "BR")
                                        )
                                    }
                            } ?: dataEventoClima

                        } catch (e: Exception) {
                            dataEventoClima
                        }

                        // Procura a data do evento na previsão.
                        val previsao = climaAtual.previsao
                        val indice = previsao.time.indexOf(dataIso)

                        if (
                            indice >= 0 &&
                            indice < previsao.temperature_2m_min.size &&
                            indice < previsao.temperature_2m_max.size &&
                            indice < previsao.relative_humidity_2m_mean.size &&
                            indice < previsao.precipitation_probability_max.size &&
                            indice < previsao.wind_speed_10m_max.size &&
                            indice < previsao.weather_code.size
                        ) {

                            val descricao = when (
                                previsao.weather_code.getOrNull(indice)
                            ) {
                                0 -> "Céu limpo"
                                1 -> "Predominantemente limpo"
                                2 -> "Parcialmente nublado"
                                3 -> "Nublado"
                                45, 48 -> "Neblina"
                                51, 53, 55 -> "Garoa"
                                61, 63, 65 -> "Chuva"
                                71, 73, 75 -> "Neve"
                                80, 81, 82 -> "Pancadas de chuva"
                                95, 96, 99 -> "Tempestade"
                                null -> "Condição não disponível"
                                else -> "Condição não identificada"
                            }

                            Column(
                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                Text(
                                    text = "📅 Data: $dataFormatada",
                                    fontWeight = FontWeight.Bold
                                )

                                Text("Condição: $descricao")

                                Text(
                                    "Temperatura máxima: ${previsao.temperature_2m_max[indice]} °C"
                                )

                                Text(
                                    "Temperatura mínima: ${previsao.temperature_2m_min[indice]} °C"
                                )

                                Text(
                                    "Umidade: ${"%.0f".format(
                                        Locale("pt", "BR"),
                                        previsao.relative_humidity_2m_mean[indice]
                                    )}%"
                                )

                                Text(
                                    "Probabilidade de chuva: ${
                                        previsao.precipitation_probability_max
                                            .getOrNull(indice)
                                            ?.let { "$it%" }
                                            ?: "Não disponível"
                                    }"
                                )

                                Text(
                                    "Vento: ${"%.0f".format(
                                        Locale("pt", "BR"),
                                        previsao.wind_speed_10m_max[indice]
                                    )} km/h"
                                )
                            }

                        } else {

                            Text(
                                "A previsão para essa data ainda não está disponível. " +
                                        "As previsões estão disponíveis até $dataLimiteFormatada. " +
                                        "Volte a consultar quando estiver mais perto do evento! 💜"
                            )
                        }
                    }
                }
            },

            confirmButton = {
                TextButton(
                    onClick = onFecharClima
                ) {
                    Text("Fechar")
                }
            }
        )
    }
}