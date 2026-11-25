package com.makita.controlstock.ui.screens

import androidx.navigation.NavHostController
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.gson.Gson
import com.makita.controlstock.ModoLectura
import com.makita.controlstock.data.model.CapturaPendiente
import com.makita.controlstock.data.network.ItemResponse
import com.makita.controlstock.data.network.RetrofitClient.apiService
import com.makita.controlstock.data.network.TransferRequest
import com.makita.controlstock.data.network.TransferenciaPendienteResponse
import com.makita.controlstock.data.network.TransferenciaResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import androidx.compose.ui.graphics.Color
import com.makita.controlstock.data.network.CapturaSolicitudResponse
import com.makita.controlstock.data.network.CrearTransferenciaSolicitudRequest
import com.makita.controlstock.session.Sesion
import com.makita.controlstock.ui.theme.MakitaCeleste
import com.makita.controlstock.ui.theme.MakitaNaranjosuave
import com.makita.controlstock.ui.theme.MakitaTeal



@Composable
fun RevisarSolicitudTrasladoScreen(
    navController: NavHostController,
    docEntrySAP: Int,
    docNum: Int
) {

    var capturas by remember {
        mutableStateOf<List<CapturaSolicitudResponse>>(emptyList())
    }

    var cargando by remember { mutableStateOf(true) }
    var mensajeError by remember { mutableStateOf("") }
    var recargaCapturas by remember { mutableStateOf(0) }

    var enviandoASAP by remember { mutableStateOf(false) }
    var mostrarDialogoEnvioSAP by remember { mutableStateOf(false) }
    var envioSAPExitoso by remember { mutableStateOf(false) }
    var mensajeEnvioSAP by remember { mutableStateOf("") }

    var numeroTransferenciaSAP by remember {
        mutableStateOf<Int?>(null)
    }

    //=====================================================
    // ELIMINACION
    //=====================================================

    var eliminando by remember { mutableStateOf(false) }

    var capturaAEliminar by remember {
        mutableStateOf<CapturaSolicitudResponse?>(null)
    }

    var mostrarConfirmarEliminar by remember {
        mutableStateOf(false)
    }

    var mostrarConfirmarEliminarTodo by remember {
        mutableStateOf(false)
    }

    var mostrarResultadoEliminacion by remember {
        mutableStateOf(false)
    }

    var eliminacionExitosa by remember {
        mutableStateOf(false)
    }

    var mensajeEliminacion by remember {
        mutableStateOf("")
    }

    val coroutineScope = rememberCoroutineScope()

    val idCabecera = capturas.firstOrNull()?.IdCabecera
    val estadoSolicitud = capturas.firstOrNull()?.Estado ?: ""

    //=====================================================
    // CONSULTAR CAPTURAS
    //=====================================================

    LaunchedEffect(docEntrySAP, recargaCapturas) {

        cargando = true
        mensajeError = ""
        capturas = emptyList()

        try {

            Log.d(
                "*MAKITA*TRASLADO*",
                "CONSULTANDO CAPTURAS | DocEntryOWTQ=$docEntrySAP"
            )

            val respuesta = withContext(Dispatchers.IO) {
                apiService.obtenerCapturasSolicitud(docEntrySAP)
            }

            if (respuesta.success) {

                capturas = respuesta.data

                Log.d(
                    "*MAKITA*TRASLADO*",
                    "CAPTURAS ENCONTRADAS: ${capturas.size}"
                )

            } else {

                mensajeError = respuesta.message
                    ?: "No fue posible consultar las capturas."
            }

        } catch (e: kotlinx.coroutines.CancellationException) {

            throw e

        } catch (e: Exception) {

            Log.e(
                "*MAKITA*TRASLADO*",
                "ERROR CONSULTANDO CAPTURAS",
                e
            )

            mensajeError = "Error al consultar las capturas de la solicitud."

        } finally {

            cargando = false
        }
    }

    //=====================================================
    // ENVIAR TRANSFERENCIA A SAP
    //=====================================================

    fun enviarSolicitudASAP() {

        if (
            enviandoASAP ||
            eliminando ||
            cargando ||
            capturas.isEmpty() ||
            idCabecera == null ||
            estadoSolicitud != "LISTA" ||
            capturas.any { it.Procesado }
        ) {
            return
        }

        enviandoASAP = true
        mostrarDialogoEnvioSAP = false
        envioSAPExitoso = false
        mensajeEnvioSAP = ""
        numeroTransferenciaSAP = null

        coroutineScope.launch {

            try {

                Log.d(
                    "*MAKITA*TRASLADO*",
                    "ENVIANDO SOLICITUD A SAP | IdCabecera=$idCabecera"
                )

                val respuesta = withContext(Dispatchers.IO) {

                    apiService.crearTransferenciaSolicitud(
                        CrearTransferenciaSolicitudRequest(
                            idCabecera = idCabecera
                        )
                    )
                }

                if (respuesta.success) {

                    envioSAPExitoso = true
                    numeroTransferenciaSAP = respuesta.docNum

                    mensajeEnvioSAP =
                        "La transferencia se creó correctamente en SAP."

                    Log.d(
                        "*MAKITA*TRASLADO*",
                        "TRANSFERENCIA CREADA | " +
                                "DocEntry=${respuesta.docEntry} | " +
                                "DocNum=${respuesta.docNum}"
                    )

                    recargaCapturas++

                } else {

                    envioSAPExitoso = false

                    mensajeEnvioSAP = respuesta.message
                        ?: "No fue posible enviar la solicitud a SAP."
                }

                mostrarDialogoEnvioSAP = true

            } catch (e: kotlinx.coroutines.CancellationException) {

                throw e

            } catch (e: retrofit2.HttpException) {

                val cuerpoError = try {
                    e.response()?.errorBody()?.string()
                } catch (_: Exception) {
                    null
                }

                val mensajeBackend = try {

                    org.json.JSONObject(cuerpoError ?: "")
                        .optString("message")
                        .takeIf {
                            it.isNotBlank() && it != "null"
                        }

                } catch (_: Exception) {
                    null
                }

                envioSAPExitoso = false

                mensajeEnvioSAP = mensajeBackend
                    ?: "Error HTTP ${e.code()} al enviar la transferencia."

                Log.e(
                    "*MAKITA*TRASLADO*",
                    "ERROR HTTP ENVIANDO A SAP",
                    e
                )

                mostrarDialogoEnvioSAP = true

            } catch (e: Exception) {

                envioSAPExitoso = false

                mensajeEnvioSAP =
                    "No fue posible confirmar el envío a SAP. " +
                            "Verifica el estado del documento antes de volver a intentarlo."

                Log.e(
                    "*MAKITA*TRASLADO*",
                    "ERROR ENVIANDO TRANSFERENCIA",
                    e
                )

                mostrarDialogoEnvioSAP = true

            } finally {

                enviandoASAP = false
            }
        }
    }

    //=====================================================
    // ELIMINAR UNA CAPTURA
    //=====================================================

    fun eliminarCaptura(idCaptura: Int) {

        if (eliminando || enviandoASAP) return

        eliminando = true
        mostrarConfirmarEliminar = false

        coroutineScope.launch {

            try {

                Log.d(
                    "*MAKITA*TRASLADO*",
                    "ELIMINANDO CAPTURA | IdCaptura=$idCaptura"
                )

                val respuesta = withContext(Dispatchers.IO) {

                    apiService.eliminarCapturaSolicitud(idCaptura)
                }

                eliminacionExitosa = respuesta.success

                mensajeEliminacion = respuesta.message
                    ?: "No fue posible eliminar la captura."

                if (respuesta.success) {

                    Log.d(
                        "*MAKITA*TRASLADO*",
                        "CAPTURA ELIMINADA | IdCaptura=$idCaptura"
                    )

                    recargaCapturas++
                }

                mostrarResultadoEliminacion = true

            } catch (e: kotlinx.coroutines.CancellationException) {

                throw e

            } catch (e: retrofit2.HttpException) {

                val cuerpoError = try {
                    e.response()?.errorBody()?.string()
                } catch (_: Exception) {
                    null
                }

                val mensajeBackend = try {

                    org.json.JSONObject(cuerpoError ?: "")
                        .optString("message")
                        .takeIf {
                            it.isNotBlank() && it != "null"
                        }

                } catch (_: Exception) {
                    null
                }

                eliminacionExitosa = false

                mensajeEliminacion = mensajeBackend
                    ?: "Error HTTP ${e.code()} al eliminar la captura."

                Log.e(
                    "*MAKITA*TRASLADO*",
                    "ERROR HTTP ELIMINANDO CAPTURA",
                    e
                )

                mostrarResultadoEliminacion = true

            } catch (e: Exception) {

                eliminacionExitosa = false

                mensajeEliminacion =
                    "No fue posible eliminar la captura."

                Log.e(
                    "*MAKITA*TRASLADO*",
                    "ERROR ELIMINANDO CAPTURA",
                    e
                )

                mostrarResultadoEliminacion = true

            } finally {

                eliminando = false
            }
        }
    }

    //=====================================================
    // ELIMINAR TODAS LAS CAPTURAS
    //=====================================================

    fun eliminarTodasLasCapturas(id: Int) {

        if (eliminando || enviandoASAP) return

        eliminando = true
        mostrarConfirmarEliminarTodo = false

        coroutineScope.launch {

            try {

                Log.d(
                    "*MAKITA*TRASLADO*",
                    "ELIMINANDO TODAS LAS CAPTURAS | IdCabecera=$id"
                )

                val respuesta = withContext(Dispatchers.IO) {

                    apiService.eliminarTodasCapturasSolicitud(id)
                }

                eliminacionExitosa = respuesta.success

                mensajeEliminacion = respuesta.message
                    ?: "No fue posible eliminar las capturas."

                if (respuesta.success) {

                    Log.d(
                        "*MAKITA*TRASLADO*",
                        "TODAS LAS CAPTURAS ELIMINADAS | " +
                                "Cantidad=${respuesta.cantidadEliminada}"
                    )

                    recargaCapturas++
                }

                mostrarResultadoEliminacion = true

            } catch (e: kotlinx.coroutines.CancellationException) {

                throw e

            } catch (e: retrofit2.HttpException) {

                val cuerpoError = try {
                    e.response()?.errorBody()?.string()
                } catch (_: Exception) {
                    null
                }

                val mensajeBackend = try {

                    org.json.JSONObject(cuerpoError ?: "")
                        .optString("message")
                        .takeIf {
                            it.isNotBlank() && it != "null"
                        }

                } catch (_: Exception) {
                    null
                }

                eliminacionExitosa = false

                mensajeEliminacion = mensajeBackend
                    ?: "Error HTTP ${e.code()} al eliminar las capturas."

                Log.e(
                    "*MAKITA*TRASLADO*",
                    "ERROR HTTP ELIMINANDO TODAS LAS CAPTURAS",
                    e
                )

                mostrarResultadoEliminacion = true

            } catch (e: Exception) {

                eliminacionExitosa = false

                mensajeEliminacion =
                    "No fue posible eliminar todas las capturas."

                Log.e(
                    "*MAKITA*TRASLADO*",
                    "ERROR ELIMINANDO TODAS LAS CAPTURAS",
                    e
                )

                mostrarResultadoEliminacion = true

            } finally {

                eliminando = false
            }
        }
    }

    //=====================================================
    // INTERFAZ PRINCIPAL
    //=====================================================

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFF2F2F2),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),

        bottomBar = {

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars),
                color = Color(0xFFF2F2F2),
                shadowElevation = 8.dp
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 8.dp,
                            vertical = 10.dp
                        ),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // VOLVER

                    Button(
                        onClick = {
                            navController.popBackStack()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RectangleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00695C),
                            contentColor = Color.White
                        )
                    ) {

                        Text(
                            text = "VOLVER",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    // ELIMINAR TODO

                    Button(
                        onClick = {
                            mostrarConfirmarEliminarTodo = true
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RectangleShape,
                        enabled = !cargando &&
                                !eliminando &&
                                !enviandoASAP &&
                                capturas.isNotEmpty() &&
                                idCabecera != null &&
                                capturas.none { it.Procesado },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFC62828),
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFFBDBDBD),
                            disabledContentColor = Color.White
                        )
                    ) {

                        Text(
                            text = if (eliminando) {
                                "ELIMINANDO..."
                            } else {
                                "ELIMINAR TODO"
                            },
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    // ENVIAR A SAP

                    Button(
                        onClick = {
                            enviarSolicitudASAP()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RectangleShape,
                        enabled = !cargando &&
                                !enviandoASAP &&
                                !eliminando &&
                                capturas.isNotEmpty() &&
                                idCabecera != null &&
                                estadoSolicitud == "LISTA" &&
                                capturas.none { it.Procesado },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4FC3F7),
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFFBDBDBD),
                            disabledContentColor = Color.White
                        )
                    ) {

                        Text(
                            text = if (enviandoASAP) {
                                "ENVIANDO..."
                            } else {
                                "ENVIAR A SAP"
                            },
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
        ) {

            //=================================================
            // ENCABEZADO
            //=================================================

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape,
                colors = CardDefaults.elevatedCardColors(
                    containerColor = Color(0xFF00695C)
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {

                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Volver",
                            tint = Color.White
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "REVISAR ITEMS CAPTURADOS",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Solicitud N°: $docNum",
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            //=================================================
            // CONTENIDO PRINCIPAL
            //=================================================

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(
                        horizontal = 12.dp,
                        vertical = 10.dp
                    )
            ) {

                Text(
                    text = "CAPTURAS REGISTRADAS: ${capturas.size}",
                    modifier = Modifier.fillMaxWidth(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (eliminando) {

                    Text(
                        text = "Procesando eliminación...",
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC62828)
                    )
                }

                if (cargando) {

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = "Consultando capturas...",
                            fontSize = 15.sp,
                            color = Color.DarkGray
                        )
                    }

                } else if (mensajeError.isNotBlank()) {

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.TopCenter
                    ) {

                        Text(
                            text = mensajeError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF4FC3F7))
                                .padding(12.dp),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                } else if (capturas.isEmpty()) {

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = "No hay capturas registradas para esta solicitud.",
                            fontSize = 15.sp,
                            color = Color.DarkGray
                        )
                    }

                } else {

                    //=================================================
                    // LISTADO DE CAPTURAS
                    //=================================================

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {

                        items(
                            items = capturas,
                            key = { it.IdCaptura }
                        ) { captura ->

                            ElevatedCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                colors = CardDefaults.elevatedCardColors(
                                    containerColor = Color.White
                                )
                            ) {

                                Column(
                                    modifier = Modifier.padding(8.dp)
                                ) {

                                    // ARTICULO

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFFE0E0E0))
                                            .padding(
                                                horizontal = 6.dp,
                                                vertical = 4.dp
                                            )
                                    ) {

                                        Text(
                                            text = "${captura.ItemCode} - " +
                                                    "${captura.ItemName ?: ""}",
                                            fontSize = 12.sp,
                                            color = Color.Red,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // CANTIDADES Y SERIE

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {

                                            Text(
                                                text = "SOLICITADO",
                                                color = Color.DarkGray,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )

                                            Text(
                                                text = captura.CantidadSolicitada.toInt().toString(),
                                                color = Color(0xFF1565C0),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }

                                        ElevatedCard(
                                            modifier = Modifier.weight(1f),
                                            shape = RectangleShape,
                                            colors = CardDefaults.elevatedCardColors(
                                                containerColor = Color.White
                                            )
                                        ) {

                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(5.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {

                                                Text(
                                                    text = "CAPTURADO",
                                                    color = Color.Black,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )

                                                Text(
                                                    text = captura.CantidadCapturada.toInt().toString(),
                                                    color = Color(0xFF1565C0),
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            }
                                        }

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {

                                            Text(
                                                text = "SERIE",
                                                color = Color.DarkGray,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold
                                            )

                                            Text(
                                                text = captura.NumeroSerie ?: "-",
                                                color = Color(0xFF1565C0),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // BODEGAS

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {

                                        Column(
                                            modifier = Modifier.weight(1f)
                                        ) {

                                            Text(
                                                text = "BODEGA ORIGEN",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.DarkGray
                                            )

                                            Text(
                                                text = captura.FromWhsCode ?: "",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1565C0)
                                            )

                                            Text(
                                                text = "Ubicacion: ${captura.BarCodeOrigen ?: "-"}",
                                                fontSize = 11.sp,
                                                color = Color.DarkGray
                                            )
                                        }

                                        Column(
                                            modifier = Modifier.weight(1f)
                                        ) {

                                            Text(
                                                text = "BODEGA DESTINO",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.DarkGray
                                            )

                                            Text(
                                                text = captura.ToWhsCode ?: "",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1565C0)
                                            )

                                            Text(
                                                text = "Ubicacion: ${captura.BarCodeDestino ?: "-"}",
                                                fontSize = 11.sp,
                                                color = Color.DarkGray
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(5.dp))

                                    // USUARIO

                                    Text(
                                        text = "Usuario: ${captura.Usuario}",
                                        fontSize = 11.sp,
                                        color = Color.DarkGray
                                    )

                                    // FECHA

                                    Text(
                                        text = "Fecha: ${
                                            captura.FechaCaptura
                                                .replace("T", " ")
                                                .take(19)
                                        }",
                                        fontSize = 10.sp,
                                        color = Color.DarkGray
                                    )

                                    // ESTADO SAP

                                    if (captura.Procesado) {

                                        Text(
                                            text = "PROCESADO EN SAP",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 5.dp),
                                            color = Color(0xFF00695C),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                    } else {

                                        //=================================
                                        // BOTON ELIMINAR CAPTURA
                                        //=================================

                                        Spacer(
                                            modifier = Modifier.height(8.dp)
                                        )

                                        Button(
                                            onClick = {

                                                capturaAEliminar = captura
                                                mostrarConfirmarEliminar = true
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(40.dp),
                                            enabled = !eliminando &&
                                                    !enviandoASAP,
                                            shape = RectangleShape,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFC62828),
                                                contentColor = Color.White,
                                                disabledContainerColor = Color(0xFFBDBDBD),
                                                disabledContentColor = Color.White
                                            )
                                        ) {

                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Eliminar captura",
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))

                                            Text(
                                                text = "ELIMINAR CAPTURA",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    //=====================================================
    // DIALOGO CONFIRMAR ELIMINACION INDIVIDUAL
    //=====================================================

    if (mostrarConfirmarEliminar) {

        AlertDialog(
            onDismissRequest = {
                if (!eliminando) {
                    mostrarConfirmarEliminar = false
                    capturaAEliminar = null
                }
            },

            title = {

                Text(
                    text = "Eliminar captura",
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column {

                    Text(
                        text = "¿Estás segura de eliminar esta captura?"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    capturaAEliminar?.let { captura ->

                        Text(
                            text = "Artículo: ${captura.ItemCode}",
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Serie: ${captura.NumeroSerie ?: "-"}"
                        )

                        Text(
                            text = "Cantidad: ${captura.CantidadCapturada.toInt()}"
                        )
                    }
                }
            },

            confirmButton = {

                TextButton(
                    enabled = !eliminando,
                    onClick = {

                        val id = capturaAEliminar?.IdCaptura

                        if (id != null) {
                            eliminarCaptura(id)
                        }
                    }
                ) {

                    Text(
                        text = if (eliminando) "ELIMINANDO..." else "ELIMINAR",
                        color = Color(0xFFC62828)
                    )
                }
            },

            dismissButton = {

                TextButton(
                    enabled = !eliminando,
                    onClick = {
                        mostrarConfirmarEliminar = false
                        capturaAEliminar = null
                    }
                ) {

                    Text("CANCELAR")
                }
            }
        )
    }

    //=====================================================
    // DIALOGO CONFIRMAR ELIMINAR TODO
    //=====================================================

    if (mostrarConfirmarEliminarTodo) {

        AlertDialog(
            onDismissRequest = {
                if (!eliminando) {
                    mostrarConfirmarEliminarTodo = false
                }
            },

            title = {

                Text(
                    text = "Eliminar todas las capturas",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC62828)
                )
            },

            text = {

                Column {

                    Text(
                        text = "¿Estás segura de eliminar TODAS las capturas de esta solicitud?"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Capturas registradas: ${capturas.size}",
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Se eliminarán las capturas de todos los items y se restableceran las cantidades y ubicaciones."
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Esta operación no se permite si existen capturas procesadas en SAP.",
                        color = Color(0xFFC62828),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },

            confirmButton = {

                TextButton(
                    enabled = !eliminando,
                    onClick = {

                        val id = idCabecera

                        if (id != null) {
                            eliminarTodasLasCapturas(id)
                        }
                    }
                ) {

                    Text(
                        text = if (eliminando) "ELIMINANDO..." else "ELIMINAR TODO",
                        color = Color(0xFFC62828)
                    )
                }
            },

            dismissButton = {

                TextButton(
                    enabled = !eliminando,
                    onClick = {
                        mostrarConfirmarEliminarTodo = false
                    }
                ) {

                    Text("CANCELAR")
                }
            }
        )
    }

    //=====================================================
    // DIALOGO RESULTADO ELIMINACION
    //=====================================================

    if (mostrarResultadoEliminacion) {

        AlertDialog(
            onDismissRequest = {
                mostrarResultadoEliminacion = false
                capturaAEliminar = null
            },

            title = {

                Text(
                    text = if (eliminacionExitosa) {
                        "Eliminación correcta"
                    } else {
                        "Error al eliminar"
                    },
                    fontWeight = FontWeight.Bold,
                    color = if (eliminacionExitosa) {
                        Color(0xFF00695C)
                    } else {
                        Color(0xFFC62828)
                    }
                )
            },

            text = {

                Text(text = mensajeEliminacion)
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        mostrarResultadoEliminacion = false
                        capturaAEliminar = null
                    }
                ) {

                    Text("ACEPTAR")
                }
            }
        )
    }

    //=====================================================
    // DIALOGO RESULTADO ENVIO SAP
    //=====================================================

    if (mostrarDialogoEnvioSAP) {

        AlertDialog(
            onDismissRequest = {
                mostrarDialogoEnvioSAP = false
            },

            title = {

                Text(
                    text = if (envioSAPExitoso) {
                        "Transferencia creada en SAP"
                    } else {
                        "Error al enviar a SAP"
                    },
                    fontWeight = FontWeight.Bold
                )
            },

            text = {

                Column {

                    Text(text = mensajeEnvioSAP)

                    if (
                        envioSAPExitoso &&
                        numeroTransferenciaSAP != null
                    ) {

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Número de transferencia SAP: $numeroTransferenciaSAP",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = Color(0xFF00695C)
                        )
                    }
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {
                        mostrarDialogoEnvioSAP = false
                    }
                ) {

                    Text("ACEPTAR")
                }
            }
        )
    }
}
