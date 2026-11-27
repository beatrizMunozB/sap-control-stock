package com.makita.controlstock.ui.screens

import android.icu.text.NumberFormat
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.input.KeyboardType
import com.makita.controlstock.data.network.FacturaReservaResponse
import com.makita.controlstock.data.network.RetrofitClient.apiService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import java.util.Locale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import com.makita.controlstock.ui.theme.MakitaTeal
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import com.makita.controlstock.data.network.FacturaReservaBL

@OptIn(ExperimentalMaterial3Api::class)
@Composable


fun ComprasReservaScreen(
    navController: NavHostController
) {

    var numeroFactura by remember { mutableStateOf("") }
    var socioNegocio by remember { mutableStateOf("") }
    var numAtCard by remember { mutableStateOf("") }

    var facturas by remember {
        mutableStateOf<List<FacturaReservaResponse>>(emptyList())
    }

    var mensajeError by remember { mutableStateOf("") }
    var showDialog by remember { mutableStateOf(false) }
    var cargando by remember { mutableStateOf(false) }

    val socioNegocioFocusRequester = remember { FocusRequester() }
    val scope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current

    var numeroBL by remember { mutableStateOf("") }
    var mostrarBL by remember { mutableStateOf(false) }

    var foliosSeleccionados by remember {
        mutableStateOf(setOf<String>())
    }

    var facturasSeleccionadas by remember {
        mutableStateOf(emptyList<FacturaReservaResponse>())
    }

    var blDisponibles by remember {
        mutableStateOf<List<FacturaReservaBL>>(emptyList())
    }

    val blFiltrados = blDisponibles
        .map { it.U_BL.trim() }
        .filter { it.isNotEmpty() }
        .distinct()
        .filter {
            numeroBL.isBlank() ||
                    it.contains(numeroBL.trim(), ignoreCase = true)
        }

    fun validarSocioNegocio() {

        if (socioNegocio.trim().isEmpty()) return

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val respuesta = apiService.validarSocioNegocio(
                    socioNegocio.trim()
                )

                if (respuesta.success && !respuesta.data.isNullOrEmpty()) {

                    val socio = respuesta.data.first()

                    Log.d(
                        "*MAKITA*",
                        "Encontrado: ${socio.CardCode} - ${socio.CardName}"
                    )

                    socioNegocio = socio.CardCode ?: ""

                } else {
                    mensajeError =
                        respuesta.message ?: "Socio de Negocio no encontrado"

                    showDialog = true
                }

            } catch (e: Exception) {

                Log.e("*MAKITA*", "Error validando Socio de Negocio", e)

                socioNegocio = ""

                mensajeError =
                    "Socio de Negocio no encontrado.\n\n" +
                            "Verifique el código ingresado e intente nuevamente."

                showDialog = true
            }
        }
    }

    fun validarNumeroFacturaReserva() {

        if (numeroFactura.trim().isEmpty()) return

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val respuesta = apiService.obtenerFacturasReserva(
                    numeroFactura = numeroFactura.trim(),
                    socioNegocio = "",
                    numAtCard = ""
                )

                if (respuesta.success && !respuesta.data.isNullOrEmpty()) {

                    val factura = respuesta.data.first()

                    Log.d(
                        "*MAKITA*",
                        "Factura de reserva encontrada: ${factura.DocNum}"
                    )

                } else {
                    mensajeError = "Factura de reserva no encontrada"
                    showDialog = true
                }

            } catch (e: Exception) {

                Log.e(
                    "*MAKITA*",
                    "Error validando factura de reserva",
                    e
                )

                mensajeError = "Error al validar la factura de reserva"
                showDialog = true
            }
        }
    }

    suspend fun buscarFacturasReserva() {

        try {
            cargando = true

            val resultado = apiService.obtenerFacturasReserva(
                numeroFactura = numeroFactura.trim(),
                socioNegocio = socioNegocio.trim(),
                numAtCard = numAtCard.trim(),
                numeroBL = numeroBL.trim()
            )

            if (resultado.success) {

                facturas = resultado.data ?: emptyList()

                Log.d(
                    "*MAKITA*",
                    "Facturas de reserva encontradas: ${facturas.size}"
                )

                if (facturas.isEmpty()) {
                    mensajeError = "No se encontraron facturas de reserva"
                    showDialog = true
                }

            } else {
                facturas = emptyList()
                mensajeError = "No fue posible obtener las facturas de reserva"
                showDialog = true
            }

        } catch (e: Exception) {

            Log.e(
                "*MAKITA*",
                "Error obteniendo facturas de reserva",
                e
            )

            facturas = emptyList()
            mensajeError =
                "Error al obtener las facturas de reserva: ${e.message}"

            showDialog = true

        } finally {
            cargando = false
        }
    }

    fun validarNumeroBL() {

        if (numeroBL.trim().isEmpty()) return

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val respuesta = apiService.validarNumeroBL(
                    numeroBL = numeroBL.trim()
                )

                if (respuesta.success && !respuesta.data.isNullOrEmpty()) {

                    val factura = respuesta.data.first()

                    Log.d(
                        "MAKITA",
                        "Factura de reserva encontrada por BL: ${factura.DocNum}"
                    )

                } else {
                    mensajeError =
                        "Factura de reserva con BL ${numeroBL.trim()} no encontrada"

                    showDialog = true
                }

            } catch (e: Exception) {

                Log.e(
                    "MAKITA",
                    "Error validando número de BL",
                    e
                )

                mensajeError = "Error al validar el número de BL"
                showDialog = true
            }
        }
    }

    suspend fun cargarBLDisponibles() {

        try {
            val response = apiService.obtenerBLDisponibles()

            if (response.isSuccessful) {

                blDisponibles = response.body() ?: emptyList()

                Log.d(
                    "*MAKITA*",
                    "BL disponibles cargados: ${blDisponibles.size}"
                )

                Log.d(
                    "*MAKITA*",
                    "Listado BL: ${blDisponibles.map { it.U_BL }.distinct()}"
                )

            } else {
                Log.e(
                    "*MAKITA*",
                    "Error cargando BL: ${response.code()}"
                )
            }

        } catch (e: Exception) {
            Log.e(
                "*MAKITA*",
                "Error cargando BL disponibles",
                e
            )
        }
    }

    LaunchedEffect(Unit) {
        buscarFacturasReserva()
        cargarBLDisponibles()
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF2F2F2)
    ) {

        // CONTENEDOR PRINCIPAL: RESPETA LA BARRA DE NAVEGACIÓN ANDROID

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {

            // ENCABEZADO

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
                        .padding(
                            start = 10.dp,
                            end = 10.dp,
                            top = 18.dp,
                            bottom = 10.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    IconButton(
                        onClick = {
                            navController.popBackStack()
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }

                    Text(
                        text = "Facturas de Reserva",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // CONTENIDO DE LA PANTALLA

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {

                // FILA 1: FACTURA Y SOCIO DE NEGOCIO

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    // DOCNUM SAP

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFE0E0E0))
                                .padding(6.dp)
                        ) {
                            Text(
                                text = "DocNum SAP",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFFF9C4))
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            BasicTextField(
                                value = numeroFactura,
                                onValueChange = { texto ->

                                    numeroFactura = texto
                                        .replace("\n", "")
                                        .replace("\r", "")
                                        .replace("\t", "")
                                        .take(13)
                                },
                                singleLine = true,
                                textStyle = MakitaTextStyles.FieldValue,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        keyboardController?.hide()

                                        if (numeroFactura.isNotBlank()) {
                                            scope.launch {
                                                validarNumeroFacturaReserva()
                                            }
                                        }
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                decorationBox = { innerTextField ->
                                    Box {
                                        if (numeroFactura.isEmpty()) {
                                            Text(
                                                "Ingrese folio",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                        }
                    }

                    // SOCIO NEGOCIO

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFE0E0E0))
                                .padding(6.dp)
                        ) {
                            Text(
                                text = "Socio Negocio",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFFF9C4))
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            BasicTextField(
                                value = socioNegocio,
                                onValueChange = { texto ->
                                    socioNegocio = texto
                                        .replace("\n", "")
                                        .replace("\r", "")
                                        .replace("\t", "")
                                        .uppercase()
                                },
                                singleLine = true,
                                textStyle = MakitaTextStyles.FieldValue,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        keyboardController?.hide()

                                        if (socioNegocio.isNotBlank()) {
                                            validarSocioNegocio()
                                        }
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(socioNegocioFocusRequester)
                                    .padding(vertical = 8.dp),
                                decorationBox = { innerTextField ->
                                    Box {
                                        if (socioNegocio.isEmpty()) {
                                            Text(
                                                "Ingrese Proveedor",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                        }
                    }
                }

                // FILA 2: REFERENCIA Y BL

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    // NRO REFERENCIA

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFE0E0E0))
                                .padding(6.dp)
                        ) {
                            Text(
                                text = "Nro Referencia",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFFF9C4))
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            BasicTextField(
                                value = numAtCard,
                                onValueChange = { texto ->
                                    numAtCard = texto
                                        .replace("\n", "")
                                        .replace("\r", "")
                                        .replace("\t", "")
                                },
                                singleLine = true,
                                textStyle = MakitaTextStyles.FieldValue,
                                keyboardOptions = KeyboardOptions(
                                    imeAction = ImeAction.Done
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                decorationBox = { innerTextField ->
                                    Box {
                                        if (numAtCard.isEmpty()) {
                                            Text(
                                                "Ingrese numero",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                        }
                    }

                    // NRO. DE BL

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFE0E0E0))
                                .padding(6.dp)
                        ) {
                            Text(
                                text = "Nro. de BL",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }

                        ExposedDropdownMenuBox(
                            expanded = mostrarBL && blFiltrados.isNotEmpty(),
                            onExpandedChange = {
                                mostrarBL = it
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            BasicTextField(
                                value = numeroBL,
                                onValueChange = { texto ->
                                    numeroBL = texto
                                        .replace("\n", "")
                                        .replace("\r", "")
                                        .replace("\t", "")
                                        .uppercase()

                                    mostrarBL = true
                                },
                                singleLine = true,
                                textStyle = MakitaTextStyles.FieldValue,
                                keyboardOptions = KeyboardOptions(
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        keyboardController?.hide()
                                        mostrarBL = false
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFFFF9C4))
                                    .menuAnchor()
                                    .onFocusChanged { focusState ->
                                        if (focusState.isFocused) {
                                            mostrarBL = true
                                        }
                                    }
                                    .padding(
                                        horizontal = 8.dp,
                                        vertical = 8.dp
                                    ),
                                decorationBox = { innerTextField ->
                                    Box {
                                        if (numeroBL.isEmpty()) {
                                            Text(
                                                "Ingrese nro BL",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )

                            ExposedDropdownMenu(
                                expanded = mostrarBL && blFiltrados.isNotEmpty(),
                                onDismissRequest = {
                                    mostrarBL = false
                                }
                            ) {
                                blFiltrados.forEach { bl ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = bl,
                                                fontWeight = FontWeight.Bold
                                            )
                                        },
                                        onClick = {

                                            numeroBL = bl

                                            numeroFactura = ""
                                            socioNegocio = ""
                                            numAtCard = ""

                                            mostrarBL = false
                                            keyboardController?.hide()

                                            scope.launch {
                                                buscarFacturasReserva()
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // BOTONES LIMPIAR Y BUSCAR

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    OutlinedButton(
                        onClick = {

                            numeroFactura = ""
                            socioNegocio = ""
                            numAtCard = ""
                            numeroBL = ""

                            mostrarBL = false
                            facturasSeleccionadas = emptyList()

                            facturas = emptyList()
                            mensajeError = ""
                            showDialog = false
                        },
                        enabled = !cargando,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4FC3F7),
                            contentColor = Color.White
                        ),
                        shape = RectangleShape
                    ) {

                        Icon(
                            imageVector = Icons.Default.CleaningServices,
                            contentDescription = "Limpiar"
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            "LIMPIAR",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = {
                            keyboardController?.hide()
                            scope.launch {

                                if (numeroBL.isNotBlank()) {
                                    numeroFactura = ""
                                }

                                buscarFacturasReserva()
                            }
                        },
                        enabled = !cargando,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00695C)
                        ),
                        shape = RectangleShape
                    ) {

                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar"
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = if (cargando) "BUSCANDO..." else "BUSCAR",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // LISTA DE FACTURAS: OCUPA SOLO EL ESPACIO DISPONIBLE

                val context = LocalContext.current

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(
                        bottom = 4.dp
                    )
                ) {

                    items(facturas) { item ->

                        val folio = item.DocNum.toString()
                        val seleccionado = foliosSeleccionados.contains(folio)

                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = 3.dp,
                                    vertical = 3.dp
                                ),
                            elevation = CardDefaults.elevatedCardElevation(
                                defaultElevation = 4.dp
                            ),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = Color.White
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {

                                // ENCABEZADO CON CHECKBOX

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(0xFFE0E0E0))
                                        .padding(
                                            horizontal = 8.dp,
                                            vertical = 4.dp
                                        )
                                ) {

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {

                                        Text(
                                            text = "Doc Nro: ${item.DocNum}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )

                                        Text(
                                            text = try {
                                                val fecha = item.DocDate?.take(10)

                                                if (!fecha.isNullOrBlank()) {
                                                    java.time.LocalDate.parse(fecha).format(
                                                        java.time.format.DateTimeFormatter.ofPattern(
                                                            "dd/MM/yyyy"
                                                        )
                                                    )
                                                } else {
                                                    ""
                                                }
                                            } catch (e: Exception) {
                                                item.DocDate?.take(10) ?: ""
                                            },
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )

                                        Checkbox(
                                            checked = facturasSeleccionadas.any {
                                                it.DocEntry == item.DocEntry
                                            },
                                            onCheckedChange = { marcado ->

                                                facturasSeleccionadas =
                                                    if (marcado) {
                                                        facturasSeleccionadas + item
                                                    } else {
                                                        facturasSeleccionadas.filter {
                                                            it.DocEntry != item.DocEntry
                                                        }
                                                    }
                                            }
                                        )
                                    }
                                }

                                // RESTO DE LA TARJETA: NAVEGACIÓN AL DETALLE

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            Toast.makeText(
                                                context,
                                                "Para seleccionar esta factura, marque el checkbox.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                ) {

                                    Spacer(modifier = Modifier.height(6.dp))

                                    SelectionContainer {
                                        Text(
                                            text = "Referencia: ${item.NumAtCard ?: ""}",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    Text(
                                        text = "${item.CardCode ?: ""} - ${item.CardName ?: ""}",
                                        fontSize = 14.sp
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    SelectionContainer {
                                        Text(
                                            text = "BL: ${item.U_BL ?: ""}",
                                            fontSize = 13.sp
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "Contenedor: ${item.U_Contenedor ?: ""}",
                                        fontSize = 13.sp
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "Invoice: ${item.U_InvoiceNo ?: ""}",
                                        fontSize = 13.sp
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "Referencia: ${item.U_BL ?: ""}",
                                        fontSize = 13.sp
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = item.JrnlMemo ?: "",
                                        fontSize = 13.sp
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "Total: ${
                                            NumberFormat.getNumberInstance(Locale("es", "CL"))
                                                .apply {
                                                    minimumFractionDigits = 0
                                                    maximumFractionDigits = 0
                                                }
                                                .format(
                                                    item.DocTotal?.toDoubleOrNull() ?: 0.0
                                                )
                                        }",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // BOTÓN CONTINUAR: SIEMPRE VISIBLE AL PIE

                Button(
                    onClick = {

                        val docEntries = facturasSeleccionadas.joinToString(",") {
                            it.DocEntry.toString()
                        }

                        val docNums = facturasSeleccionadas.joinToString(",") {
                            it.DocNum.toString()
                        }

                        val numeroBLSeleccionado =
                            facturasSeleccionadas.first().U_BL.orEmpty()

                        navController.navigate(
                            "detalleFacturaReserva/$docEntries/$docNums/$numeroBLSeleccionado"
                        )
                    },
                    enabled = facturasSeleccionadas.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = 6.dp,
                            bottom = 8.dp
                        )
                        .height(48.dp),
                    shape = RectangleShape
                ) {
                    Text(
                        "CONTINUAR (${facturasSeleccionadas.size})",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showDialog) {

        mostrarDialogo20(
            titulo = "Aviso!",
            mensaje = mensajeError,
            onDismiss = {
                showDialog = false
            }
        )
    }
}

