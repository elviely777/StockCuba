package cu.stockcuba.app.presentation.ajustes

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import cu.stockcuba.app.domain.model.Moneda
import cu.stockcuba.app.domain.model.DomainError
import cu.stockcuba.app.domain.model.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AjustesDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {

    companion object {
        val NOMBRE_NEGOCIO_KEY = stringPreferencesKey("nombre_negocio")
        val DIRECCION_KEY = stringPreferencesKey("direccion")
        val TELEFONO_KEY = stringPreferencesKey("telefono")
        val MONEDA_KEY = stringPreferencesKey("moneda")
        val IMPUESTO_KEY = doublePreferencesKey("impuesto")
        val TEMA_KEY = stringPreferencesKey("tema")
        
        // Perfiles y Seguridad
        val ROL_ACTUAL_KEY = stringPreferencesKey("rol_actual")
        val NOMBRE_VENDEDOR_ACTUAL_KEY = stringPreferencesKey("nombre_vendedor_actual")
        
        // Tasas de Cambio (Tasa respecto a la moneda principal)
        val TASA_USD_KEY = doublePreferencesKey("tasa_usd")
        val TASA_MLC_KEY = doublePreferencesKey("tasa_mlc")
        val TASA_EUR_KEY = doublePreferencesKey("tasa_eur")

        // PIN security keys (T33)
        val PIN_HASH_KEY = stringPreferencesKey("pin_hash")
        val PIN_SALT_KEY = stringPreferencesKey("pin_salt")

        // Trial keys
        val INSTALL_DATE_KEY = longPreferencesKey("install_date")

        // Firebase / Multinegocio keys (Facturación)
        val BUSINESS_ID_KEY = stringPreferencesKey("business_id")
        val POS_ID_KEY = stringPreferencesKey("pos_id")
        val POS_NOMBRE_KEY = stringPreferencesKey("pos_nombre")
        val ESTADO_NEGOCIO_KEY = stringPreferencesKey("estado_negocio")

        // Bluetooth Printer (T76)
        val PRINTER_MAC_KEY = stringPreferencesKey("printer_mac")
        val PRINTER_NAME_KEY = stringPreferencesKey("printer_name")

        // Permisos de Vendedor
        val PERMISO_VENDEDOR_EDITAR_VENTAS_KEY = booleanPreferencesKey("permiso_vendedor_editar_ventas")
        val PERMISO_VENDEDOR_EDITAR_PRODUCTOS_KEY = booleanPreferencesKey("permiso_vendedor_editar_productos")
        val PERMISO_VENDEDOR_AJUSTAR_INVENTARIO_KEY = booleanPreferencesKey("permiso_vendedor_ajustar_inventario")

        // Licenciamiento Offline (30 días)
        val DEVICE_UNIQUE_ID_KEY = stringPreferencesKey("device_unique_id")
        val LICENCIA_EXPIRACION_KEY = stringPreferencesKey("licencia_expiracion")

        // Sincronización Tasas El Toque
        val ULTIMA_SINCRONIZACION_TASAS_KEY = stringPreferencesKey("ultima_sincronizacion_tasas")
    }

    val nombreNegocio: Flow<String> = dataStore.data
        .map { it[NOMBRE_NEGOCIO_KEY] ?: "Mi Negocio" }
        .distinctUntilChanged()

    val direccion: Flow<String> = dataStore.data
        .map { it[DIRECCION_KEY] ?: "" }
        .distinctUntilChanged()

    val telefono: Flow<String> = dataStore.data
        .map { it[TELEFONO_KEY] ?: "" }
        .distinctUntilChanged()

    val moneda: Flow<Moneda> = dataStore.data
        .map { it[MONEDA_KEY]?.let { Moneda.valueOf(it) } ?: Moneda.CUP }
        .distinctUntilChanged()

    val impuesto: Flow<Double> = dataStore.data
        .map { it[IMPUESTO_KEY] ?: 0.0 }
        .distinctUntilChanged()

    val tema: Flow<String> = dataStore.data
        .map { it[TEMA_KEY] ?: "DARK" }
        .distinctUntilChanged()

    val rolActual: Flow<cu.stockcuba.app.domain.model.RolUsuario> = dataStore.data
        .map { 
            it[ROL_ACTUAL_KEY]?.let { rol -> cu.stockcuba.app.domain.model.RolUsuario.valueOf(rol) } 
                ?: cu.stockcuba.app.domain.model.RolUsuario.UNDEFINED 
        }
        .distinctUntilChanged()

    val nombreVendedor: Flow<String> = dataStore.data
        .map { it[NOMBRE_VENDEDOR_ACTUAL_KEY] ?: "" }
        .distinctUntilChanged()

    val tasaUSD: Flow<Double> = dataStore.data.map { it[TASA_USD_KEY] ?: 320.0 }.distinctUntilChanged()
    val tasaMLC: Flow<Double> = dataStore.data.map { it[TASA_MLC_KEY] ?: 300.0 }.distinctUntilChanged()
    val tasaEUR: Flow<Double> = dataStore.data.map { it[TASA_EUR_KEY] ?: 330.0 }.distinctUntilChanged()

    // PIN flows (T33)
    val pinHash: Flow<String?> = dataStore.data
        .map { it[PIN_HASH_KEY] }
        .distinctUntilChanged()

    val pinSalt: Flow<String?> = dataStore.data
        .map { it[PIN_SALT_KEY] }
        .distinctUntilChanged()

    val fechaInstalacion: Flow<Long?> = dataStore.data
        .map { it[INSTALL_DATE_KEY] }
        .distinctUntilChanged()

    val businessId: Flow<String?> = dataStore.data
        .map { it[BUSINESS_ID_KEY] }
        .distinctUntilChanged()

    val printerMac: Flow<String?> = dataStore.data
        .map { it[PRINTER_MAC_KEY] }
        .distinctUntilChanged()

    val printerName: Flow<String?> = dataStore.data
        .map { it[PRINTER_NAME_KEY] }
        .distinctUntilChanged()

    val posId: Flow<String?> = dataStore.data
        .map { it[POS_ID_KEY] }
        .distinctUntilChanged()

    val posNombre: Flow<String?> = dataStore.data
        .map { it[POS_NOMBRE_KEY] }
        .distinctUntilChanged()

    val estadoNegocio: Flow<String> = dataStore.data
        .map { it[ESTADO_NEGOCIO_KEY] ?: "ACTIVO" }
        .distinctUntilChanged()

    val isVinculado: Flow<Boolean> = dataStore.data
        .map { it[BUSINESS_ID_KEY] != null && it[POS_ID_KEY] != null }
        .distinctUntilChanged()

    // Permisos del Vendedor (Flows)
    val permisoVendedorEditarVentas: Flow<Boolean> = dataStore.data
        .map { it[PERMISO_VENDEDOR_EDITAR_VENTAS_KEY] ?: false }
        .distinctUntilChanged()

    val permisoVendedorEditarProductos: Flow<Boolean> = dataStore.data
        .map { it[PERMISO_VENDEDOR_EDITAR_PRODUCTOS_KEY] ?: false }
        .distinctUntilChanged()

    val permisoVendedorAjustarInventario: Flow<Boolean> = dataStore.data
        .map { it[PERMISO_VENDEDOR_AJUSTAR_INVENTARIO_KEY] ?: false }
        .distinctUntilChanged()

    // Licenciamiento Offline (Flows)
    val deviceUniqueId: Flow<String> = dataStore.data
        .map { prefs ->
            prefs[DEVICE_UNIQUE_ID_KEY] ?: "SC-" + java.util.UUID.randomUUID().toString().take(8).uppercase()
        }
        .distinctUntilChanged()

    val licenciaExpiracion: Flow<String> = dataStore.data
        .map { prefs ->
            prefs[LICENCIA_EXPIRACION_KEY] ?: java.time.LocalDate.now().plusDays(30)
                .format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd"))
        }
        .distinctUntilChanged()

    val ultimaSincronizacionTasas: Flow<String> = dataStore.data
        .map { prefs -> prefs[ULTIMA_SINCRONIZACION_TASAS_KEY] ?: "Nunca" }
        .distinctUntilChanged()

    suspend fun guardarNombreNegocio(nombre: String): Result<Unit> = guardarDato(NOMBRE_NEGOCIO_KEY, nombre)
    suspend fun guardarDireccion(direccion: String): Result<Unit> = guardarDato(DIRECCION_KEY, direccion)
    suspend fun guardarTelefono(telefono: String): Result<Unit> = guardarDato(TELEFONO_KEY, telefono)
    suspend fun guardarMoneda(moneda: Moneda): Result<Unit> = guardarDato(MONEDA_KEY, moneda.name)
    suspend fun guardarImpuesto(impuesto: Double): Result<Unit> = guardarDato(IMPUESTO_KEY, impuesto)
    suspend fun guardarTema(tema: String): Result<Unit> = guardarDato(TEMA_KEY, tema)

    suspend fun guardarRolActual(rol: cu.stockcuba.app.domain.model.RolUsuario): Result<Unit> = guardarDato(ROL_ACTUAL_KEY, rol.name)
    suspend fun guardarNombreVendedor(nombre: String): Result<Unit> = guardarDato(NOMBRE_VENDEDOR_ACTUAL_KEY, nombre)
    
    suspend fun guardarTasaUSD(tasa: Double): Result<Unit> = guardarDato(TASA_USD_KEY, tasa)
    suspend fun guardarTasaMLC(tasa: Double): Result<Unit> = guardarDato(TASA_MLC_KEY, tasa)
    suspend fun guardarTasaEUR(tasa: Double): Result<Unit> = guardarDato(TASA_EUR_KEY, tasa)

    // Permisos del Vendedor (Setters)
    suspend fun guardarPermisoVendedorEditarVentas(permitido: Boolean): Result<Unit> = guardarDato(PERMISO_VENDEDOR_EDITAR_VENTAS_KEY, permitido)
    suspend fun guardarPermisoVendedorEditarProductos(permitido: Boolean): Result<Unit> = guardarDato(PERMISO_VENDEDOR_EDITAR_PRODUCTOS_KEY, permitido)
    suspend fun guardarPermisoVendedorAjustarInventario(permitido: Boolean): Result<Unit> = guardarDato(PERMISO_VENDEDOR_AJUSTAR_INVENTARIO_KEY, permitido)

    suspend fun guardarEstadoNegocio(estado: String): Result<Unit> = guardarDato(ESTADO_NEGOCIO_KEY, estado)

    suspend fun guardarLicenciaExpiracion(fechaYyyyMmDd: String): Result<Unit> = guardarDato(LICENCIA_EXPIRACION_KEY, fechaYyyyMmDd)

    suspend fun getOrGenerateDeviceUniqueId(): String {
        val prefs = dataStore.data.first()
        var id = prefs[DEVICE_UNIQUE_ID_KEY]
        if (id.isNullOrBlank()) {
            id = "SC-" + java.util.UUID.randomUUID().toString().take(8).uppercase()
            guardarDato(DEVICE_UNIQUE_ID_KEY, id)
        }
        return id
    }

    suspend fun guardarUltimaSincronizacionTasas(fechaHora: String): Result<Unit> =
        guardarDato(ULTIMA_SINCRONIZACION_TASAS_KEY, fechaHora)

    suspend fun guardarImpresora(mac: String, nombre: String): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[PRINTER_MAC_KEY] = mac
                preferences[PRINTER_NAME_KEY] = nombre
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(DomainError.DatabaseError(e))
        }
    }

    suspend fun desvincularImpresora(): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences.remove(PRINTER_MAC_KEY)
                preferences.remove(PRINTER_NAME_KEY)
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(DomainError.DatabaseError(e))
        }
    }

    // PIN setters (T33)
    suspend fun guardarPinHash(hash: String): Result<Unit> = guardarDato(PIN_HASH_KEY, hash)
    suspend fun guardarPinSalt(salt: String): Result<Unit> = guardarDato(PIN_SALT_KEY, salt)

    suspend fun guardarFechaInstalacion(fecha: Long): Result<Unit> = guardarDato(INSTALL_DATE_KEY, fecha)

    suspend fun guardarVinculacion(businessId: String, posId: String, posNombre: String): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[BUSINESS_ID_KEY] = businessId
                preferences[POS_ID_KEY] = posId
                preferences[POS_NOMBRE_KEY] = posNombre
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(DomainError.DatabaseError(e))
        }
    }

    suspend fun desvincular(): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences.remove(BUSINESS_ID_KEY)
                preferences.remove(POS_ID_KEY)
                preferences.remove(POS_NOMBRE_KEY)
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(DomainError.DatabaseError(e))
        }
    }

    suspend fun eliminarPin(): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences.remove(PIN_HASH_KEY)
                preferences.remove(PIN_SALT_KEY)
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(DomainError.DatabaseError(e))
        }
    }

    private suspend fun <T> guardarDato(key: Preferences.Key<T>, value: T): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                preferences[key] = value
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(DomainError.DatabaseError(e))
        }
    }

    /**
     * Clears all DataStore keys except the provided preserved keys.
     * Used for reset functionality (T26).
     * Preserves: TEMA_KEY, PIN_HASH_KEY, PIN_SALT_KEY by default.
     */
    suspend fun clearAll(exceptKeys: Set<Preferences.Key<*>> = setOf(
        TEMA_KEY, PIN_HASH_KEY, PIN_SALT_KEY
    )): Result<Unit> {
        return try {
            dataStore.edit { preferences ->
                // Properly access all keys in MutablePreferences (T59)
                val allKeys = preferences.asMap().keys.toList()
                for (key in allKeys) {
                    if (key !in exceptKeys) {
                        preferences.remove(key)
                    }
                }
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(DomainError.DatabaseError(e))
        }
    }
}
