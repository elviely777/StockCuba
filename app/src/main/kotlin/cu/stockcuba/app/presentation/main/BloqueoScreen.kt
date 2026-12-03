package cu.stockcuba.app.presentation.main

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

@Composable
fun BloqueoScreen(
    deviceId: String = "SC-xxxx",
    mensaje: String = "Licencia Vencida o Suspendida",
    detalle: String = "El acceso a las funciones operativas ha sido suspendido temporalmente. Para renovar su licencia de 30 días, proporcione su ID de Dispositivo al administrador.",
    contacto: String = "+53 5xxxxxxx",
    onActivarLicencia: suspend (String) -> cu.stockcuba.app.domain.model.Result<Unit> = { cu.stockcuba.app.domain.model.Result.Success(Unit) },
    onExportarReporteMensual: () -> Unit = {}
) {
    var codigoInput by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf<String?>(null) }
    var mensajeExito by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.errorContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.error
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = mensaje,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = detalle,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            
            Spacer(modifier = Modifier.height(20.dp))

            // Card con ID de Dispositivo
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "ID DE SU DISPOSITIVO",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = deviceId,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Input para Código de Activación
            OutlinedTextField(
                value = codigoInput,
                onValueChange = { codigoInput = it; mensajeError = null; mensajeExito = null },
                label = { Text("Código de Activación (30 Días)") },
                placeholder = { Text("AAAAMMDD-XXXXXX") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (mensajeError != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = mensajeError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (mensajeExito != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = mensajeExito!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (codigoInput.isBlank()) {
                        mensajeError = "Ingrese un código válido"
                        return@Button
                    }
                    isLoading = true
                    scope.launch {
                        val result = onActivarLicencia(codigoInput.trim())
                        isLoading = false
                        when (result) {
                            is cu.stockcuba.app.domain.model.Result.Success -> {
                                mensajeExito = "¡Licencia activada con éxito por 30 días!"
                            }
                            is cu.stockcuba.app.domain.model.Result.Failure -> {
                                val err = result.error
                                mensajeError = when (err) {
                                    is cu.stockcuba.app.domain.model.DomainError.NetworkError -> err.cause?.message ?: "Error de activación"
                                    is cu.stockcuba.app.domain.model.DomainError.DatabaseError -> err.cause?.message ?: "Error de base de datos"
                                    else -> "Código incorrecto o expirado"
                                }
                            }
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Activar Licencia Offline")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Botón de acceso prioritario para Exportar Reporte Mensual (para calcular el 3%)
            OutlinedButton(
                onClick = onExportarReporteMensual,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(imageVector = Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Exportar Reporte Mensual (Cálculo 3%)")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.error
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SOPORTE Y PAGOS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onError
                    )
                    Text(
                        text = contacto,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onError
                    )
                }
            }
        }
    }
}
