package com.gabrielpeixoto.lcoolougasolinaestendido

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import android.Manifest
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource

@Composable
fun DetailScreen(navController: NavController, id: String?) {

    val context = LocalContext.current

    val postos = PostoStorage.carregar(context)

    val posto = postos.find { it.id == id?.trim() }

    val percentual = 0.75

    val melhor = posto?.let {
        if (it.alcool <= it.gasolina * percentual) "Álcool" else "Gasolina"
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column {

            if (posto == null) {
                Text(stringResource(id = R.string.Station_not_finded))
            } else {
                Text(stringResource(id = R.string.name,posto.nome))
                Text(stringResource(id = R.string.Alcohol,posto.alcool))//alcool
                Text(stringResource(id = R.string.Gas,posto.gasolina))//Gasolina
                Text("Melhor: $melhor")//Best
                Button(onClick = {
                    navController.navigate("edit/${posto.id}")
                }) {
                    Text(stringResource(id = R.string.Edit))
                }
            }

            Button(onClick = {
                navController.popBackStack()
            }) {
                Text(stringResource(id = R.string.Return))
            }
        }
    }
}