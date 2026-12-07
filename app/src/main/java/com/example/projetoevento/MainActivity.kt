
package com.example.projetoevento

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.projetoevento.ui.theme.Branco
import com.example.projetoevento.ui.theme.ProjetoEventoTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            ProjetoEventoTheme {
                Navegacao()
            }
        }
    }
}

fun formatarValorIngresso(valor: String): String {

    val numeros = valor.filter {
        it.isDigit()
    }.take(7)

    if (numeros.isEmpty()) return ""

    val centavos = numeros.toLong()
    val reais = centavos / 100
    val parteDecimal = centavos % 100

    val reaisFormatados = reais.toString()
        .reversed()
        .chunked(3)
        .joinToString(".")
        .reversed()

    return "$reaisFormatados,${parteDecimal.toString().padStart(2, '0')}"
}

private val listaEstados = listOf(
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

@Composable
fun NovoEvento(
    modifier: Modifier = Modifier,
    eventoParaEditar: Evento? = null,
    onSalvar: (String, String, String, String, String) -> Unit =
        { _, _, _, _, _ -> }
) {

    var nomeEvento by rememberSaveable {
        mutableStateOf("")
    }

    var dataEvento by rememberSaveable {
        mutableStateOf("")
    }

    var localEvento by rememberSaveable {
        mutableStateOf("")
    }

    var estadoEvento by rememberSaveable {
        mutableStateOf("")
    }

    var menuEstadosAberto by rememberSaveable {
        mutableStateOf(false)
    }

    var valorCampo by rememberSaveable(
        stateSaver = TextFieldValue.Saver
    ) {
        mutableStateOf(TextFieldValue(""))
    }

    var eventoCarregadoId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    var valorDigitos by rememberSaveable {
        mutableStateOf("")
    }

    val valorEvento = valorCampo.text

    var mensagem by rememberSaveable {
        mutableStateOf("")
    }

    var mostrarCalendario by rememberSaveable {
        mutableStateOf(false)
    }

    var nomeEmFoco by rememberSaveable {
        mutableStateOf(false)
    }

    var dataEmFoco by rememberSaveable {
        mutableStateOf(false)
    }

    var localEmFoco by rememberSaveable {
        mutableStateOf(false)
    }

    var valorEmFoco by rememberSaveable {
        mutableStateOf(false)
    }

    var nomeTentado by rememberSaveable {
        mutableStateOf(false)
    }

    var dataTentada by rememberSaveable {
        mutableStateOf(false)
    }

    var localTentado by rememberSaveable {
        mutableStateOf(false)
    }

    var estadoTentado by rememberSaveable {
        mutableStateOf(false)
    }

    var valorTentado by rememberSaveable {
        mutableStateOf(false)
    }

    // Carrega os dados ao editar um evento.
    LaunchedEffect(eventoParaEditar?.id) {

        if (
            eventoParaEditar != null &&
            eventoCarregadoId != eventoParaEditar.id
        ) {

            nomeEvento = eventoParaEditar.nome
            dataEvento = eventoParaEditar.data
            localEvento = eventoParaEditar.local
            estadoEvento = eventoParaEditar.estado

            valorDigitos = eventoParaEditar.valor
                .filter { it.isDigit() }
                .take(7)

            val valorFormatado =
                formatarValorIngresso(valorDigitos)

            valorCampo = TextFieldValue(
                text = valorFormatado,
                selection = TextRange(valorFormatado.length)
            )

            nomeTentado = false
            dataTentada = false
            localTentado = false
            estadoTentado = false
            valorTentado = false

            mensagem = ""

            eventoCarregadoId = eventoParaEditar.id
        }
    }

    val nomeEventoValido = nomeEvento.isNotBlank()
    val dataEventoValida = dataEvento.isNotBlank()
    val localEventoValido = localEvento.isNotBlank()
    val estadoEventoValido = estadoEvento.isNotBlank()
    val valorEventoValido = valorDigitos.isNotEmpty()

    val formularioValido =
        nomeEventoValido &&
                dataEventoValida &&
                localEventoValido &&
                estadoEventoValido &&
                valorEventoValido

    val vermelhoErro = Color(0xFFFF3030)
    val fundoCampo = Color(0xB3050A25)

    val coresCampo = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Branco,
        unfocusedTextColor = Branco,
        focusedContainerColor = fundoCampo,
        unfocusedContainerColor = fundoCampo,
        errorContainerColor = fundoCampo,
        focusedBorderColor = Color.Transparent,
        unfocusedBorderColor = Color.Transparent,
        errorBorderColor = Color.Transparent,
        focusedLabelColor = Branco,
        unfocusedLabelColor = Branco,
        errorLabelColor = vermelhoErro,
        errorSupportingTextColor = vermelhoErro,
        cursorColor = Branco,
        errorCursorColor = vermelhoErro
    )

    Box(
        modifier = modifier.fillMaxSize()
    ) {

        Image(
            painter = painterResource(id = R.drawable.wallpaper),
            contentDescription = "Imagem de fundo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x55050A25)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(
                    16.dp,
                    Alignment.CenterVertically
                )
            ) {

                item {
                    Text(
                        text = "ADICIONE UM EVENTO:",
                        style = MaterialTheme.typography.titleMedium,
                        color = Branco
                    )
                }

                item {
                    OutlinedTextField(
                        value = nomeEvento,
                        onValueChange = { nomeEvento = it },
                        placeholder = {
                            if (!nomeEmFoco && nomeEvento.isEmpty()) {
                                Text("Nome do evento")
                            }
                        },
                        isError = nomeTentado &&
                                !nomeEventoValido &&
                                !nomeEmFoco,
                        supportingText = {
                            if (
                                nomeTentado &&
                                !nomeEventoValido &&
                                !nomeEmFoco
                            ) {
                                Text(
                                    text = "Digite o nome do evento.",
                                    color = vermelhoErro,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .onFocusChanged { foco ->
                                if (foco.isFocused) {
                                    nomeEmFoco = true
                                } else {
                                    if (
                                        nomeEmFoco &&
                                        nomeEvento.isBlank()
                                    ) {
                                        nomeTentado = true
                                    }
                                    nomeEmFoco = false
                                }
                            },
                        singleLine = false,
                        maxLines = 2,
                        colors = coresCampo
                    )
                }

                item {
                    OutlinedTextField(
                        value = dataEvento,
                        onValueChange = {},
                        placeholder = {
                            if (!dataEmFoco && dataEvento.isEmpty()) {
                                Text("Data do evento")
                            }
                        },
                        readOnly = true,
                        isError = dataTentada && !dataEventoValida,
                        supportingText = {
                            if (dataTentada && !dataEventoValida) {
                                Text(
                                    text = "Selecione a data do evento.",
                                    color = vermelhoErro,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .onFocusChanged { foco ->
                                if (foco.isFocused) {
                                    dataEmFoco = true
                                    mostrarCalendario = true
                                }
                            },
                        colors = coresCampo
                    )
                }

                item {
                    OutlinedTextField(
                        value = localEvento,
                        onValueChange = { localEvento = it },
                        placeholder = {
                            if (!localEmFoco && localEvento.isEmpty()) {
                                Text("Cidade do evento")
                            }
                        },
                        isError = localTentado &&
                                !localEventoValido &&
                                !localEmFoco,
                        supportingText = {
                            if (
                                localTentado &&
                                !localEventoValido &&
                                !localEmFoco
                            ) {
                                Text(
                                    text = "Digite a cidade do evento.",
                                    color = vermelhoErro,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .onFocusChanged { foco ->
                                if (foco.isFocused) {
                                    localEmFoco = true
                                } else {
                                    if (
                                        localEmFoco &&
                                        localEvento.isBlank()
                                    ) {
                                        localTentado = true
                                    }
                                    localEmFoco = false
                                }
                            },
                        singleLine = false,
                        maxLines = 2,
                        colors = coresCampo
                    )
                }

                // Seleção da UF.
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth(0.85f)
                    ) {

                        OutlinedTextField(
                            value = estadoEvento,
                            onValueChange = {},
                            readOnly = true,
                            singleLine = true,
                            placeholder = {
                                if (estadoEvento.isEmpty()) {
                                    Text("Selecione o estado")
                                }
                            },
                            isError = estadoTentado &&
                                    !estadoEventoValido,
                            supportingText = {
                                if (
                                    estadoTentado &&
                                    !estadoEventoValido
                                ) {
                                    Text(
                                        text = "Selecione o estado do evento.",
                                        color = vermelhoErro,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = coresCampo
                        )

                        // Camada que captura o toque e abre o menu.
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable {
                                    menuEstadosAberto = true
                                }
                        )

                        DropdownMenu(
                            expanded = menuEstadosAberto,
                            onDismissRequest = {
                                menuEstadosAberto = false
                            }
                        ) {

                            listaEstados.forEach { (uf, nome) ->

                                DropdownMenuItem(
                                    text = {
                                        Text("$uf - $nome")
                                    },
                                    onClick = {
                                        estadoEvento = uf
                                        estadoTentado = false
                                        menuEstadosAberto = false
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = valorCampo,
                        onValueChange = { novoCampo ->

                            when {
                                novoCampo.text.isEmpty() -> {
                                    valorDigitos = ""
                                }

                                novoCampo.text.length <
                                        valorCampo.text.length -> {
                                    valorDigitos =
                                        valorDigitos.dropLast(1)
                                }

                                else -> {
                                    val ultimoCaractere =
                                        novoCampo.text.lastOrNull()

                                    if (
                                        ultimoCaractere != null &&
                                        ultimoCaractere.isDigit()
                                    ) {
                                        valorDigitos =
                                            (valorDigitos + ultimoCaractere)
                                                .take(7)
                                    }
                                }
                            }

                            val valorFormatado =
                                formatarValorIngresso(valorDigitos)

                            valorCampo = TextFieldValue(
                                text = valorFormatado,
                                selection = TextRange(
                                    valorFormatado.length
                                )
                            )
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        placeholder = {
                            if (
                                !valorEmFoco &&
                                valorEvento.isEmpty()
                            ) {
                                Text("Valor do ingresso")
                            }
                        },
                        isError = valorTentado &&
                                !valorEventoValido &&
                                !valorEmFoco,
                        supportingText = {
                            if (
                                valorTentado &&
                                !valorEventoValido &&
                                !valorEmFoco
                            ) {
                                Text(
                                    text = "Digite o valor do ingresso.",
                                    color = vermelhoErro,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        prefix = {
                            if (
                                valorEmFoco ||
                                valorEvento.isNotEmpty()
                            ) {
                                Text("R$ ", color = Branco)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .onFocusChanged { foco ->
                                if (foco.isFocused) {
                                    valorEmFoco = true
                                } else {
                                    if (
                                        valorEmFoco &&
                                        valorDigitos.isBlank()
                                    ) {
                                        valorTentado = true
                                    }
                                    valorEmFoco = false
                                }
                            },
                        colors = coresCampo
                    )
                }

                item {
                    Button(
                        onClick = {

                            if (formularioValido) {

                                onSalvar(
                                    nomeEvento,
                                    dataEvento,
                                    localEvento,
                                    estadoEvento,
                                    valorEvento
                                )

                                mensagem = "Evento salvo com sucesso!"

                                nomeEvento = ""
                                dataEvento = ""
                                localEvento = ""
                                estadoEvento = ""

                                valorDigitos = ""
                                valorCampo = TextFieldValue("")

                                nomeTentado = false
                                dataTentada = false
                                localTentado = false
                                estadoTentado = false
                                valorTentado = false

                                nomeEmFoco = false
                                dataEmFoco = false
                                localEmFoco = false
                                valorEmFoco = false

                                eventoCarregadoId = null

                            } else {

                                nomeTentado = true
                                dataTentada = true
                                localTentado = true
                                estadoTentado = true
                                valorTentado = true

                                mensagem =
                                    "Preencha os campos que faltam ser preenchidos."
                            }
                        },
                        enabled = formularioValido,
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                MaterialTheme.colorScheme.tertiary
                        )
                    ) {
                        Text(
                            text = "Salvar evento",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                item {
                    Text(
                        text = mensagem,
                        color = Branco
                    )
                }
            }
        }
    }

    // Calendário.
    if (mostrarCalendario) {

        val estadoData = rememberDatePickerState()

        DatePickerDialog(
            onDismissRequest = {
                mostrarCalendario = false
                dataEmFoco = false

                if (dataEvento.isBlank()) {
                    dataTentada = true
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {

                        val dataMillis =
                            estadoData.selectedDateMillis

                        if (dataMillis != null) {

                            val formatoData = SimpleDateFormat(
                                "dd/MM/yyyy",
                                Locale.getDefault()
                            )

                            dataEvento = formatoData.format(
                                Date(dataMillis)
                            )

                            dataTentada = false

                        } else if (dataEvento.isBlank()) {
                            dataTentada = true
                        }

                        mostrarCalendario = false
                        dataEmFoco = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarCalendario = false
                        dataEmFoco = false

                        if (dataEvento.isBlank()) {
                            dataTentada = true
                        }
                    }
                ) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = estadoData)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NovoEventoPreview() {
    ProjetoEventoTheme {
        NovoEvento()
    }
}
