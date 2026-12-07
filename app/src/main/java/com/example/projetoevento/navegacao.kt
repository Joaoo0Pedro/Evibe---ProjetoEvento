package com.example.projetoevento

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.projetoevento.ui.theme.AzulEscuro
import com.example.projetoevento.ui.theme.Branco
import com.example.projetoevento.ui.theme.Lilas
import com.example.projetoevento.ui.theme.RoxoPrincipal
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream

// Converte uma experiência para o formato armazenado no Room.
fun Experiencia.paraEntidade(): ExperienciaEntity {

    val saida = ByteArrayOutputStream()

    foto.compress(
        Bitmap.CompressFormat.JPEG,
        85,
        saida
    )

    return ExperienciaEntity(
        id = id,
        foto = saida.toByteArray(),
        avaliacao = avaliacao,
        comentario = comentario,
        eventoNome = eventoNome,
        eventoId = eventoId
    )
}

// Converte uma publicação do Room para o formato usado pela tela.
fun ExperienciaEntity.paraExperiencia(): Experiencia? {

    val bitmap = BitmapFactory.decodeByteArray(
        foto,
        0,
        foto.size
    ) ?: return null

    return Experiencia(
        foto = bitmap,
        avaliacao = avaliacao,
        comentario = comentario,
        eventoNome = eventoNome,
        eventoId = eventoId,
        id = id
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Navegacao() {

    val navController = rememberNavController()

    // Acessa o contexto do aplicativo.
    val contexto = LocalContext.current

    // Cria ou recupera o banco de dados.
    val banco = remember {
        BancoDeDados.getDatabase(contexto)
    }

    // Acessa as operações dos eventos.
    val eventoDao = remember {
        banco.eventoDao()
    }

    // Acessa as operações das experiências da galeria.
    val experienciaDao = remember {
        banco.experienciaDao()
    }

    // Observa os eventos salvos no banco.
    val eventos by eventoDao.listarTodos()
        .collectAsState(initial = emptyList())

    // Observa as publicações salvas no banco.
    val experienciasEntity by experienciaDao.listarTodas()
        .collectAsState(initial = emptyList())

    // Converte os registros do banco para o formato utilizado pela tela.
    val experiencias = remember(experienciasEntity) {
        experienciasEntity.mapNotNull {
            it.paraExperiencia()
        }
    }

    // Permite executar operações no banco em segundo plano.
    val escopo = rememberCoroutineScope()

    // Controla a consulta do clima.
    var climaCarregando by remember {
        mutableStateOf(false)
    }

    var climaAtual by remember {
        mutableStateOf<ApiClima.DadosClima?>(null)
    }

    var erroClima by remember {
        mutableStateOf<String?>(null)
    }

    var cidadeClima by remember {
        mutableStateOf("")
    }

    // Guarda a data do evento consultado.
    var dataEventoClima by remember {
        mutableStateOf("")
    }

    // Recupera a última aba utilizada.
    val ultimaAbaSalva by remember {
        lerUltimaAba(contexto)
    }.collectAsState(initial = "eventos")

    // Identifica o evento que está sendo alterado.
    var eventoEditandoId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    // Identifica a experiência que está sendo alterada.
    var experienciaEditando by remember {
        mutableStateOf<Experiencia?>(null)
    }

    // Procura um evento pelo nome ou cria um novo no banco.
    suspend fun obterOuCriarEvento(nome: String): Evento? {

        val nomeLimpo = nome.trim()

        if (nomeLimpo.isBlank()) {
            return null
        }

        // Evita cadastrar o mesmo evento duas vezes.
        val eventoExistente = eventos.firstOrNull {
            it.nome.trim().equals(nomeLimpo, ignoreCase = true)
        }

        if (eventoExistente != null) {
            return eventoExistente
        }

        // Cria um cadastro inicial para o novo evento.
        val novoEvento = Evento(
            nome = nomeLimpo,
            data = "",
            local = "",
            valor = "",
            estado = ""
        )

        // Insere o evento no banco e recebe o ID gerado.
        val novoId = eventoDao.inserir(novoEvento)

        return novoEvento.copy(id = novoId.toInt())
    }

    // Identifica qual aba está aberta.
    val entradaAtual by navController.currentBackStackEntryAsState()
    val rotaAtual = entradaAtual?.destination?.route

    // Abre a última aba utilizada.
    LaunchedEffect(ultimaAbaSalva) {

        val abaSalva = ultimaAbaSalva

        if (
            abaSalva == "eventos" ||
            abaSalva == "salvos" ||
            abaSalva == "galeria"
        ) {

            navController.navigate(abaSalva) {
                popUpTo("eventos") {
                    inclusive = false
                }
                launchSingleTop = true
            }
        }
    }

    Scaffold(

        // Barra superior roxa.
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Evibe",
                        color = Branco,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = RoxoPrincipal,
                    titleContentColor = Branco
                )
            )
        },

        // Barra inferior azul-escuro.
        bottomBar = {
            NavigationBar(
                containerColor = AzulEscuro
            ) {

                NavigationBarItem(
                    selected = rotaAtual == "eventos",
                    onClick = {

                        navController.navigate("eventos") {
                            launchSingleTop = true
                        }

                        escopo.launch {
                            salvarUltimaAba(contexto, "eventos")
                        }
                    },
                    icon = {
                        Text("🗓️")
                    },
                    label = {
                        Text("Eventos")
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedTextColor = Branco,
                        unselectedTextColor = Branco,
                        indicatorColor = Lilas
                    )
                )

                NavigationBarItem(
                    selected = rotaAtual == "salvos",
                    onClick = {

                        navController.navigate("salvos") {
                            launchSingleTop = true
                        }

                        escopo.launch {
                            salvarUltimaAba(contexto, "salvos")
                        }
                    },
                    icon = {
                        Text("🌟")
                    },
                    label = {
                        Text("Salvos")
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedTextColor = Branco,
                        unselectedTextColor = Branco,
                        indicatorColor = Lilas
                    )
                )

                NavigationBarItem(
                    selected = rotaAtual == "galeria",
                    onClick = {

                        navController.navigate("galeria") {
                            launchSingleTop = true
                        }

                        escopo.launch {
                            salvarUltimaAba(contexto, "galeria")
                        }
                    },
                    icon = {
                        Text("📷")
                    },
                    label = {
                        Text("Galeria")
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedTextColor = Branco,
                        unselectedTextColor = Branco,
                        indicatorColor = Lilas
                    )
                )
            }
        }

    ) { paddingValues ->

        NavHost(
            navController = navController,
            startDestination = "eventos",
            modifier = Modifier.padding(paddingValues)
        ) {

            // Tela de cadastro de eventos.
            composable("eventos") {

                NovoEvento(
                    eventoParaEditar = eventos.find {
                        it.id == eventoEditandoId
                    },

                    onSalvar = {
                            nome,
                            data,
                            local,
                            estado,
                            valor ->

                        escopo.launch {

                            if (eventoEditandoId != null) {

                                // Altera um evento existente.
                                val eventoAtual = eventos.firstOrNull {
                                    it.id == eventoEditandoId
                                }

                                if (eventoAtual != null) {

                                    eventoDao.atualizar(
                                        eventoAtual.copy(
                                            nome = nome,
                                            data = data,
                                            local = local,
                                            estado = estado,
                                            valor = valor
                                        )
                                    )
                                }

                                eventoEditandoId = null

                            } else {

                                // Cadastra um evento manualmente.
                                val novoEvento = Evento(
                                    nome = nome,
                                    data = data,
                                    local = local,
                                    estado = estado,
                                    valor = valor
                                )

                                eventoDao.inserir(novoEvento)
                            }
                        }
                    }
                )
            }

            // Tela de eventos salvos.
            composable("salvos") {

                TelaSalvos(
                    eventos = eventos,

                    onAlterar = { evento ->

                        eventoEditandoId = evento.id

                        navController.navigate("eventos") {
                            launchSingleTop = true
                        }
                    },

                    onApagar = { evento ->

                        // Exclui apenas o cadastro do evento.
                        // As publicações da galeria são mantidas.
                        escopo.launch {
                            eventoDao.excluir(evento)
                        }
                    },

                    // Consulta o clima da cidade e da UF do evento.
                    onVerClima = { evento ->

                        cidadeClima = if (evento.estado.isNotBlank()) {
                            "${evento.local} - ${evento.estado}"
                        } else {
                            evento.local
                        }

                        dataEventoClima = evento.data
                        climaAtual = null
                        erroClima = null

                        if (evento.local.isBlank()) {

                            erroClima =
                                "Cadastre a cidade do evento para consultar o clima."

                        } else if (evento.estado.isBlank()) {

                            erroClima =
                                "Edite o evento e selecione o estado para consultar o clima."

                        } else {

                            escopo.launch {

                                climaCarregando = true

                                try {

                                    climaAtual =
                                        ApiClima.buscarClimaPorCidade(
                                            evento.local,
                                            evento.estado
                                        )

                                } catch (e: Exception) {

                                    erroClima =
                                        "Não foi possível consultar o clima. ${e.message ?: "Verifique sua conexão."}"

                                } finally {

                                    climaCarregando = false
                                }
                            }
                        }
                    },

                    // Envia os dados do clima para a tela.
                    climaCarregando = climaCarregando,
                    climaAtual = climaAtual,
                    erroClima = erroClima,
                    cidadeClima = cidadeClima,
                    dataEventoClima = dataEventoClima,

                    // Fecha a janela do clima.
                    onFecharClima = {

                        cidadeClima = ""
                        dataEventoClima = ""
                        climaAtual = null
                        erroClima = null
                        climaCarregando = false
                    }
                )
            }

            // Tela da galeria.
            composable("galeria") {

                TelaGaleria(
                    experiencias = experiencias,
                    experienciaEditando = experienciaEditando,
                    eventos = eventos,

                    // Publica uma experiência e salva no Room.
                    onPublicar = { experiencia ->

                        escopo.launch {

                            val evento = experiencia.eventoId
                                ?.let { id ->
                                    eventos.find { it.id == id }
                                }
                                ?: obterOuCriarEvento(
                                    experiencia.eventoNome
                                )

                            if (evento != null) {

                                val experienciaSalva =
                                    experiencia.copy(
                                        eventoId = evento.id,
                                        eventoNome = evento.nome
                                    )

                                experienciaDao.inserir(
                                    experienciaSalva.paraEntidade()
                                )
                            }
                        }
                    },

                    // Seleciona a experiência para edição.
                    onAlterar = { experiencia ->
                        experienciaEditando = experiencia
                    },

                    // Salva as alterações sem duplicar a publicação.
                    onSalvarAlteracao = {
                            experienciaAntiga,
                            experienciaNova ->

                        escopo.launch {

                            val nomeMudou = !experienciaNova.eventoNome
                                .trim()
                                .equals(
                                    experienciaAntiga.eventoNome.trim(),
                                    ignoreCase = true
                                )

                            val eventoSelecionado =
                                experienciaNova.eventoId
                                    ?.let { id ->
                                        eventos.find { it.id == id }
                                    }
                                    ?: if (nomeMudou) {
                                        obterOuCriarEvento(
                                            experienciaNova.eventoNome
                                        )
                                    } else {
                                        eventos.find {
                                            it.id == experienciaAntiga.eventoId
                                        }
                                    }

                            val experienciaAtualizada =
                                if (eventoSelecionado != null) {

                                    experienciaNova.copy(
                                        eventoId = eventoSelecionado.id,
                                        eventoNome = eventoSelecionado.nome
                                    )

                                } else {

                                    experienciaNova.copy(
                                        eventoId = null
                                    )
                                }

                            experienciaDao.atualizar(
                                experienciaAtualizada.paraEntidade()
                            )

                            experienciaEditando = null
                        }
                    },

                    // Exclui a experiência após a confirmação.
                    onExcluir = { experiencia ->

                        escopo.launch {
                            experienciaDao.excluirPorId(experiencia.id)
                        }
                    },

                    // Cancela a edição.
                    onCancelarAlteracao = {
                        experienciaEditando = null
                    }
                )
            }
        }
    }
}