package com.makita.controlstock.data.network

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import com.google.gson.annotations.SerializedName
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import okhttp3.ResponseBody
import retrofit2.http.Query


data class ItemMovimiento(
    val fila: Int,
    val item: String,
    val cantidad: String,
    val serieDesde: String = "",
    val serieHasta: String = "",
    val ean: String = ""
)


data class CerrarPickingResponse(
    val success: Boolean,
    val message: String,
    val idCabecera: Int? = null,
    val absEntrySAP: Int? = null,
    val idDocumento: Int? = null,
    val estado: String? = null
)


data class UsuarioResponse(
    val Empresa: String,
    val Usuario: String,
    val Capturador: String,
    val Periodo: String,
    val Mes: String,
    val Fecha: String,
    val TipoProducto: String
)


data class LoginRequest(
    val usuario: String,
    val password: String
)

data class LoginResponse(
    val ok: Boolean,
    val mensaje: String? = null,
    val usuario: String? = null
)

data class LoginSAPRequest(
    val UserName: String,
    val Password: String,
    val CompanyDB: String
)

data class LoginSAPResponse(
    val ok: Boolean,
    val message: String
)

data class BodegaOrigenResponse(
    val WhsCode: String,
    val WhsName: String,
    val LocationCode: Int,
    val LocationName: String,
    val IsDefault: Int
)


data class ItemResponse(
    var ubicacion: String,
    var descripcion: String,
    var item: String,
    var tipoItem: String
)



data class ItemNombreResponse(
    val ubicacion: String,
    val descripcion: String,
    val item: String,
    val tipoItem: Int,
    val nombreItem: String
)

data class ObtenerNombreItemResponse(
    val success: Boolean,
    val data: List<ItemNombreResponse>,
    val message: String
)

data class CantidadResponse(
    val cantidad: Double
)


data class SolicitudTransferenciaRequest(
    val itemCode: String,
    val fromWarehouse: String,
    val toWarehouse: String,
    val quantity: Double,
    val binOrigen: Int,
    val binDestino: Int,
    val docDate: String,
    val usuario: String
)





data class UbicacionResponse(
    @SerializedName("Ubicacion")
    var ubicacion: String,
    @SerializedName("Item")
    var item: String,
    @SerializedName("Descripcion")
    var descripcion: String,
    @SerializedName("PrimeraUbicacion")
    var primeraUbicacion: String,
    @SerializedName("UbicacionStandar")
    var ubicacionStandar: String,
    @SerializedName("Bodega")
    var bodega: String,
    @SerializedName("Cantidad")
    var cantidad: String,
    @SerializedName("Estado")
    var estado: String,
    @SerializedName("BarCode")
    var BarCode: String
)


data class ObtenerStockUbicacionResponse(
    val status: Int,
    val data: List<UbicacionResponse>? = null,
    val error: String? = null
)

data class PendientesResponse(

    val status: Int,
    val data: List<TransferenciaPendienteResponse> = emptyList(),
    val error: String? = null
)

data class ProcesadasResponse(
    val status: Int,
    val data: List<TransferenciaResponse> = emptyList(),
    val error: String? = null
)



data class TransferenciaResponse(
    val DocEntry: Int,
    val DocNum: Int,
    val DocDate: String,
    val Usuario: String,

    val LineNum: Int,
    val ItemCode: String,
    val ItemDescription: String,
    val Quantity: Double,
    val WarehouseCode: String,

    val FirstBin: Int? = null,

    val BinAbsEntryDestino: Int? = null,
    val BinCodeDestino: String? = null,

    val BinAbsEntryOrigen: Int? = null,
    val BinCodeOrigen: String? = null
)


data class ProcesadasSalidaResponse(
    val status: Int,
    val data: List<SalidaMercanciaResponse> = emptyList(),
    val error: String? = null
)


data class SalidaMercanciaResponse(
    val DocEntry: Int,
    val DocNum: Int,
    val DocDate: String,
    val Usuario: String,

    val LineNum: Int,
    val ItemCode: String,
    val ItemDescription: String,
    val Quantity: Double,
    val WarehouseCode: String,

    val FirstBin: Int? = null,

    val BinAbsEntryOrigen: Int? = null,
    val BinCodeOrigen: String? = null
)



data class ProcesadasEntradaResponse(
    val status: Int,
    val data: List<EntradaMercanciaResponse> = emptyList(),
    val error: String? = null
)

data class EntradaMercanciaResponse(
    val DocEntry: Int,
    val DocNum: Int,
    val DocDate: String,
    val Usuario: String,
    val LineNum: Int,
    val ItemCode: String,
    val ItemDescription: String,
    val Quantity: Double,
    val WarehouseCode: String,
    val FirstBin: Int? = null,
    val BinAbsEntryOrigen: Int? = null,
    val BinCodeOrigen: String? = null
)


data class TransferenciaPendienteResponse(
    val Code: String,
    val U_Folio: String,
    val U_Usuario: String,
    val U_DocDate: String,
    val U_DocType: String,
    val U_ItemCode: String,
    val U_Descripcion: String,
    val U_Cantidad: Double,
    val U_UbiOrigen: String,
    val U_UbiDestino: String,
    val U_BodOrigen: String,
    val U_BodDestino: String,
    val U_Estado: String
)


data class TransferRequest(
    val itemCode: String,
    val fromWarehouse: String,
    val toWarehouse: String,
    val quantity: Double,
    val binOrigen: Int,
    val binDestino: Int,
    val docDate: String,
    val usuario: String
)



data class ListaTrasladoSolicitudResponse(
    val status: Int,
    val data: List<SolicitudCabeceraResponse> = emptyList(),
    val error: String? = null
)

data class SolicitudCabeceraResponse(
    val DocEntry: Int,
    val DocNum: Int,
    val DocDate: String,
    val CardCode: String?,
    val CardName: String?,
    val FromWarehouse: String?,
    val ToWarehouse: String?,
    val WhsName: String?,
    val JrnlMemo: String?
)




data class ListaPickingSolicitudResponse(
    val status: Int,
    val data: List<PickingCabeceraResponse> = emptyList(),
    val error: String? = null
)

data class PickingCabeceraResponse(
    val AbsEntry : Int,
    val ObjType : String?,
    val ObjTypeName : String?,
    val PickDate: String,
    val U_PGX_LIGO_USUARIO : String?,
    val Remarks : String?,
    val Status: String?,
    val StatusName: String?
)



data class ListaPickingDetalleResponse(
    val status: Int,
    val data: List<PickingDetalleResponse> = emptyList(),
    val error: String? = null
)

data class PickingDetalleResponse(
val AbsEntry : Int,
val PickEntry : String?,
val ItemCode : String?,
val CantidadLiberada : String,
val CantidadPickeada : String?,
val CantidadCapturada : Double?,
val CantidadPickeadaSAP : Double?,
val WhsCode : String?,
val BinAbs : String?,
val BinCode : String?,
val CantidadBin :   Double?,
val CantidadPickeadaBin :  Double?,
val OrderEntry : String?,
val OrderLine : String?,
val BaseObject : String?,
val BarCode : String?

)



data class ListaPickingDetalleUbicacionResponse(
    val status: Int,
    val data: List<PickingDetalleUbicacionResponse> = emptyList(),
    val error: String? = null
)

data class PickingDetalleUbicacionResponse(
    val IdDetalle: Int?,
    val AbsEntry : Int,
    val PickEntry : String?,
    val ItemCode : String?,
    val ItemName : String?,
    val ItmsGrpCod : String?,
    val ItmsGrpNam : String?,
    val WhsCode : String?,
    val CantidadLiberada : Int?,
    val CantidadPickeada : Int?,
    val BinAbs : String?,
    val BinCode : String?,
    val CantidadBin :   Double?,
    val CantidadPickeadaBin :  Double?,
    val OrderEntry : String?,
    val OrderLine : String?,
    val BaseObject : String?,
    val CantidadCapturada: Int?,
    val BarCode : String?
)

data class RegistrarPickingCapturaRequest(
    val idDetalle: Int,
    val numeroSerie: String,
    val cantidad: Int,
    val whsCode: String,
    val binAbs: Int,
    val barCode: String?,
    val usuario: String
)


data class ObtenerDetalleFacturaReservaResponse(
    val success: Boolean,
    val data: List<FacturaReservaDetalleResponse>?
)




/*
data class SolicitudDetalleResponse(
    val LineNum: Int,
    val ItemCode: String,
    val ItemDescription: String,
    val Quantity: Double
)
*/


data class SalidaMercanciaRequest(
    val itemCode: String,
    val fromWarehouse: String,
    val quantity: Double,
    val binOrigen: Int,
    val docDate: String,
    val usuario: String
)

data class EntradaMercanciaRequest(
    val itemCode: String,
    val fromWarehouse: String,
    val quantity: Double,
    val binOrigen: Int,
    val docDate: String,
    val usuario: String
)




data class TransferLine(

    val ItemCode: String,
    val ItemDescription: String?,
    val Quantity: Double,
    val FromWarehouseCode: String?,
    val WarehouseCode: String?

)


data class GenericResponse(

    val status: Int,
    val message: String? = null,
    val error: String? = null
)

data class SolicitudDetalleResponse(
    val status: Int,
    val data: List<SolicitudDetalleItem> = emptyList(),
    val error: String? = null
)

data class SolicitudDetalleItem(
    val LineNum: Int,
    val ItemCode: String,
    val Dscription: String,
    val Quantity: Double,
    val CantidadCapturada: Double
)


data class RegistrarTrasladoSolicitudRequest(
    val DocNumOWTQ: Int,
    val FechaProceso: String,
    val Usuario: String,
    val FromWhsCode: String,
    val ToWhsCode: String,
    val UbicacionOrigen: String,
    val UbicacionDestino: String,
    val ItemCode: String,
    val SerieDesde: String,
    val SerieHasta: String,
    val CodigoEAN: String
)


data class RegistrarTrasladoSolicitudDetalleRequest(
    val IdCabecera: Int,
    val LineNum: Int,
    val ItemCode: String,
    val Quantity: Int,
    val CantidadCapturada: Int,
    val BinAbsOrigen: Int?,
    val BinCodeOrigen: String?,
    val BinAbsDestino: Int?,
    val BinCodeDestino: String?,
    val Estado: String
)


data class RegistrarCapturaRequest(
    val IdDetalle: Int,
    val NumeroSerie: String,
    val Cantidad: Int,
    val Usuario: String,
    val FechaCaptura: String
)

data class RespuestaGeneral(
    val status: Int,
    val message: String,
    val error: String? = null
)

data class IniciarSolicitudLecturaRequest(
    val usuario: String
)


data class RespuestaGenerica(
    val success: Boolean,
    val message: String,
    val idCabecera: Int? = null
)



data class SolicitudLecturaCabeceraResponse(
    val id: Int,
    val docEntryOWTQ: Int,
    val docNumOWTQ: Int,
    val cardCode: String,
    val cardName: String,
    val fromWhsCode: String,
    val toWhsCode: String,
    val docDate: String?,
    val docDueDate: String?,
    val comments: String?,
    val usuario: String,
    val estado: String
)


data class SolicitudLecturaDetalleResponse(
    val id: Int,
    val idCabecera: Int,
    val lineNum: Int,
    val itemCode: String,
    val dscription: String,
    val quantity: Int,
    val cantidadCapturada: Int,
    val openQty: Int,
    val fromWhsCode: String,
    val toWhsCode: String,
    val binAbsOrigen: Int?,
    val binCodeOrigen: String?,
    val binAbsDestino: Int?,
    val binCodeDestino: String?,
    val lineStatus: String?,
    val tipoItem: String?,
    val estado: String
)

data class SolicitudLecturaResponse(
    val success: Boolean,
    val cabecera: SolicitudLecturaCabeceraResponse,
    val detalle: List<SolicitudLecturaDetalleResponse>
)


data class RegistrarCapturaSolicitudRequest(
    val idCabecera: Int,
    val itemCode: String,
    val fromWhsCode: String,
    val toWhsCode: String,
    val binAbsOrigen: Int?,
    val binCodeOrigen: String,
    val binAbsDestino: Int?,
    val binCodeDestino: String,
    val serieDesde: String,
    val serieHasta: String,
    val codigoEAN: String,
    val usuario: String,
    val tipoItem: String,
    val cantidad: Int
)


data class BinUbicacionResponse(
    val success: Boolean,
    val binAbs: Int?,
    val binCode: String?,
    val whsCode: String?,
    val message: String?
)

data class CrearTransferenciaSolicitudRequest(
    val idCabecera: Int
)


data class CrearTransferenciaSolicitudResponse(
    val success: Boolean,
    val status: Int,
    val message: String? = null,
    val docEntry: Int? = null,
    val docNum: Int? = null,
    val series: Int? = null
)



// PARA CAPTURAR PICKING
data class IniciarPickingLecturaRequest(
    val usuario: String
)

/* Similar al de BIN pero para picking*/
data class DatosUbicacionResponse(
    val success: Boolean,
    val binAbs: Int?,
    val binCode: String?,
    val whsCode: String?,
    val barCode: String?,
    val message: String?
)

/* ANTES

data class RegistrarPickingCapturaResponse(
    val success: Boolean,
    val message: String
)

*/


data class RegistrarPickingCapturaResponse(
    val success: Boolean,
    val message: String,
    val idDetalle: Int,
    val idCabecera: Int,
    val detalleCompleto: Boolean,
    val pickingCompleto: Boolean,
    val totalDetalles: Int,
    val detallesCompletados: Int,
    val siguienteDetalle: SiguienteDetalleResponse? = null
)

data class SiguienteDetalleResponse(
    val Id: Int,
    val ItemCode: String?,
    val WhsCode: String?,
    val BinAbs: Int?,
    val BinCode: String?,
    val CantidadLiberada: Int,
    val CantidadCapturada: Int,
    val Estado: String?,
    val PickEntry: Int?
)


data class ObtenerIdCabeceraPickingResponse(
    val success: Boolean,
    val message: String?,
    val idCabecera: Int?
)


data class PickingCapturaResponse(
    @SerializedName("Id")
    val id: Int,

    @SerializedName("IdDetalle")
    val idDetalle: Int,

    @SerializedName("NumeroSerie")
    val numeroSerie: String?,

    @SerializedName("Cantidad")
    val cantidad: Int,

    @SerializedName("WhsCode")
    val whsCode: String?,

    @SerializedName("BinAbs")
    val binAbs: Int?,

    @SerializedName("BarCode")
    val barCode: String?,

    @SerializedName("Usuario")
    val usuario: String?,

    @SerializedName("FechaCaptura")
    val fechaCaptura: String?,

    @SerializedName("Procesado")
    val procesado: Boolean,

    @SerializedName("ItemCode")
    val ItemCode: String?,

    @SerializedName("ItemName")
    val ItemName: String?
)

data class PickingCapturasResponse(
    val success: Boolean,
    val data: List<PickingCapturaResponse>,
    val message: String?
)


data class EliminarPickingCapturaResponse(
    val success: Boolean,
    val message: String,
    val idCaptura: Int?,
    val idDetalle: Int?
)

data class EnviarDetalleASAPRequest(
    val idCabecera: Int,
    val absEntry: Int,
    val enviarParcial: Boolean
)
/*
data class EnviarDetalleASAPResponse(
    val success: Boolean,
    val message: String?,
    val idCabecera: Int?,
    val idDetalle: Int?,
    val absEntry: Int?,
    val binAbs: Int?,
    val capturas: List<PickingCapturaResponse>?
)*/

data class EnviarDetalleASAPResponse(
    val success: Boolean,
    val message: String?,
    val idCabecera: Int?,
    val absEntry: Int?,
    val detallesEnviados: Int?,
    val sapStatus: String?
)

data class VerificarPickingCompletoResponse(
    val success: Boolean,
    val idCabecera: Int?,
    val pickingCompleto: Boolean,
    val totalDetalles: Int,
    val detallesCompletados: Int,
    val message: String? = null
)


data class EstadoPickingResponse(
    val success: Boolean,
    val idCabecera: Int? = null,
    val estado: String? = null,
    val pickingCompleto: Boolean = false,
    val message: String? = null
)


data class ObtenerPickingProcesadoResponse(
    val success: Boolean,
    val data: List<PickingCapturaResponse>,
    val message: String
)


data class PickingOrdenResponse(
    val numeroOrdenVenta: Int,
    val cardCode: String?,
    val cardName: String?,
    val pickingAbsEntry: Int,
    val usuarioAsignado: String?,
    val cantidadItems: Int
)

data class PickingOrdenApiResponse(
    val success: Boolean,
    val data: List<PickingOrdenResponse>,
    val message: String
)


data class OrdenVentaPickingResponse(
    val numeroOrdenVenta: Int,
    val cardCode: String?,
    val cardName: String?,
    val pickingAbsEntry: Int,
    val usuarioAsignado: String?,
    val cantidadItems: Int
)

data class OrdenVentaPickingResponseApiResponse(
    val success: Boolean,
    val data: List<OrdenVentaPickingResponse>,
    val message: String
)

data class UsuarioSapResponse(
    val status: Int,
    val data: List<UsuarioSap>
)

data class UsuarioSap(
    val USER_CODE: String,
    val ACCESO: String,
    val WhsCode: String,
    val NombreSap: String,
    val NombreSapMin: String,
    val NombreResponsable: String
)


/* PARA ORDENES DE COMPRA*/

data class OrdenCompraResponse(
    val OC_DocEntry: Int,
    val OC_DocNum: Int,
    val OC_Fecha: String?,
    val Proveedor: String?,
    val NombreProveedor: String?
)

data class OrdenesCompraResponse(
    val success: Boolean,
    val data: List<OrdenCompraResponse>?
)

data class DetalleOrdenCompraResponse(
    val OC_DocNum: Int,
    val CardCode: String?,
    val CardName: String?,
    val OC_Linea: Int,
    val ItemCode: String?,
    val Dscription: String?,
    val CantidadOC: Double,
    val PendienteOC: Double,
    val Bodega: String?
)

data class DetalleOrdenCompraApiResponse(
    val success: Boolean,
    val data: List<DetalleOrdenCompraResponse>?
)

data class ValidarSocioNegocioResponse(
    val CardCode: String?,
    val CardName: String?
)

data class ValidarSocioNegocioApiResponse(
    val success: Boolean,
    val message: String?,
    val data: List<ValidarSocioNegocioResponse>?
)

data class ValidarNumeroOCResponse(
    val DocEntry: Int,
    val DocNum: Int,
    val CardCode: String?,
    val CardName: String?,
    val DocDate: String?
)

data class ValidarNumeroOCApiResponse(
    val success: Boolean,
    val message: String?,
    val data: List<ValidarNumeroOCResponse>?
)

data class RegistrarCapturaOrdenCompraResponse(
    val idCaptura: Int?,
    val idDetalle: Int?,
    val cantidadCapturada: Int?,
    val pendienteOC: Int?,
    val estado: String?
)

data class RegistrarCapturaOrdenCompraApiResponse(
    val success: Boolean,
    val message: String?,
    val data: RegistrarCapturaOrdenCompraResponse?
)

data class RegistrarCapturaOrdenCompraRequest(
    val idDetalle: Int,
    val numeroSerie: String?,
    val cantidad: Int,
    val whsCode: String?,
    val barCode: String?,
    val usuario: String
)


data class FacturaReservaResponse(
    val DocEntry: Int,
    val DocNum: Int,
    val NumAtCard: String?,
    val JrnlMemo: String?,
    val DocDate: String?,
    val CardCode: String?,
    val CardName: String?,
    val DocTotal: String?,
    val DocStatus: String?,
    val U_BL: String?,
    val U_Contenedor: String?,
    val U_InvoiceNo: String?
)

data class FacturasReservaApiResponse(
    val success: Boolean,
    val data: List<FacturaReservaResponse>?
)

data class FacturaReservaDetalleResponse(
    val DocEntry: Int,
    val DocNum: Int,
    val NumAtCard: String?,
    val JrnlMemo: String?,
    val DocDate: String?,
    val CardCode: String?,
    val CardName: String?,
    val LineNum: Int,
    val ItemCode: String?,
    val Dscription: String?,
    val Quantity: Double?,
    val OpenQty: Double?,
    val WhsCode: String?,
    val CantidadCapturada: Double? = 0.0 ,
    val ItmsGrpCod: String?,
    val ItmsGrpNam: String?
)

data class FacturaReservaDetalleApiResponse(
    val success: Boolean,
    val data: List<FacturaReservaDetalleResponse>?
)

data class ObtenerDetalleIngresoMercanciaSQLApiResponse(
    val success: Boolean,
    val message: String?,
    val data: List<DetalleIngresoMercanciaSQLResponse>?
)

data class DetalleIngresoMercanciaSQLResponse(
    val Id: Int,
    val IdCabecera: Int,
    val LineNum: Int,
    val ItemCode: String,
    val ItemName: String?,
    val WhsCode: String?,
    val CantidadFactura: Double,
    val CantidadPendiente: Double,
    val CantidadCapturada: Double,
    val Estado: String
)


data class CrearIngresoMercanciaCabeceraRequest(
    val docEntrySAP: List<Int>,
    val docNumSAP: List<Int>,
    val numeroBL: String,
    val cardCode: String?,
    val cardName: String?,
    val usuario: String?
)

data class CrearIngresoMercanciaCabeceraData(
    val numeroBL: String,
    val totalFacturas: Int,
    val cabeceras: List<IngresoMercanciaCabeceraCreada>
)

data class IngresoMercanciaCabeceraCreada(
    val idCabecera: Int,
    val docEntrySAP: Int,
    val docNumSAP: Int,
    val cabeceraCreada: Boolean
)

data class CrearIngresoMercanciaCabeceraApiResponse(
    val success: Boolean,
    val message: String?,
    val data: CrearIngresoMercanciaCabeceraData?
)

data class CrearIngresoMercanciaDetalleRequest(
    val idCabecera: Int,
    val detalles: List<FacturaReservaDetalleResponse>
)

data class CrearIngresoMercanciaDetalleApiResponse(
    val success: Boolean,
    val message: String?,
    val data: Any? = null
)

data class PrimeraBodegaIngresoMercanciaResponse(
    val success: Boolean,
    val data: PrimeraBodegaIngresoMercanciaData?,
    val message: String?
)

data class PrimeraBodegaIngresoMercanciaData(
    @SerializedName("WhsCode")
    val whsCode: String
)

data class ValidarBodegaIngresoMercanciaRequest(
    val idCabecera: Int,
    val whsCode: String
)

data class ValidarArticuloIngresoMercanciaRequest(
    val idCabeceras: List<Int>,
    val whsCode: String,
    val itemCode: String
)

data class ValidacionIngresoMercanciaResponse(
    val success: Boolean,
    val valida: Boolean,
    val message: String
)

data class ValidarArticuloIngresoMercanciaResponse(
    val success: Boolean,
    val valida: Boolean,
    val data: ArticuloIngresoMercanciaData?,
    val message: String
)


data class ArticuloIngresoMercanciaData(
    @SerializedName("Id")
    val id: Int,

    @SerializedName("LineNum")
    val lineNum: Int,

    @SerializedName("ItemCode")
    val itemCode: String,

    @SerializedName("ItemName")
    val itemName: String?,

    @SerializedName("WhsCode")
    val whsCode: String,

    @SerializedName("CantidadFactura")
    val cantidadFactura: Double,

    @SerializedName("CantidadPendiente")
    val cantidadPendiente: Double,

    @SerializedName("CantidadCapturada")
    val cantidadCapturada: Double,

    @SerializedName("Estado")
    val estado: String,

    @SerializedName("CantidadPendienteTotal")
    val cantidadPendienteTotal: Double = 0.0
)



data class RegistrarCapturaIngresoMercanciaRequest(
    val idCabeceras: List<Int>,
    val itemCode: String,
    val numeroSerie: String? = null,
    val cantidad: Int,
    val whsCode: String,
    val barCode: String? = null,
    val usuario: String
)


data class RegistrarCapturaIngresoMercanciaApiResponse(
    val success: Boolean,
    val message: String?,
    val data: RegistrarCapturaIngresoMercanciaData?
)

data class RegistrarCapturaIngresoMercanciaData(
    val numeroBL: String?,
    val itemCode: String,
    val cantidadRegistrada: Int,
    val totalFacturasAfectadas: Int,
    val distribuciones: List<RegistrarCapturaIngresoMercanciaDistribucion>
)

data class RegistrarCapturaIngresoMercanciaDistribucion(
    val idCaptura: Int,
    val idDetalle: Int,
    val idCabecera: Int,
    val docEntrySAP: Int,
    val docNumSAP: Int,
    val itemCode: String,
    val cantidadAsignada: Int,
    val cantidadCapturada: Int,
    val cantidadPendiente: Int,
    val estado: String
)


data class ObtenerIngresosCapturadosResponse(
    val success: Boolean,
    val data: List<IngresoCapturadoResponse> = emptyList(),
    val message: String? = null
)

data class IngresoCapturadoResponse(
    val IdCabecera: Int,
    val DocEntrySAP: Int,
    val DocNumSAP: Int? = null,

    val IdDetalle: Int,
    val LineNum: Int,
    val ItemCode: String,
    val ItemName: String?,
    val Bodega: String?,

    val CantidadFactura: Double,
    val CantidadCapturada: Double,
    val CantidadPendiente: Double,
    val EstadoDetalle: String?,

    val IdCaptura: Int,
    val NumeroSerie: String?,
    val Cantidad: Int,
    val WhsCode: String?,
    val BarCode: String?,
    val Usuario: String,
    val FechaCaptura: String,
    val Procesado: Boolean
)

data class EliminarCapturaIngresoMercanciaResponse(
    val success: Boolean,
    val message: String?,
    val data: EliminarCapturaIngresoMercanciaData?
)

data class EliminarCapturaIngresoMercanciaData(
    val idCaptura: Int,
    val cantidadEliminada: Double,
    val cantidadCapturada: Double,
    val cantidadPendiente: Double,
    val estado: String
)

data class EnviarIngresoMercanciaASAPResponse(
    val success: Boolean,
    val message: String?,
    val data: EnviarIngresoMercanciaASAPData? = null
)

data class EnviarIngresoMercanciaASAPData(
    val idCabecera: Int,
    val docEntrySAP: Int,
    val docNumSAP: Int,
    val cantidadLineas: Int,
    val yaExistia: Boolean? = false
)

data class ObtenerStockItemResponse(
    val status: Int,
    val data: List<UbicacionResponse>? = null,
    val error: String? = null
)

data class ObtenerStockItemPorBodegaResponse(
    val status: Int,
    val data: List<StockItemBodegaResponse>? = null,
    val error: String? = null
)

data class StockItemBodegaResponse(
    val ItemCode: String?,
    val ItemName: String?,
    val WhsCode: String?,
    val Stock: Double?,
    val Grupo:  String?,
    val NombreGrupo:  String?,
    val CodigoBarra :  String?
)



data class BodegaLocal(
    @SerializedName("WhsCode")
    val whsCode: String,

    @SerializedName("WhsName")
    val whsName: String,

    @SerializedName("BinActivat")
    val binActivat: String
)

data class BodegasLocalResponse(
    val success: Boolean,
    val data: List<BodegaLocal>
)

data class OpcionDashboard(
    val titulo: String,
    val subtitulo: String,
    val icono: ImageVector,
    val ruta: String,
    val descripcionAyuda: String = ""
)

data class EnviarStockBodegaRequest(
    val bodega: String,
    val detalle: List<StockItemBodegaResponse>
)

data class EnviarStockBodegaResponse(
    val status: Int,
    val mensaje: String,
    val bodega: String? = null,
    val totalItems: Int? = null
)


data class ValidarNumeroBLResponse(
    val success: Boolean,
    val data: List<ValidarNumeroBLDetalle>?
)

data class ValidarNumeroBLDetalle(
    val DocEntry: Int,
    val DocNum: Int,
    val CardCode: String?,
    val CardName: String?,
    val NumAtCard: String?,
    val U_BL: String?
)


data class RecepcionPendienteResponse(
    val success: Boolean,
    val data: List<RecepcionPendiente>?,
    val message: String? = null
)

data class RecepcionPendiente(
    val AbsEntry: Int,
    val Name: String?,
    val OwnerCode: String?,
    val OwnerName: String?,
    val PickDate: String?,
    val CardCode: String?,
    val CardName: String?,
    val LicTradNum: String?,
    val DocNum: Int,
    val Tipo: String?,
    val ItemsDuplicados: String?,
    val NumLlamada: Int
)


data class ComprasRecepcionDetalleResponse(
    val success: Boolean,
    val data: List<ComprasRecepcionDetalle>
)

data class ComprasRecepcionDetalle(
    val DocEntry: Int,
    val Name: String,
    val OwnerCode: String?,
    val OwnerName: String?,
    val ItemCode: String,
    val Dscription: String?,
    val ManBtchNum: String?,
    val ManSerNum: String?,
    val FromWhsCod: String,
    val BinActivat: String?,
    val Quantity: Double?,
    val OpenQty: Double,
    val RelQtty: Double,
    val BinCode: String?,
    val BinCodeEntry: Int?,
    val BarCodeBin: String?,
    val OrderEntry: Int,
    val OrderLine: Int,
    val PickEntry: Int,
    val BatToWarehouse: String?,
    val DocType: String,
    val DocStatus: String,
    val ObjType: String,
    val DocNum: Int,
    val AltSortCod: String?,
    val Price: Double?,
    val QuantityRecep: Double?,
    val FolioNum: Int,
    val OrdenCompra: Int,
    val ArticulosUnidad: Double?,
    val QuantityInv: Double?,
    val UMedidaInv: String,
    val UMedida: String?
)

data class IniciarPosicionamientoRecepcionRequest(
    val absEntry: Int,
    val docNum: Int,
    val usuario: String?
)

data class IniciarPosicionamientoRecepcionResponse(
    val success: Boolean,
    val message: String,
    val data: IniciarPosicionamientoRecepcionData?
)

data class IniciarPosicionamientoRecepcionData(
    val idCabecera: Int,
    val absEntry: Int,
    val docNum: Int,
    val totalArticulos: Int?
)


data class ObtenerPosicionamientoRecepcionDetalleResponse(
    val success: Boolean,
    val data: List<PosicionamientoRecepcionDetalle>
)

data class PosicionamientoRecepcionDetalle(
    val Id: Int,
    val IdCabecera: Int,
    val DocEntry: Int,
    val ItemCode: String,
    val BodegaOrigen: String,
    val BatToWarehouse: String?,
    val CantidadPendiente: Double,
    val CantidadCapturada: Double,
    val BinCode: String?,
    val BinCodeEntry: Int?,
    val OrderEntry: Int?,
    val OrderLine: Int?,
    val PickEntry: Int?,
    val Estado: String,
    val Dscription: String?
)

data class RegistrarPosicionamientoRecepcionRequest(
    val idDetalle: Int,
    val itemCode: String,
    val codigoLeido: String?,
    val cantidad: Double,
    val usuario: String?
)

data class RegistrarPosicionamientoRecepcionResponse(
    val success: Boolean,
    val message: String,
    val data: RegistrarPosicionamientoRecepcionData?
)

data class RegistrarPosicionamientoRecepcionData(
    val idDetalle: Int,
    val itemCode: String,
    val cantidadCapturada: Double,

    val cantidadPendiente: Double,
    val estado: String
)


data class ConfirmarUbicacionPosicionamientoRecepcionRequest(
    val idDetalle: Int,
    val ubicacion: String
)

data class ConfirmarUbicacionPosicionamientoRecepcionResponse(
    val success: Boolean,
    val message: String,
    val data: ConfirmarUbicacionPosicionamientoRecepcionData?
)

data class ConfirmarUbicacionPosicionamientoRecepcionData(
    val idDetalle: Int,
    val itemCode: String,
    val bodegaDestino: String,
    val binCode: String,
    val binCodeEntry: Int
)

data class ValidarArticuloSolicitudRequest(
    val idCabecera: Int,
    val itemCode: String
)

data class ValidarArticuloSolicitudResponse(
    val status: Int?,
    val success: Boolean,
    val message: String?
)

data class ObtenerCapturasSolicitudResponse(
    val success: Boolean,
    val message: String?,
    val data: List<CapturaSolicitudResponse> = emptyList()
)

data class CapturaSolicitudResponse(
    val IdCaptura: Int,
    val IdDetalle: Int,
    val ItemCode: String,
    val ItemName: String?,
    val CantidadSolicitada: Double,
    val CantidadCapturada: Double,
    val Cantidad: Int,
    val NumeroSerie: String?,
    val FromWhsCode: String?,
    val BarCodeOrigen: String?,
    val ToWhsCode: String?,
    val BarCodeDestino: String?,
    val Usuario: String,
    val FechaCaptura: String,
    val Procesado: Boolean,
    val IdCabecera: Int,
    val DocNumOWTQ: Int,
    val Estado: String,
    val DocEntryOWTR: Int?,
    val DocNumOWTR: Int?
)

data class EliminarCapturaSolicitudResponse(
    val status: Int? = null,
    val success: Boolean,
    val message: String?,
    val idCaptura: Int? = null,
    val idCabecera: Int? = null,
    val cantidadEliminada: Int? = null
)


data class FacturaReservaBL(
    val DocEntry: Int,
    val DocNum: Int,
    val NumAtCard: String?,
    val JrnlMemo: String?,
    val DocDate: String?,
    val CardCode: String?,
    val CardName: String?,
    val DocTotal: Double?,
    val DocStatus: String?,
    val U_BL: String,
    val U_Contenedor: String?,
    val U_InvoiceNo: String?
)



interface ApiService
{


    @GET("api/obtenerBLDisponibles")
    suspend fun obtenerBLDisponibles(): Response<List<FacturaReservaBL>>


    @DELETE("api/eliminar-captura-solicitud/{idCaptura}")
    suspend fun eliminarCapturaSolicitud(
        @Path("idCaptura") idCaptura: Int
    ): EliminarCapturaSolicitudResponse


    @DELETE("api/eliminar-todas-capturas-solicitud/{idCabecera}")
    suspend fun eliminarTodasCapturasSolicitud(
        @Path("idCabecera") idCabecera: Int
    ): EliminarCapturaSolicitudResponse

    @GET("api/obtener-capturas-solicitud/{docEntryOWTQ}")
    suspend fun obtenerCapturasSolicitud(
        @Path("docEntryOWTQ") docEntryOWTQ: Int
    ): ObtenerCapturasSolicitudResponse


    @POST("api/validar-articulo-solicitud")
    suspend fun validarArticuloSolicitud(
        @Body request: ValidarArticuloSolicitudRequest
    ): Response<ValidarArticuloSolicitudResponse>

    @POST("api/registrarPosicionamientoRecepcion")
    suspend fun registrarPosicionamientoRecepcion(
        @Body request: RegistrarPosicionamientoRecepcionRequest
    ): RegistrarPosicionamientoRecepcionResponse


    @POST("api/confirmarUbicacionPosicionamientoRecepcion")
    suspend fun confirmarUbicacionPosicionamientoRecepcion(
        @Body request: ConfirmarUbicacionPosicionamientoRecepcionRequest
    ): ConfirmarUbicacionPosicionamientoRecepcionResponse


    @GET("api/obtenerPosicionamientoRecepcionDetalle/{idCabecera}")
    suspend fun obtenerPosicionamientoRecepcionDetalle(
        @Path("idCabecera") idCabecera: Int
    ): ObtenerPosicionamientoRecepcionDetalleResponse


    @POST("api/iniciarPosicionamientoRecepcion")
    suspend fun iniciarPosicionamientoRecepcion(
        @Body request: IniciarPosicionamientoRecepcionRequest
    ): IniciarPosicionamientoRecepcionResponse

    @GET("api/obtenerComprasRecepcionDetalle/{absEntry}")
    suspend fun obtenerComprasRecepcionDetalle(
        @Path("absEntry") absEntry: Int
    ): ComprasRecepcionDetalleResponse

    @GET("api/obtener-recepciones-pendientes")
    suspend fun obtenerRecepcionesPendientes(
        @Query("docNum") docNum: Int? = null
    ): RecepcionPendienteResponse

    @GET("api/obtenerStockItemBod01/{item}")
    suspend fun obtenerStockItemBod01(
        @Path("item") item: String
    ): ObtenerStockItemPorBodegaResponse


    @GET("validarNumeroBL")
    suspend fun validarNumeroBL(
        @Query("numeroBL") numeroBL: String
    ): ValidarNumeroBLResponse

    @POST("api/enviar-stock-bodega")
    suspend fun enviarStockBodega(
        @Body request: EnviarStockBodegaRequest
    ): EnviarStockBodegaResponse

    @GET("api/obtenerBodegasLocal")
    suspend fun obtenerBodegasLocal(): BodegasLocalResponse

    @GET("api/obtenerStockItemPorBodega")
    suspend fun obtenerStockItemPorBodega(@Query("bodega") bodega: String): ObtenerStockItemPorBodegaResponse

    @POST("api/enviarIngresoMercanciaASAP/{idCabecera}")
    suspend fun enviarIngresoMercanciaASAP(
        @Path("idCabecera") idCabecera: Int
    ): EnviarIngresoMercanciaASAPResponse

    @DELETE("api/eliminarCapturaIngresoMercancia/{idCaptura}")
    suspend fun eliminarCapturaIngresoMercancia(
        @Path("idCaptura") idCaptura: Int
    ): EliminarCapturaIngresoMercanciaResponse

    @GET("api/obtenerIngresosCapturados/{docEntrySAP}")
    suspend fun obtenerIngresosCapturados(
        @Path("docEntrySAP") docEntrySAP: String
    ): ObtenerIngresosCapturadosResponse

    @POST("api/registrarCapturaIngresoMercancia")
    suspend fun registrarCapturaIngresoMercancia(
        @Body request: RegistrarCapturaIngresoMercanciaRequest
    ): RegistrarCapturaIngresoMercanciaApiResponse

    @GET("api/obtenerPrimeraBodegaIngresoMercancia/{idCabecera}")
    suspend fun obtenerPrimeraBodegaIngresoMercancia(
        @Path("idCabecera") idCabecera: Int
    ): PrimeraBodegaIngresoMercanciaResponse

    @POST("api/validarBodegaIngresoMercancia")
    suspend fun validarBodegaIngresoMercancia(
        @Body request: ValidarBodegaIngresoMercanciaRequest
    ): ValidacionIngresoMercanciaResponse

    @POST("api/validarArticuloIngresoMercancia")
    suspend fun validarArticuloIngresoMercancia(
        @Body request: ValidarArticuloIngresoMercanciaRequest
    ): ValidarArticuloIngresoMercanciaResponse

    @POST("api/crearIngresoMercanciaCabecera")
    suspend fun crearIngresoMercanciaCabecera(
        @Body request: CrearIngresoMercanciaCabeceraRequest
    ): CrearIngresoMercanciaCabeceraApiResponse

    @POST("api/crearIngresoMercanciaDetalle")
    suspend fun crearIngresoMercanciaDetalle(
        @Body request: CrearIngresoMercanciaDetalleRequest
    ): CrearIngresoMercanciaDetalleApiResponse

    @GET("api/obtenerDetalleIngresoMercanciaSQL/{docEntrySAP}")
    suspend fun obtenerDetalleIngresoMercanciaSQL(
        @Path("docEntrySAP") docEntrySAP: Int
    ): ObtenerDetalleIngresoMercanciaSQLApiResponse


    @GET("api/obtenerDetalleFacturaReserva")
    suspend fun obtenerDetalleFacturaReserva(
        @Query("docEntries") docEntries: String
    ): ObtenerDetalleFacturaReservaResponse

    @GET("api/obtenerFacturasReserva")
    suspend fun obtenerFacturasReserva(
        @Query("numeroFactura") numeroFactura: String = "",
        @Query("socioNegocio") socioNegocio: String = "",
        @Query("numAtCard") numAtCard: String = "",
        @Query("numeroBL") numeroBL: String = ""
    ): FacturasReservaApiResponse

    @POST("api/registrarCapturaOrdenCompra")
    suspend fun registrarCapturaOrdenCompra(
        @Body request: RegistrarCapturaOrdenCompraRequest
    ): RegistrarCapturaOrdenCompraApiResponse


    @GET("api/validar-numero-oc")
    suspend fun validarNumeroOC(
        @Query("numeroOC") numeroOC: String
    ): ValidarNumeroOCApiResponse

    @GET("api/validar-socio-negocio")
    suspend fun validarSocioNegocio(
        @Query("cardCode") cardCode: String
    ): ValidarSocioNegocioApiResponse


    @GET("api/obtenerOrdenesCompra")
    suspend fun obtenerOrdenesCompra(
        @Query("numeroOC") numeroOC: String,
        @Query("socioNegocio") socioNegocio: String
    ): OrdenesCompraResponse

    @GET("api/obtenerDetalleOrdenCompra")
    suspend fun obtenerDetalleOrdenCompra(
        @Query("docEntry") docEntry: Int
    ): DetalleOrdenCompraApiResponse

    @POST("api/login-sap")
    suspend fun loginSAP(
        @Body request: LoginSAPRequest
    ): LoginSAPResponse


    @GET("api/validar-usuario/{usuario}")
    suspend fun validarUsuario(
        @Path("usuario") Usuario: String
    ):  String


    @GET("api/obtener-bodega-origen")
    suspend fun obtenerBodegaOrigen(
        @Query("bodega") bodega: String? = null
    ): List<BodegaOrigenResponse>


    @GET("api/validar-ubicacion/{bodega}/{ubicacion}")
    suspend fun validarUbicacionBodega(
        @Path("bodega") bodega: String,
        @Path("ubicacion") ubicacion: String
    ): String


    @GET("api/obtener-bin-ubicacion/{bodega}/{ubicacion}")
    suspend fun obtenerBinUbicacion(
        @Path("bodega") bodega: String,
        @Path("ubicacion") ubicacion: String
    ): BinUbicacionResponse

    @GET("api/validar-Item/{item}")
    suspend fun validarItem(
        @Path("Item") item: String
    ): String

    @GET("api/obtener-ubicacion/{item}")
    suspend fun obtenerUbicacionItem(@Path("item") item: String) : List<ItemResponse>


    @GET("api/obtener-nombre-item/{item}")
    suspend fun obtenerNombreItem(
        @Path("item") item: String
    ): ObtenerNombreItemResponse


    @GET("api/obtener-stock-ubicacion/{ubicacion}")
    suspend fun obtenerStockUbicacion(
        @Path("ubicacion") ubicacion: String
    ): ObtenerStockUbicacionResponse

    @GET("api/obtener-stock-item/{item}")
    suspend fun obtenerStockItem(
        @Path("item") item: String
    ): ObtenerStockItemResponse


    @GET("api/validar-cantidad-ubicacion/{item}/{bodega}/{ubicacion}")
    suspend fun validarCantidadUbicacion(
        @Path("item") item: String,
        @Path("bodega") bodega: String,
        @Path("ubicacion") ubicacion: String
    ): Int


    @GET("api/obtener-absentry-ubicacion/{item}/{bodega}/{ubicacion}")
    suspend fun obtenerAbsEntryUbicacion(
        @Path("item") item: String,
        @Path("bodega") bodega: String,
        @Path("ubicacion") ubicacion: String
    ): Int


    @POST("api/transferencia-stock")
    suspend fun crearTransferencia(
        @Body request: TransferRequest
    ): Response<Unit>

    @POST("api/salida-mercancia")
    suspend fun crearSalidaMercancia(
        @Body request: SalidaMercanciaRequest
    ): Response<Unit>

    @POST("api/entrada-mercancia")
    suspend fun crearEntradaMercancia(
        @Body request: EntradaMercanciaRequest
    ): Response<Unit>




    /* lo usare despues
    @POST("api/solicitud-transferencia")
    suspend fun crearSolicitudTransferencia(
        @Body request: SolicitudTransferenciaRequest
    ): Response<Unit>
   */


    @GET("api/transferencias-diarias/{usuario}")
    suspend fun obtenerTransferenciasDiarias(
        @Path("usuario") usuario: String
    ): ProcesadasResponse


    @POST("api/transferencias-eliminar/{docentry}")
    suspend fun eliminarTransferenciasPendientes(
        @Path("docentry") docentry: String
    ): GenericResponse

    @POST("api/salidamercancia-eliminar/{docentry}")
    suspend fun eliminarSalidaMercancia(
        @Path("docentry") docentry: String
    ): GenericResponse


    @POST("api/iniciar-solicitud-lectura/{docentry}")
    suspend fun iniciarSolicitudLectura(
        @Path("docentry") docEntry: Int,
        @Body request: IniciarSolicitudLecturaRequest
    ): RespuestaGenerica

    @GET("api/salidamercancia-diarias/{usuario}/{bodega}")
    suspend fun obtenerSalidaMercanciasDiarias(
        @Path("usuario") usuario: String,
        @Path("bodega") bodega: String
    ): ProcesadasSalidaResponse

    @GET("api/entradamercancia-diarias/{usuario}/{bodega}")
    suspend fun obtenerEntradaMercanciasDiarias(
        @Path("usuario") usuario: String,
        @Path("bodega") bodega: String
    ): ProcesadasEntradaResponse

    @POST("api/entradamercancia-eliminar/{docentry}")
    suspend fun eliminarEntradaMercancia(
        @Path("docentry") docentry: String
    ): GenericResponse

    @GET("api/traslado-solicitud/{usuario}/{bodega}")
    suspend fun obtenerTrasladoSolicitud(
        @Path("usuario") usuario: String,
        @Path("bodega") bodega: String
    ): ListaTrasladoSolicitudResponse


    @GET("api/obtener-picking-solicitud/{usuario}/{bodega}")
    suspend fun obtenerPickingSolicitud(
        @Path("usuario") usuario: String,
        @Path("bodega") bodega: String
    ): ListaPickingSolicitudResponse

    @GET("api/validar-solicitud/{docnum}")
    suspend fun validarSolicitud(
        @Path("docnum") docnum: String
    ): ListaTrasladoSolicitudResponse

    @GET("api/validar-picking/{AbsEntry}")
    suspend fun validarPicking(
        @Path("AbsEntry") AbsEntry: String
    ): ListaPickingSolicitudResponse



    @GET("api/obtener-picking-detalle/{AbsEntry}")
    suspend fun obtenerPickingDetalle(
        @Path("AbsEntry") AbsEntry: Int
    ): ListaPickingDetalleResponse


    @GET("api/obtener-ubicacion-picking/{AbsEntry}/{BinAbs}/{PickEntry}")
    suspend fun obtenerUbicacionPickingDetalle(
        @Path("AbsEntry") AbsEntry: Int,
        @Path("BinAbs") BinAbs: Int,
        @Path("PickEntry") PickEntry: Int,
    ): ListaPickingDetalleUbicacionResponse


    @GET("api/traslado-solicitud-detalle/{docEntry}")
    suspend fun obtenerDetalleSolicitud(
        @Path("docEntry") docEntry: Int
    ): SolicitudDetalleResponse


    @GET("api/validar-ubicacion-item/{fechainventario}/{item}/{ubicacion}/{usuario}")
    suspend fun validarUbicacionProducto(
        @Path("fechainventario") FechaInventario: String,
        @Path("item") Item: String,
        @Path("ubicacion") Ubicacion: String,
        @Path("usuario") Usuario: String
    ):  String

    @POST("api/registrar-traslado-solicitud")
    suspend fun registrarTrasladoSolicitud(
        @Body request: RegistrarTrasladoSolicitudRequest
    ): RespuestaGeneral

    @GET("api/insertar-inventario/{item}/{tipoitem}")
    suspend fun validarTipoItem(
        @Path("item") Item: String,
        @Path("tipoitem") tipoitem: String
    ):  String


    @GET("api/validar-existe-item/{item}")
    suspend fun validarExisteItem(
        @Path("item") Item: String
    ):  String

    @GET("api/solicitud-lectura/{idCabecera}")
    suspend fun obtenerSolicitudLectura(
        @Path("idCabecera") idCabecera: Int
    ): SolicitudLecturaResponse


    @POST("api/registrar-captura-solicitud")
    suspend fun registrarCapturaSolicitud(
        @Body request: RegistrarCapturaSolicitudRequest
    ): Response<GenericResponse>


    @GET("api/validar-maneja-ubicacion/{bodega}")
    suspend fun validarManejaUbicacion(
        @Path("bodega") bodega: String
    ): String

    @POST("api/crearTransferenciaSolicitud")
    suspend fun crearTransferenciaSolicitud(
        @Body request: CrearTransferenciaSolicitudRequest
    ): CrearTransferenciaSolicitudResponse

    @GET("api/consultar-TipoItem/{item}")
    suspend fun consultarTipoItem(
        @Path("item") Item: String
    ):  String

    @POST("api/iniciar-picking-lectura/{absEntry}")
    suspend fun iniciarPickingLectura(
        @Path("absEntry") absEntry: Int,
        @Body request: IniciarPickingLecturaRequest
    ): RespuestaGenerica

    @POST("api/obtener-cabecera-picking/{docentry}")
    suspend fun obtenerIdCabeceraPicking(
        @Path("docentry") docentry: Int
    ): ObtenerIdCabeceraPickingResponse


    @GET("api/obtener-datos-ubicacion/{bodega}/{ubicacion}")
    suspend fun obtenerDatosUbicacion(
        @Path("bodega") bodega: String,
        @Path("ubicacion") ubicacion: String
    ): DatosUbicacionResponse


    @POST("api/registrar-picking-captura")
    suspend fun registrarPickingCaptura(
        @Body request: RegistrarPickingCapturaRequest
    ): RegistrarPickingCapturaResponse

    @POST("api/cerrar-picking/{item}")
    suspend fun cerrarPicking(
        @Path("item") idCabecera: Int
    ): CerrarPickingResponse



    @GET("api/obtener-picking-capturas/{idDetalle}/{binAbs}")
    suspend fun obtenerPickingCapturas(
        @Path("idDetalle") idDetalle: Int,
        @Path("binAbs") binAbs: Int
    ): PickingCapturasResponse

    @DELETE("api/eliminar-picking-captura/{id}")
    suspend fun eliminarPickingCaptura(
        @Path("id") id: Int
    ): EliminarPickingCapturaResponse

    @POST("api/enviar-detalle-sap")
    suspend fun enviarDetalleASAP(
        @Body request: EnviarDetalleASAPRequest
    ): EnviarDetalleASAPResponse

    @GET("api/verificar-picking-completo/{idCabecera}")
    suspend fun verificarPickingCompleto(
        @Path("idCabecera") idCabecera: Int
    ): VerificarPickingCompletoResponse

    @GET("api/obtener-estado-picking/{absEntry}")
    suspend fun obtenerEstadoPicking(
        @Path("absEntry") absEntry: Int
    ): EstadoPickingResponse


    @GET("api/obtener-picking-procesado/{absEntry}")
    suspend fun obtenerPickingProcesado(
        @Path("absEntry") absEntry: Int
    ): ObtenerPickingProcesadoResponse

    @GET("api/picking-documento/{idDocumento}/pdf")
    suspend fun obtenerPDFPicking(
        @Path("idDocumento") idDocumento: Int
    ): ResponseBody

    @GET("api/picking-por-orden/{docNum}")
    suspend fun obtenerPickingsPorOrden(
        @Path("docNum") docNum: Int
    ): PickingOrdenApiResponse

    @GET("api/orden-por-picking/{absEntry}")
    suspend fun obtenerOrdenPorPicking(
        @Path("absEntry") absEntry: Int
    ): OrdenVentaPickingResponseApiResponse

    @GET("api/obtener-usuario-sap/{usuario}")
    suspend fun obtenerUsuarioSap(
        @Path("usuario") usuario: String
    ): Response<UsuarioSapResponse>




    



































}