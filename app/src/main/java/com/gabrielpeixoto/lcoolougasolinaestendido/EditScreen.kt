package com.gabrielpeixoto.lcoolougasolinaestendido

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController

@Composable
fun EditScreen(navController: NavController, id: String?) {

    val context = LocalContext.current
    val postos = PostoStorage.carregar(context)

    val postoIndex = postos.indexOfFirst { it.id == id }

    if (postoIndex == -1) {
        Text("Posto não encontrado")
        return
    }

    val posto = postos[postoIndex]

    var nome by remember { mutableStateOf(posto.nome) }
    var alcool by remember { mutableStateOf(posto.alcool.toString()) }
    var gasolina by remember { mutableStateOf(posto.gasolina.toString()) }

    Column {

        TextField(value = nome, onValueChange = { nome = it })
        TextField(value = alcool, onValueChange = { alcool = it })
        TextField(value = gasolina, onValueChange = { gasolina = it })

        Button(onClick = {

            val atualizado = posto.copy(
                nome = nome,
                alcool = alcool.toDoubleOrNull() ?: 0.0,
                gasolina = gasolina.toDoubleOrNull() ?: 0.0
            )

            postos[postoIndex] = atualizado

            PostoStorage.salvar(context, postos)

            navController.popBackStack()
        }) {
            Text("Salvar edição")
        }
    }
}