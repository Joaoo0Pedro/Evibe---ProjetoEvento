package com.example.projetoevento

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "eventos")
data class Evento(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nome: String,
    val data: String,
    val local: String,
    val valor: String,
    val estado: String = ""
)