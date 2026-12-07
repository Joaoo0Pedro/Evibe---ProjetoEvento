
package com.example.projetoevento

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Cria o DataStore do aplicativo
private val Context.dataStore by preferencesDataStore(
    name = "preferencias_usuario"
)

// Chave que identifica a última aba acessada
private val ULTIMA_ABA = stringPreferencesKey("ultima_aba")

// Função para ler a última aba salva
fun lerUltimaAba(contexto: Context): Flow<String?> {
    return contexto.dataStore.data.map { preferencias ->
        preferencias[ULTIMA_ABA]
    }
}

// Função para salvar a última aba acessada
suspend fun salvarUltimaAba(contexto: Context, aba: String) {
    contexto.dataStore.edit { preferencias ->
        preferencias[ULTIMA_ABA] = aba
    }
}
