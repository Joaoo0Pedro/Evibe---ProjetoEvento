
package com.example.projetoevento

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projetoevento.ui.theme.Branco
import com.example.projetoevento.ui.theme.LilasBotao
import java.util.UUID

// Representa uma experiência publicada na galeria
data class Experiencia(
    val foto: Bitmap,
    val avaliacao: Int,
    val comentario: String,
    val eventoNome: String = "",
    val eventoId: Int? = null,
    val id: String = UUID.randomUUID().toString()
)

@Composable
fun TelaGaleria(
    experiencias: List<Experiencia>,
    experienciaEditando: Experiencia?,
    eventos: List<Evento>,
    onPublicar: (Experiencia) -> Unit,
    onAlterar: (Experiencia) -> Unit,
    onSalvarAlteracao: (Experiencia, Experiencia) -> Unit,
    onExcluir: (Experiencia) -> Unit,
    onCancelarAlteracao: () -> Unit
) {
    val contexto = LocalContext.current

    // Objetos complexos ficam com remember.
    var experienciaParaExcluir by remember {
        mutableStateOf<Experiencia?>(null)
    }

    // Controla as janelas
    var mostrarOpcoes by rememberSaveable {
        mutableStateOf(false)
    }
    var mostrarPublicacao by rememberSaveable {
        mutableStateOf(false)
    }
    var mostrarSelecaoEvento by rememberSaveable {
        mutableStateOf(false)
    }
    var mostrarOutroEvento by rememberSaveable {
        mutableStateOf(false)
    }

    // Dados da publicação
    var fotoSelecionada by remember {
        mutableStateOf<Bitmap?>(null)
    }
    var avaliacaoSelecionada by rememberSaveable {
        mutableIntStateOf(0)
    }
    var comentario by rememberSaveable {
        mutableStateOf("")
    }
    var modoEdicao by rememberSaveable {
        mutableStateOf(false)
    }

    // Evento escolhido para a publicação
    var eventoSelecionadoId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }
    var eventoSelecionadoNome by rememberSaveable {
        mutableStateOf("")
    }
    var nomeOutroEvento by rememberSaveable {
        mutableStateOf("")
    }

    // Limpa os dados de evento ao começar uma nova publicação
    fun limparEventoSelecionado() {
        eventoSelecionadoId = null
        eventoSelecionadoNome = ""
        nomeOutroEvento = ""
    }

    // Abre a câmera do aparelho
    val tirarFoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            fotoSelecionada = bitmap
            avaliacaoSelecionada = 0
            comentario = ""
            modoEdicao = false
            limparEventoSelecionado()
            onCancelarAlteracao()
            mostrarPublicacao = true
        } else {
            Toast.makeText(
                contexto,
                "Foto não adicionada. Você pode tentar novamente quando quiser!",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Abre a galeria do celular
    val escolherFoto = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                val bitmap = contexto.contentResolver
                    .openInputStream(uri)
                    ?.use { entrada ->
                        BitmapFactory.decodeStream(entrada)
                    }

                if (bitmap != null) {
                    fotoSelecionada = bitmap
                    avaliacaoSelecionada = 0
                    comentario = ""
                    modoEdicao = false
                    limparEventoSelecionado()
                    onCancelarAlteracao()
                    mostrarPublicacao = true
                } else {
                    Toast.makeText(
                        contexto,
                        "Não foi possível carregar a foto.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    contexto,
                    "Erro ao abrir a foto.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Cancela a publicação ou edição
    fun cancelarPublicacao() {
        mostrarPublicacao = false
        fotoSelecionada = null
        avaliacaoSelecionada = 0
        comentario = ""
        modoEdicao = false
        limparEventoSelecionado()
        onCancelarAlteracao()
    }

    // Detecta a orientação da tela
    val configuracao = LocalConfiguration.current
    val telaHorizontal =
        configuracao.screenWidthDp > configuracao.screenHeightDp

    val tamanhoTitulo = if (telaHorizontal) 18.sp else 24.sp
    val tamanhoDescricao = if (telaHorizontal) 10.sp else 14.sp
    val espacamento = if (telaHorizontal) 8.dp else 16.dp
    val paddingTela = if (telaHorizontal) 8.dp else 16.dp
    val paddingBotao = if (telaHorizontal) 2.dp else 8.dp

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Imagem de fundo
        Image(
            painter = painterResource(id = R.drawable.galeria),
            contentDescription = "Fundo da galeria",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Uma única lista para o cabeçalho e as fotos.
        // Assim, todo o conteúdo rola junto.
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x66050A25)),
            contentPadding = PaddingValues(
                horizontal = paddingTela,
                vertical = paddingTela
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(espacamento)
        ) {
            // Cabeçalho: também faz parte da rolagem.
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(espacamento)
                ) {
                    Text(
                        text = "MEUS MELHORES MOMENTOS",
                        color = Branco,
                        fontSize = tamanhoTitulo,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Guarde e compartilhe as lembranças dos eventos que você viveu!",
                        color = Branco,
                        fontSize = tamanhoDescricao,
                        textAlign = TextAlign.Center
                    )

                    Button(
                        onClick = {
                            mostrarOpcoes = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(
                            horizontal = 12.dp,
                            vertical = paddingBotao
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LilasBotao
                        )
                    ) {
                        Text(
                            text = "📷 Compartilhe sua experiência",
                            color = Branco,
                            fontWeight = FontWeight.Bold,
                            fontSize = tamanhoDescricao
                        )
                    }
                }
            }

            // Mensagem quando não existem fotos.
            if (experiencias.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Suas experiências aparecerão aqui!",
                            color = Branco,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                // Cada experiência faz parte da mesma lista rolável.
                items(
                    items = experiencias,
                    key = { experiencia -> experiencia.id }
                ) { experiencia ->

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color(0x99050A25),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Nome do evento
                        Text(
                            text = experiencia.eventoNome,
                            color = Branco,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // Foto publicada
                        Image(
                            bitmap = experiencia.foto.asImageBitmap(),
                            contentDescription = "Foto da experiência",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (telaHorizontal) 140.dp else 200.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )

                        // Avaliação publicada
                        Text(
                            text = "Avaliação: " +
                                    "★".repeat(experiencia.avaliacao) +
                                    "☆".repeat(5 - experiencia.avaliacao),
                            color = Color(0xFFFFD54F),
                            fontSize = 22.sp
                        )

                        // Comentário opcional
                        if (experiencia.comentario.isNotBlank()) {
                            Text(
                                text = experiencia.comentario,
                                color = Branco
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onAlterar(experiencia)

                                    fotoSelecionada = experiencia.foto
                                    avaliacaoSelecionada =
                                        experiencia.avaliacao
                                    comentario = experiencia.comentario

                                    eventoSelecionadoNome =
                                        experiencia.eventoNome

                                    eventoSelecionadoId =
                                        eventos.firstOrNull {
                                            it.id == experiencia.eventoId
                                        }?.id

                                    modoEdicao = true
                                    mostrarPublicacao = true
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = LilasBotao
                                )
                            ) {
                                Text(
                                    text = "✏️ Alterar",
                                    color = Branco
                                )
                            }

                            Button(
                                onClick = {
                                    experienciaParaExcluir = experiencia
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF763B70)
                                )
                            ) {
                                Text(
                                    text = "🗑️ Excluir",
                                    color = Branco
                                )
                            }
                        }
                    }
                }
            }
        }

        // Escolher entre câmera e galeria
        if (mostrarOpcoes) {
            AlertDialog(
                onDismissRequest = {
                    mostrarOpcoes = false
                },
                title = {
                    Text("Compartilhe sua experiência")
                },
                text = {
                    Text("Como você quer adicionar sua foto?")
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            mostrarOpcoes = false
                            tirarFoto.launch()
                        }
                    ) {
                        Text("Tirar foto")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            mostrarOpcoes = false
                            escolherFoto.launch("image/*")
                        }
                    ) {
                        Text("Escolher da galeria")
                    }
                }
            )
        }

        // Escolher um evento já cadastrado ou informar outro
        if (mostrarSelecaoEvento) {
            AlertDialog(
                onDismissRequest = {
                    mostrarSelecaoEvento = false
                },
                title = {
                    Text("Sobre qual evento é essa foto?")
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (eventos.isEmpty()) {
                            Text(
                                "Você ainda não tem eventos cadastrados. " +
                                        "Escolha 'Outro evento' para informar o nome."
                            )
                        }

                        eventos.forEach { evento ->
                            TextButton(
                                onClick = {
                                    eventoSelecionadoId = evento.id
                                    eventoSelecionadoNome = evento.nome
                                    mostrarSelecaoEvento = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = evento.nome,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        TextButton(
                            onClick = {
                                nomeOutroEvento = ""
                                mostrarSelecaoEvento = false
                                mostrarOutroEvento = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "＋ Outro evento",
                                color = Color(0xFF763B70)
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            mostrarSelecaoEvento = false
                        }
                    ) {
                        Text("Fechar")
                    }
                }
            )
        }

        // Digitar o nome de um evento novo
        if (mostrarOutroEvento) {
            AlertDialog(
                onDismissRequest = {
                    mostrarOutroEvento = false
                },
                title = {
                    Text("Adicionar outro evento")
                },
                text = {
                    OutlinedTextField(
                        value = nomeOutroEvento,
                        onValueChange = {
                            nomeOutroEvento = it
                        },
                        label = {
                            Text("Nome do evento")
                        },
                        placeholder = {
                            Text("Ex.: Festival de música")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val nomeLimpo = nomeOutroEvento.trim()

                            if (nomeLimpo.isNotBlank()) {
                                val eventoExistente = eventos.firstOrNull {
                                    it.nome.trim().equals(
                                        nomeLimpo,
                                        ignoreCase = true
                                    )
                                }

                                eventoSelecionadoId =
                                    eventoExistente?.id

                                eventoSelecionadoNome =
                                    eventoExistente?.nome ?: nomeLimpo

                                mostrarOutroEvento = false
                            } else {
                                Toast.makeText(
                                    contexto,
                                    "Digite o nome do evento.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    ) {
                        Text("Confirmar")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            mostrarOutroEvento = false
                        }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // Janela de publicação ou alteração
        if (mostrarPublicacao && fotoSelecionada != null) {
            AlertDialog(
                onDismissRequest = {
                    cancelarPublicacao()
                },
                title = {
                    Text(
                        if (modoEdicao) {
                            "Alterar experiência"
                        } else {
                            "Publicar experiência"
                        }
                    )
                },
                text = {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Prévia da foto
                        Image(
                            bitmap = fotoSelecionada!!.asImageBitmap(),
                            contentDescription = "Prévia da foto",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (telaHorizontal) 100.dp else 160.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )

                        // Evento relacionado à foto
                        Text(
                            text = "Evento: " +
                                    if (eventoSelecionadoNome.isBlank()) {
                                        "Nenhum selecionado"
                                    } else {
                                        eventoSelecionadoNome
                                    },
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold
                        )

                        TextButton(
                            onClick = {
                                mostrarSelecaoEvento = true
                            }
                        ) {
                            Text(
                                if (eventoSelecionadoNome.isBlank()) {
                                    "Selecionar evento"
                                } else {
                                    "Alterar evento"
                                }
                            )
                        }

                        Text(
                            text = "Como você avalia essa experiência?",
                            textAlign = TextAlign.Center
                        )

                        // Estrelas selecionáveis
                        Row(
                            horizontalArrangement = Arrangement.Center
                        ) {
                            (1..5).forEach { estrela ->
                                Text(
                                    text = if (
                                        estrela <= avaliacaoSelecionada
                                    ) "★" else "☆",
                                    color = Color(0xFFFFC107),
                                    fontSize = 32.sp,
                                    modifier = Modifier
                                        .clickable {
                                            avaliacaoSelecionada = estrela
                                        }
                                        .padding(2.dp)
                                )
                            }
                        }

                        Text(
                            text = if (avaliacaoSelecionada == 0) {
                                "Selecione uma avaliação"
                            } else {
                                "$avaliacaoSelecionada de 5 estrelas"
                            },
                            textAlign = TextAlign.Center
                        )

                        // Comentário opcional
                        OutlinedTextField(
                            value = comentario,
                            onValueChange = {
                                comentario = it
                            },
                            label = {
                                Text("Comentário (opcional)")
                            },
                            placeholder = {
                                Text("Conte como foi sua experiência...")
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val foto = fotoSelecionada

                            if (
                                foto != null &&
                                avaliacaoSelecionada in 1..5 &&
                                eventoSelecionadoNome.isNotBlank()
                            ) {
                                val experienciaNova = Experiencia(
                                    foto = foto,
                                    avaliacao = avaliacaoSelecionada,
                                    comentario = comentario.trim(),
                                    eventoNome = eventoSelecionadoNome.trim(),
                                    eventoId = eventoSelecionadoId,
                                    id = if (
                                        modoEdicao &&
                                        experienciaEditando != null
                                    ) {
                                        experienciaEditando.id
                                    } else {
                                        UUID.randomUUID().toString()
                                    }
                                )

                                if (
                                    modoEdicao &&
                                    experienciaEditando != null
                                ) {
                                    onSalvarAlteracao(
                                        experienciaEditando,
                                        experienciaNova
                                    )
                                } else {
                                    onPublicar(experienciaNova)
                                }

                                val estavaEditando = modoEdicao

                                fotoSelecionada = null
                                avaliacaoSelecionada = 0
                                comentario = ""
                                modoEdicao = false
                                mostrarPublicacao = false
                                limparEventoSelecionado()
                                onCancelarAlteracao()

                                Toast.makeText(
                                    contexto,
                                    if (estavaEditando) {
                                        "Experiência alterada!"
                                    } else {
                                        "Experiência publicada!"
                                    },
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                Toast.makeText(
                                    contexto,
                                    "Selecione um evento e uma avaliação.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        enabled = avaliacaoSelecionada in 1..5 &&
                                eventoSelecionadoNome.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LilasBotao
                        )
                    ) {
                        Text(
                            text = if (modoEdicao) {
                                "Salvar alterações"
                            } else {
                                "Publicar experiência"
                            },
                            color = Branco
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            cancelarPublicacao()
                        }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }

        // Confirmação de exclusão da publicação
        if (experienciaParaExcluir != null) {
            AlertDialog(
                onDismissRequest = {
                    experienciaParaExcluir = null
                },
                title = {
                    Text("Excluir experiência?")
                },
                text = {
                    Text(
                        "Tem certeza de que deseja excluir esta experiência? " +
                                "Essa ação não poderá ser desfeita."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            experienciaParaExcluir?.let { experiencia ->
                                onExcluir(experiencia)

                                Toast.makeText(
                                    contexto,
                                    "Experiência excluída!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            experienciaParaExcluir = null
                        }
                    ) {
                        Text(
                            "Excluir",
                            color = Color(0xFF763B70)
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            experienciaParaExcluir = null
                        }
                    ) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}
