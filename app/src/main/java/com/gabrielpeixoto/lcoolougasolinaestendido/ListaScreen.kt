package com.gabrielpeixoto.lcoolougasolinaestendido

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import android.Manifest
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource

@Composable
fun ListaScreen(navController: NavController) {

    val context = LocalContext.current

    val postos = remember {
        mutableStateListOf<Posto>().apply {
            addAll(PostoStorage.carregar(context))
        }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column {
            Text(stringResource(id = R.string.Stations_List))

            LazyColumn {
                items(postos) { posto ->
                    Button(onClick = {
                        navController.navigate("detalhe/${posto.id}")
                    }) {
                        Text(posto.nome)
                    }
                }
            }
            HorizontalDivider()
            Button(onClick = {
                navController.popBackStack()
            }) {
                Text(stringResource(id = R.string.Return))
            }
        }
    }
}