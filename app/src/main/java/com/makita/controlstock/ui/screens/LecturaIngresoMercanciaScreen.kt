package com.makita.controlstock.ui.screens

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.makita.controlstock.data.network.DetalleOrdenCompraResponse
import com.makita.controlstock.data.network.RetrofitClient.apiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import com.makita.controlstock.data.network.DetalleIngresoMercanciaSQLResponse
import com.makita.controlstock.data.network.ValidarArticuloIngresoMercanciaRequest
import com.makita.controlstock.data.network.ValidarBodegaIngresoMercanciaRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.ButtonDefaults
import com.makita.controlstock.data.network.RegistrarCapturaIngresoMercanciaRequest
import com.makita.controlstock.session.Sesion
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.border


@Composable

fun LecturaIngresoMercanciaScreen(
    navController: NavHostController,
    idCabeceras: List<Int>,
    docEntrySAP: List<Int>,
    docNum: List<Int>
) {
    var bodega by remember { mutableStateOf("") }
    var ubicacion by remember { mutableStateOf("") }
    var codigoArticulo by remember { mutableStateOf("") }
    var cantidadRecibir by remember { mutableStateOf("") }
    var descripcionArticulo by remember { mutableStateOf("") }
    var itemScaneado by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }

    var manejaUbicacion by remember { mutableStateOf<Boolean?>(null) }
    var articuloValidado by remember { mutableStateOf(false) }
    var cargandoBodega by remember { mutableStateOf(true) }
    var validandoArticulo by remember { mutableStateOf(false) }

    val keyboardController = LocalSoftwareKeyboardController.current
    val cantidadFocusRequester = remember { FocusRequester() }
    val itemFocusRequester = remember { FocusRequester() }

    var idDetalleIngreso by remember { mutableStateOf<Int?>(null) }
    var lineaDetalleIngreso by remember { mutableStateOf<Int?>(null) }

    var cantidadFacturaArticulo by remember { mutableStateOf(0.0) }
    var cantidadCapturadaArticulo by remember { mutableStateOf(0.0) }
    var cantidadPendienteArticulo by remember { mutableStateOf(0.0) }
    var cantidadValidada by remember { mutableStateOf(false) }

    var tipoItem by remember { mutableStateOf("") }
    var registrandoCaptura by remember { mutableStateOf(false) }
    var mensajeCaptura by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    var mostrarAviso by remember { mutableStateOf(false) }
    var tituloAviso by remember { mutableStateOf("Aviso") }
    var mensajeAviso by remember { mutableStateOf("") }
    var alCerrarAviso by remember { mutableStateOf<() -> Unit>({}) }
    var showDialog by remember { mutableStateOf(false) }


    // =========================================================
    // LIMPIAR DATOS DEL ARTÍCULO
    // =========================================================

    fun limpiarDatosArticulo(limpiarCodigo: Boolean = false) {
        if (limpiarCodigo) codigoArticulo = ""

        cantidadRecibir = ""
        descripcionArticulo = ""
        itemScaneado = ""

        articuloValidado = false
        cantidadValidada = false

        idDetalleIngreso = null
        lineaDetalleIngreso = null

        cantidadFacturaArticulo = 0.0
        cantidadCapturadaArticulo = 0.0
        cantidadPendienteArticulo = 0.0

        tipoItem = ""
        mensajeCaptura = ""
    }


    Log.d(
        "*MAKITA*",
        "INGRESA A CAPTURA BL | " +
                "idCabeceras=${idCabeceras.joinToString(",")} | " +
                "docEntrySAP=${docEntrySAP.joinToString(",")} | " +
                "docNum=${docNum.joinToString(",")}"
    )


    // =========================================================
    // 1. CONFIGURAR BODEGA LOG01 Y VALIDAR UBICACIONES
    // =========================================================

    LaunchedEffect(idCabeceras) {

        cargandoBodega = true
        mensajeError = ""
        bodega = ""
        ubicacion = ""
        manejaUbicacion = null

        limpiarDatosArticulo(limpiarCodigo = true)

        try {

            if (idCabeceras.isEmpty()) {
                mensajeError =
                    "No se recibieron las cabeceras de las facturas del BL."

                return@LaunchedEffect
            }

            // Todas las facturas del BL se reciben en LOG04

            val bodegaPropuesta = "LOG04"

            val respuestaUbicacion = withContext(Dispatchers.IO) {
                apiService.validarManejaUbicacion(bodegaPropuesta)
            }

            Log.d(
                "*MAKITA*",
                "MANEJA UBICACIONES: $respuestaUbicacion"
            )

            val maneja = when (respuestaUbicacion.trim().uppercase()) {
                "SI" -> true
                "NO" -> false
                else -> null
            }

            if (maneja == null) {
                mensajeError =
                    "No fue posible determinar si la bodega maneja ubicaciones."

                return@LaunchedEffect
            }

            bodega = bodegaPropuesta
            manejaUbicacion = maneja

            Log.d(
                "*MAKITA*",
                "BODEGA CONFIGURADA: $bodega, " +
                        "MANEJA UBICACIONES: $maneja"
            )

        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e

        } catch (e: Exception) {

            Log.e(
                "*MAKITA*",
                "ERROR AL CONFIGURAR LA BODEGA $bodega",
                e
            )

            mensajeError =
                "No fue posible cargar o validar la bodega."

        } finally {
            cargandoBodega = false
        }
    }


    // =========================================================
    // PASA DIRECTO AL ITEM BODEGA DE RECCEPCION LOG04 NO USA UBICACIONES
    // =========================================================

    LaunchedEffect(cargandoBodega, manejaUbicacion, bodega) {

        if (
            !cargandoBodega &&
            manejaUbicacion == false &&
            bodega.isNotBlank()
        ) {
            delay(150)

            Log.d(
                "*MAKITA*",
                "BODEGA SIN UBICACIONES: ENFOCANDO SCANNER A ITEM"
            )

            itemFocusRequester.requestFocus()
        }
    }


    // =========================================================
    // 3. VALIDAR AUTOMÁTICAMENTE EL ITEM
    // =========================================================

    LaunchedEffect(codigoArticulo) {

        val lectura = codigoArticulo

        // Permitir lectura de etiquetas de diferente longitud.
        if (lectura.length < 3) {
            return@LaunchedEffect
        }

        if (
            cargandoBodega ||
            bodega.isBlank() ||
            manejaUbicacion == null ||
            (manejaUbicacion == true && ubicacion.isBlank())
        ) {
            return@LaunchedEffect
        }

        // Esperar a que el escáner termine de escribir.
        delay(300)

        if (codigoArticulo != lectura) {
            return@LaunchedEffect
        }

        val largoLectura = lectura.trim().length

        Log.d(
            "LECTURA",
            "Texto: $lectura | Largo: $largoLectura"
        )

        // Si supera 20 caracteres, tomar los primeros 20.
        // Si es menor, conservar todo lo leído.
        // Por el nuevo formato de etiqueta

        val itemCode = if (lectura.length > 20) {
            lectura.substring(0, 20).trim()
        } else {
            lectura.trim()
        }


        if (itemCode.isBlank()) {
            limpiarDatosArticulo(limpiarCodigo = true)
            mensajeError = "El código leído no es válido."
            coroutineScope.launch {
                delay(150)
                itemFocusRequester.requestFocus()
            }
            return@LaunchedEffect
        }

        validandoArticulo = true

        limpiarDatosArticulo(limpiarCodigo = false)

        mensajeError = ""

        try {

            Log.d(
                "*MAKITA*",
                "VALIDANDO item | Item=$itemCode | " +
                        "Bodega=$bodega | " +
                        "Cabeceras=${idCabeceras.joinToString(",")}"
            )

            // =================================================
            // VALIDAR ARTÍCULO EN TODAS LAS FACTURAS DEL BL
            // =================================================

            val respuesta = withContext(Dispatchers.IO) {

                apiService.validarArticuloIngresoMercancia(
                    ValidarArticuloIngresoMercanciaRequest(
                        idCabeceras = idCabeceras,
                        whsCode = bodega,
                        itemCode = itemCode
                    )
                )
            }

            val detalle = respuesta.data

            Log.d(
                "*MAKITA*",
                "RESPUESTA VALIDAR ITEM | " +
                        "success=${respuesta.success} | " +
                        "valida=${respuesta.valida} | " +
                        "message=${respuesta.message} | " +
                        "detalle=$detalle"
            )

            if (
                !respuesta.success ||
                !respuesta.valida ||
                detalle == null
            ) {

                keyboardController?.hide()

                mensajeError = respuesta.message.ifBlank {
                    "El artículo no pertenece a las facturas del BL o a la bodega indicada."
                }

                tituloAviso = "Aviso"
                mensajeAviso = mensajeError

                alCerrarAviso = {
                    coroutineScope.launch {
                        delay(150)
                        itemFocusRequester.requestFocus()
                        delay(100)
                        keyboardController?.hide()
                    }
                }

                mostrarAviso = true

                Log.d(
                    "*MAKITA*",
                    "ITEM RECHAZADO | " +
                            "Item=$itemCode | " +
                            "Mensaje=$mensajeError"
                )

                limpiarDatosArticulo(limpiarCodigo = true)

                return@LaunchedEffect
            }


            // =================================================
            // CONSULTAR TIPO DE ARTÍCULO
            // =================================================

            val tipoConsultado = withContext(Dispatchers.IO) {
                apiService.consultarTipoItem(detalle.itemCode)
            }.trim().uppercase()

            if (tipoConsultado.isBlank()) {

                limpiarDatosArticulo(limpiarCodigo = true)

                mensajeError =
                    "No se pudo determinar el tipo del artículo."

                coroutineScope.launch {
                    delay(150)
                    itemFocusRequester.requestFocus()
                }

                return@LaunchedEffect
            }


            // =================================================
            // GUARDAR DATOS DEL PRIMER DETALLE COINCIDENTE
            // =================================================

            idDetalleIngreso = detalle.id
            lineaDetalleIngreso = detalle.lineNum

            itemScaneado = detalle.itemCode
            descripcionArticulo = detalle.itemName ?: ""

            tipoItem = tipoConsultado

            cantidadFacturaArticulo   = detalle.cantidadFactura
            cantidadCapturadaArticulo = detalle.cantidadCapturada
            cantidadPendienteArticulo = detalle.cantidadPendienteTotal

            articuloValidado = true
            cantidadValidada = false
            cantidadRecibir = ""

            Log.d(
                "*MAKITA*",
                "ARTÍCULO VALIDADO | " +
                        "IdDetalle=$idDetalleIngreso | " +
                        "Línea=$lineaDetalleIngreso | " +
                        "Item=$itemScaneado | " +
                        "Descripción=$descripcionArticulo | " +
                        "Bodega=$bodega | " +
                        "Tipo=$tipoItem | " +
                        "CantidadFactura=$cantidadFacturaArticulo | " +
                        "CantidadCapturada=$cantidadCapturadaArticulo | " +
                        "PendientePrimeraFactura=$cantidadPendienteArticulo"
            )

            keyboardController?.hide()

            delay(100)

            cantidadFocusRequester.requestFocus()

        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e

        } catch (e: Exception) {

            Log.e(
                "*MAKITA*",
                "ERROR VALIDANDO ITEM: $itemCode",
                e
            )

            limpiarDatosArticulo(limpiarCodigo = true)

            mensajeError =
                "No fue posible validar el artículo."

            coroutineScope.launch {
                delay(150)
                itemFocusRequester.requestFocus()
            }

        } finally {
            validandoArticulo = false
        }
    }


    // =========================================================
    // 4. VALIDAR CANTIDAD DE RECEPCIÓN
    // =========================================================



    fun validarCantidadRecepcion(): Boolean {

        Log.d(
            "MAKITA",
            "VALIDANDO CANTIDAD | " +
                    "Item=$itemScaneado | " +
                    "IdDetalle=$idDetalleIngreso | " +
                    "Factura=$cantidadFacturaArticulo | " +
                    "Capturada=$cantidadCapturadaArticulo | " +
                    "Pendiente=$cantidadPendienteArticulo | " +
                    "Ingresada=$cantidadRecibir"
        )

        if (!articuloValidado || idDetalleIngreso == null) {
            mensajeError = "Primero debes validar el item."
            cantidadValidada = false
            showDialog = true
            return false
        }

        val cantidadIngresada = cantidadRecibir.toIntOrNull()

        if (cantidadIngresada == null || cantidadIngresada <= 0) {
            mensajeError = "Ingresa una cantidad mayor que cero."
            cantidadValidada = false
            showDialog = true
            return false
        }

        if (cantidadIngresada > 10000) {
            mensajeError =
                "La cantidad ingresada no puede superar las 10.000 unidades."

            cantidadValidada = false
            showDialog = true
            return false
        }

        if (cantidadIngresada > cantidadPendienteArticulo.toInt()) {
            mensajeError =
                "La cantidad ingresada ($cantidadIngresada) supera " +
                        "la cantidad pendiente (${cantidadPendienteArticulo.toInt()})."

            cantidadValidada = false
            showDialog = true

            Log.w(
                "MAKITA",
                "CANTIDAD RECHAZADA | " +
                        "Ingresada=$cantidadIngresada | " +
                        "Pendiente=$cantidadPendienteArticulo"
            )

            return false
        }

        cantidadValidada = true
        mensajeError = ""

        keyboardController?.hide()

        Log.d(
            "MAKITA",
            "CANTIDAD VÁLIDA | Item=$itemScaneado | " +
                    "Cantidad=$cantidadIngresada"
        )

        return true
    }




    // =========================================================
    // 5. INTERFAZ
    // =========================================================

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF2F2F2)
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {

            // =================================================
            // ENCABEZADO
            // =================================================

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RectangleShape,
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 8.dp
                ),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = Color(0xFF00695C)
                )
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 30.dp),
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
                            text = "FACTURA DE RESERVA",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )

                        Text(
                            text = "Documentos: ${docNum.joinToString(", ")}",
                            fontSize = 14.sp,
                            color = Color.White
                        )

                        Text(
                            text = "Cantidad Items: ${idCabeceras.joinToString(", ")}",
                            fontSize = 12.sp,
                            color = Color.White
                        )
                    }
                }
            }


            Spacer(modifier = Modifier.height(8.dp))


            // =================================================
            // TARJETA PRINCIPAL
            // =================================================

            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = 4.dp
                ),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(8.dp)
                ) {


                    // =============================================
                    // BODEGA
                    // =============================================

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = Color.LightGray,
                                shape = RectangleShape
                            )
                            .background(Color.White)
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFE0E0E0))
                                .padding(
                                    horizontal = 10.dp,
                                    vertical = 8.dp
                                )
                        ) {

                            Text(
                                text = "BODEGA RECEPCION",
                                fontSize = 12.sp,
                                color = Color.DarkGray,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .background(Color(0xFFFFF9C4))
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {

                            Text(
                                text = bodega,
                                fontSize = 12.sp,
                                color = Color.Black
                            )
                        }
                    }


                    if (cargandoBodega) {

                        Text(
                            text = "Cargando y validando bodega...",
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = Color.DarkGray
                        )
                    }


                    // =============================================
                    // ESTADO DE UBICACIONES
                    // =============================================

                    when (manejaUbicacion) {

                        true -> {

                            OutlinedTextField(
                                value = ubicacion,
                                onValueChange = {
                                    ubicacion = it.trim()
                                    limpiarDatosArticulo(limpiarCodigo = true)
                                    mensajeError = ""
                                },
                                modifier = Modifier.fillMaxWidth(),
                                label = {
                                    Text("Ubicacion")
                                },
                                singleLine = true,
                                enabled = !cargandoBodega
                            )
                        }

                        false -> {

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 7.dp),
                                shape = RectangleShape,
                                color = Color(0xFF4FC3F7),
                                border = BorderStroke(
                                    1.dp,
                                    Color(0xFF039BE5)
                                )
                            ) {

                                Row(
                                    modifier = Modifier.padding(
                                        horizontal = 12.dp,
                                        vertical = 5.dp
                                    ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {

                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        color = Color(0xFF4FC3F7),
                                        shape = RectangleShape
                                    ) {

                                        Text(
                                            text = "BODEGA SIN UBICACIONES",
                                            modifier = Modifier.padding(
                                                horizontal = 8.dp,
                                                vertical = 6.dp
                                            ),
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            textAlign = TextAlign.Center,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }

                        null -> {

                            Text(
                                text = if (cargandoBodega) {
                                    "Esperando validación de la bodega..."
                                } else {
                                    "No se pudo validar la bodega."
                                },
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = Color.DarkGray
                            )
                        }
                    }


                    Spacer(modifier = Modifier.height(8.dp))


                    // =============================================
                    // ESCANEAR ITEM
                    // =============================================

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Color.LightGray)
                            .background(Color.White)
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFE0E0E0))
                                .padding(
                                    horizontal = 10.dp,
                                    vertical = 8.dp
                                )
                        ) {

                            Text(
                                text = "SCANEAR CODIGO",
                                fontSize = 12.sp,
                                color = Color.DarkGray,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .background(Color(0xFFFFF9C4))
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {

                            BasicTextField(
                                value = codigoArticulo,
                                onValueChange = { newText ->
                                    codigoArticulo = newText
                                    keyboardController?.hide()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(itemFocusRequester)
                                    .background(Color(0xFFFFF9C4)),
                                singleLine = true,
                                enabled = !cargandoBodega &&
                                        !validandoArticulo &&
                                        bodega.isNotBlank() &&
                                        manejaUbicacion != null &&
                                        (manejaUbicacion == false || ubicacion.isNotBlank()),
                                textStyle = TextStyle(
                                    fontSize = 17.sp,
                                    color = Color.Black
                                ),
                                cursorBrush = SolidColor(Color(0xFF00695C))
                            )
                        }
                    }

                    if (validandoArticulo) {

                        Text(
                            text = "Validando item...",
                            modifier = Modifier.padding(vertical = 8.dp),
                            color = Color.DarkGray
                        )
                    }


                    // =============================================
                    // INFORMACIÓN DEL ARTÍCULO
                    // =============================================

                    if (descripcionArticulo.isNotBlank()) {

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Item       : $itemScaneado",
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "Descripcion: $descripcionArticulo",
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Cantidad factura (primera coincidencia): $cantidadFacturaArticulo",
                            fontSize = 16.sp
                        )

                        Text(
                            text = "Recibida en primera factura: $cantidadCapturadaArticulo",
                            fontSize = 16.sp
                        )

                        Text(
                            text = "Pendiente primera factura: $cantidadPendienteArticulo",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1565C0)
                        )
                    }


                    Spacer(modifier = Modifier.height(12.dp))


                    // =============================================
                    // CANTIDAD
                    // =============================================

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = Color.LightGray,
                                shape = RectangleShape
                            )
                            .background(Color.White)
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFE0E0E0))
                                .padding(
                                    horizontal = 10.dp,
                                    vertical = 8.dp
                                )
                        ) {

                            Text(
                                text = "CANTIDAD",
                                fontSize = 12.sp,
                                color = Color.DarkGray,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .background(Color.White)
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {

                            BasicTextField(
                                value = cantidadRecibir,
                                onValueChange = {
                                    cantidadRecibir = it.filter(Char::isDigit)
                                    cantidadValidada = false
                                    mensajeError = ""
                                    mensajeCaptura = ""
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(cantidadFocusRequester),
                                singleLine = true,
                                enabled = articuloValidado,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        validarCantidadRecepcion()
                                    }
                                ),
                                textStyle = TextStyle(
                                    fontSize = 17.sp,
                                    color = Color.Black
                                ),
                                cursorBrush = SolidColor(Color(0xFF00695C))
                            )
                        }
                    }


                    // =============================================
                    // BOTÓN REGISTRAR CAPTURA
                    // =============================================

                    if (articuloValidado) {

                        Spacer(modifier = Modifier.height(12.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {

                            Button(
                                onClick = {

                                    if (!validarCantidadRecepcion()) {
                                        return@Button
                                    }

                                    if (
                                        !tipoItem.trim().uppercase().contains("HERRAMIENTAS") &&
                                        !tipoItem.trim().uppercase().contains("REPUESTOS") &&
                                        !tipoItem.trim().uppercase().contains("ACCESORIOS")
                                    ) {

                                        mensajeError =
                                            "Este tipo de item requiere un flujo de registro específico: $tipoItem"

                                        return@Button
                                    }

                                    val cantidad = cantidadRecibir.toIntOrNull()
                                    val usuario = Sesion.usuario.trim()

                                    if (idCabeceras.isEmpty()) {

                                        mensajeError =
                                            "No se recibieron las facturas del BL."

                                        return@Button
                                    }

                                    if (cantidad == null || cantidad <= 0) {

                                        mensajeError =
                                            "Ingresa una cantidad válida."

                                        return@Button
                                    }

                                    if (usuario.isBlank()) {

                                        mensajeError =
                                            "No se encontró el usuario de la sesión."

                                        return@Button
                                    }

                                    registrandoCaptura = true
                                    mensajeError = ""
                                    mensajeCaptura = ""

                                    coroutineScope.launch {

                                        try {

                                            // =================================
                                            // PREPARAR SOLICITUD
                                            // =================================

                                            val request =
                                                RegistrarCapturaIngresoMercanciaRequest(
                                                    idCabeceras = idCabeceras,
                                                    itemCode = itemScaneado.trim(),
                                                    numeroSerie = null,
                                                    cantidad = cantidad,
                                                    whsCode = bodega.trim(),
                                                    barCode = if (manejaUbicacion == true) {
                                                        ubicacion.trim().takeIf {
                                                            it.isNotBlank()
                                                        }
                                                    } else {
                                                        null
                                                    },
                                                    usuario = usuario
                                                )


                                            Log.d(
                                                "*MAKITA*",
                                                "ENVIANDO CAPTURA BL | " +
                                                        "Cabeceras=${idCabeceras.joinToString(",")} | " +
                                                        "Item=$itemScaneado | " +
                                                        "Cantidad=$cantidad | " +
                                                        "Bodega=$bodega | " +
                                                        "BarCode=${request.barCode} | " +
                                                        "Usuario=$usuario"
                                            )


                                            // =================================
                                            // LLAMAR AL BACKEND
                                            // =================================

                                            val respuesta = withContext(Dispatchers.IO) {
                                                apiService.registrarCapturaIngresoMercancia(
                                                    request
                                                )
                                            }


                                            Log.d(
                                                "*MAKITA*",
                                                "RESPUESTA REGISTRO CAPTURA BL: $respuesta"
                                            )


                                            val data = respuesta.data

                                            if (
                                                respuesta.success &&
                                                data != null
                                            ) {

                                                val resumenDistribucion =
                                                    data.distribuciones.joinToString(" | ") {
                                                            distribucion ->

                                                        "Factura ${distribucion.docNumSAP}: " +
                                                                "${distribucion.cantidadAsignada} unidad(es)"
                                                    }

                                                mensajeCaptura =
                                                    "Captura registrada: ${data.cantidadRegistrada} " +
                                                            "unidad(es) distribuidas en " +
                                                            "${data.totalFacturasAfectadas} factura(s)."

                                                mensajeError = ""

                                                Log.d(
                                                    "*MAKITA*",
                                                    "CAPTURA BL REGISTRADA | " +
                                                            "BL=${data.numeroBL} | " +
                                                            "Item=${data.itemCode} | " +
                                                            "Cantidad=${data.cantidadRegistrada} | " +
                                                            "Distribuciones=$resumenDistribucion"
                                                )


                                                // Registrar en Logcat cada factura afectada.
                                                data.distribuciones.forEach { distribucion ->

                                                    Log.d(
                                                        "*MAKITA*",
                                                        "FACTURA AFECTADA | " +
                                                                "IdCabecera=${distribucion.idCabecera} | " +
                                                                "DocNum=${distribucion.docNumSAP} | " +
                                                                "IdDetalle=${distribucion.idDetalle} | " +
                                                                "Asignada=${distribucion.cantidadAsignada} | " +
                                                                "Pendiente=${distribucion.cantidadPendiente} | " +
                                                                "Estado=${distribucion.estado}"
                                                    )
                                                }


                                                // =================================
                                                // PREPARAR SIGUIENTE LECTURA
                                                // =================================

                                                limpiarDatosArticulo(limpiarCodigo = true)

                                                keyboardController?.hide()

                                                delay(100)

                                                itemFocusRequester.requestFocus()

                                            } else {

                                                mensajeError = respuesta.message
                                                    ?: "No fue posible registrar la captura."
                                            }

                                        } catch (e: kotlinx.coroutines.CancellationException) {
                                            throw e

                                        } catch (e: Exception) {

                                            Log.e(
                                                "*MAKITA*",
                                                "ERROR REGISTRANDO CAPTURA DE INGRESO",
                                                e
                                            )

                                            mensajeError =
                                                "Error al registrar la captura. Revisa Logcat y el backend."

                                        } finally {
                                            registrandoCaptura = false
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .width(300.dp)
                                    .height(50.dp),

                                shape = RectangleShape,

                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF4FC3F7),
                                    contentColor = Color.White
                                ),

                                enabled = articuloValidado &&
                                        cantidadRecibir.isNotBlank() &&
                                        !registrandoCaptura

                            ) {

                                Text(
                                    text = if (registrandoCaptura) {
                                        "REGISTRANDO CAPTURA..."
                                    } else {
                                        "REGISTRAR CAPTURA"
                                    }
                                )
                            }
                        }
                    }


                    // =============================================
                    // MENSAJE DE CAPTURA
                    // =============================================

                    if (mensajeCaptura.isNotBlank()) {

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = mensajeCaptura,
                            color = Color(0xFF2E7D32),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }


                    // =============================================
                    // MENSAJE DE ERROR
                    // =============================================

                    if (mensajeError.isNotBlank()) {

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = Color(0xFF4FC3F7),
                            shape = RectangleShape
                        ) {

                            Text(
                                text = mensajeError,
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 10.dp
                                ),
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                } // Cierra Column interior de la tarjeta
            } // Cierra ElevatedCard
        }

        if (showDialog) {
            mostrarDialogo(
                titulo = "Validando cantidad",
                mensaje = mensajeError,
                onDismiss = {
                    showDialog = false
                    mensajeError = ""
                }
            )
        }

    }
}

@Composable
fun mostrarDialogo(
    titulo: String,
    mensaje: String,
    onDismiss: () -> Unit,

    ) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = titulo) },
        text = { Text(text = mensaje) },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Aceptar")
            }
        }
    )
}

