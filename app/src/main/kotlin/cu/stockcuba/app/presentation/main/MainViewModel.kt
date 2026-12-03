package cu.stockcuba.app.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cu.stockcuba.app.data.security.OfflineLicensing
import cu.stockcuba.app.domain.repository.BusinessRepository
import cu.stockcuba.app.presentation.ajustes.AjustesDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val businessRepository: BusinessRepository,
    private val ajustesDataStore: AjustesDataStore
) : ViewModel() {

    init {
        // Verificar el estado del negocio en Supabase al iniciar la app
        viewModelScope.launch {
            businessRepository.verificarEstadoRemoto()
            // Asegurar que exista un ID de dispositivo único
            ajustesDataStore.getOrGenerateDeviceUniqueId()
        }
    }

    val isVinculado: StateFlow<Boolean> = businessRepository.isVinculado
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = false
        )

    val estadoNegocio: StateFlow<String> = businessRepository.estadoNegocio
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "ACTIVO"
        )

    val deviceUniqueId: StateFlow<String> = ajustesDataStore.deviceUniqueId
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = "SC-LOADING"
        )

    val licenciaValida: StateFlow<Boolean> = ajustesDataStore.licenciaExpiracion
        .map { fechaStr ->
            OfflineLicensing.isLicenciaVigente(fechaStr)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = true
        )

    suspend fun activarLicenciaOffline(codigo: String): cu.stockcuba.app.domain.model.Result<Unit> {
        return try {
            val deviceId = ajustesDataStore.getOrGenerateDeviceUniqueId()
            val resultado = OfflineLicensing.validarCodigo(deviceId, codigo)
            if (resultado.isSuccess) {
                val nuevaFecha = resultado.getOrThrow()
                val res = ajustesDataStore.guardarLicenciaExpiracion(nuevaFecha)
                if (res is cu.stockcuba.app.domain.model.Result.Success) {
                    cu.stockcuba.app.domain.model.Result.Success(Unit)
                } else {
                    cu.stockcuba.app.domain.model.Result.Failure(cu.stockcuba.app.domain.model.DomainError.DatabaseError(Exception("Error guardando fecha de licencia")))
                }
            } else {
                val err = resultado.exceptionOrNull() ?: Exception("Código inválido")
                cu.stockcuba.app.domain.model.Result.Failure(cu.stockcuba.app.domain.model.DomainError.NetworkError(err))
            }
        } catch (e: Throwable) {
            cu.stockcuba.app.domain.model.Result.Failure(cu.stockcuba.app.domain.model.DomainError.NetworkError(e))
        }
    }
}
