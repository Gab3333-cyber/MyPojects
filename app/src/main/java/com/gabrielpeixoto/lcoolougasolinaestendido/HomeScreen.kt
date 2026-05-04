package com.gabrielpeixoto.lcoolougasolinaestendido

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.saveable.rememberSaveable
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import android.annotation.SuppressLint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.gms.location.LocationServices
import android.Manifest
import android.widget.Toast
import android.content.Intent
import android.net.Uri
import com.google.android.gms.common.internal.StringResourceValueReader
import androidx.compose.ui.res.stringResource

fun abrirNoMapa(context: Context, latitude: Double, longitude: Double, nome: String) {
    val uri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($nome)")

    val intent = Intent(Intent.ACTION_VIEW, uri)
    intent.setPackage("com.google.android.apps.maps") // força Google Maps

    context.startActivity(intent)
}
@SuppressLint("MissingPermission")
fun pegarLocalizacao(
    context: Context,
    onResult: (Double, Double) -> Unit
) {
    val fusedLocationClient =
        LocationServices.getFusedLocationProviderClient(context)

    fusedLocationClient.lastLocation
        .addOnSuccessListener { location ->
            if (location != null) {
                onResult(location.latitude, location.longitude)
            }
        }
}
fun salvarSwitch(context: Context, valor: Boolean) {
    val prefs = context.getSharedPreferences("config", Context.MODE_PRIVATE)
    prefs.edit().putBoolean("usar75", valor).apply()
}

fun lerSwitch(context: Context): Boolean {
    val prefs = context.getSharedPreferences("config", Context.MODE_PRIVATE)
    return prefs.getBoolean("usar75", false)
}
@Composable
fun HomeScreen(navController: NavController) {


    val context = LocalContext.current
    var latitude by remember { mutableStateOf<Double?>(null) }
    var longitude by remember { mutableStateOf<Double?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            pegarLocalizacao(context) { lat, lon ->
                latitude = lat
                longitude = lon
            }
        }
    }

    LaunchedEffect(Unit) {
        permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }
    var postos by remember { mutableStateOf(PostoStorage.carregar(context)) }

    var usar75 by remember {
        mutableStateOf(lerSwitch(context))
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        // FORMULÁRIO
        FormularioPosto(
            navController = navController,
            usar75 = usar75,
            onToggle = { usar75 = it },
            onSalvar = { nome, alcool, gasolina ->

                val novoPosto = Posto(
                    nome = nome,
                    alcool = alcool.toDoubleOrNull() ?: 0.0,
                    gasolina = gasolina.toDoubleOrNull() ?: 0.0,
                    data = "",
                    latitude = latitude,
                    longitude = longitude
                )

                val existente = postos.find { it.nome == novoPosto.nome }

                if (existente != null) {

                    existente.alcool = novoPosto.alcool
                    existente.gasolina = novoPosto.gasolina
                } else {
                    postos.add(novoPosto)
                }

                PostoStorage.salvar(context, postos)
                postos = PostoStorage.carregar(context) // ← força atualização
            },
            context = context
        )

        HorizontalDivider()

        // LISTA
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 8.dp)
        ) {
            items(postos){ posto ->

                val limite = if (usar75) 0.75 else 0.70

                val melhor = if (posto.alcool <= posto.gasolina * limite)
                    "Álcool"
                else
                    "Gasolina"

                Column(modifier = Modifier.padding(8.dp)) {
                    Text(stringResource(id=R.string.Station,posto.nome))
                    Text(stringResource(id=R.string.Alcohol,posto.alcool))
                    Text(stringResource(id=R.string.Gas,posto.gasolina))
                    Text(stringResource(id=R.string.Best,melhor))
                    Button(
                        onClick = {
                            if (posto.latitude != null && posto.longitude != null) {
                                abrirNoMapa(
                                    context,
                                    posto.latitude,
                                    posto.longitude,
                                    posto.nome
                                )
                            }
                        }
                    ) {
                        Text(stringResource(id=R.string.See_at_the_Map))
                    }
                    Button(
                        onClick = {
                            postos.remove(posto)
                            PostoStorage.salvar(context, postos)
                        }
                    ) {
                        Text(stringResource(id = R.string.Exclude))
                    }
                }
            }
        }
    }
}
fun melhorCombustivel(alcool: Double, gasolina: Double, regra: Double): String {
    return if (alcool <= gasolina * regra) "Álcool" else "Gasolina"
}
@Composable
fun FormularioPosto(
    navController: NavController,
    usar75: Boolean,
    onToggle: (Boolean) -> Unit,
    onSalvar: (String, String, String) -> Unit,
    context: Context
) {

    var nome by remember { mutableStateOf("") }
    var alcool by remember { mutableStateOf("") }
    var gasolina by remember { mutableStateOf("") }

    // cálculo automático
    val alcoolValor = alcool.toDoubleOrNull()
    val gasolinaValor = gasolina.toDoubleOrNull()

    val percentual = if (usar75) 0.75 else 0.70

    val melhor = if (alcoolValor != null && gasolinaValor != null) {
        if (alcoolValor <= gasolinaValor * percentual)
            stringResource(id= R.string.Alcohol)
        else
            stringResource(id= R.string.Gas)
    } else ""

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {

        Text(stringResource(id= R.string.Add_Post))

        Spacer(modifier = Modifier.height(16.dp))

        // Nome
        TextField(
            value = nome,
            onValueChange = { nome = it },
            label = { Text(stringResource(id= R.string.Station_Name)) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Álcool
        TextField(
            value = alcool,
            onValueChange = { alcool = it },
            label = { Text(stringResource(id= R.string.Alcohol_Price)) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Gasolina
        TextField(
            value = gasolina,
            onValueChange = { gasolina = it },
            label = { Text(stringResource(id = R.string.Gas_Price)) },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // 🔘 Checkbox 70% / 75%
        Row(verticalAlignment = Alignment.CenterVertically) {

            Checkbox(
                checked = usar75,
                onCheckedChange = {
                    onToggle(it)
                    salvarSwitch(context, it)
                }
            )

            Text(
                "75%"
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 🧠 Resultado automático
        Text(stringResource(id = R.string.Best_Fuel , melhor))

        Spacer(modifier = Modifier.height(16.dp))

        // 💾 Salvar
        Button(
            onClick = {
                onSalvar(nome, alcool, gasolina)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(id = R.string.Save))
        }

        Spacer(modifier = Modifier.height(8.dp))

        // 📋 Ir pra lista
        Button(
            onClick = {
                navController.navigate("lista")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(id = R.string.Lists))
        }
    }
}
data class Posto(
    val id: String = System.currentTimeMillis().toString(),
    var nome: String, // ← mudar pra var
    var alcool: Double,
    var gasolina: Double,
    val data: String,
    val latitude: Double? = null,
    val longitude: Double? = null
)