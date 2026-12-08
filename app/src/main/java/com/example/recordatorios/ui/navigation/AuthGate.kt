package com.example.recordatorios.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.recordatorios.ui.screens.PantallaAutenticacion
import com.example.recordatorios.ui.viewmodel.AutenticacionViewModel
import com.example.recordatorios.ui.viewmodel.RecordatoriosViewModel

@Composable
fun AuthGate(
    recordatoriosViewModel: RecordatoriosViewModel,
    autenticacionViewModel: AutenticacionViewModel = viewModel()
) {
    val estado by autenticacionViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(estado.sesionActiva) {
        if (estado.sesionActiva) {
            recordatoriosViewModel.recargar()
            recordatoriosViewModel.sincronizarRecordatorios(forzar = false)
        } else {
            recordatoriosViewModel.limpiarEstadoDeSesion()
        }
    }

    when {
        !estado.sesionVerificada -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        estado.sesionActiva -> {
            AppNavHost(
                viewModel = recordatoriosViewModel,
                onCerrarSesion = {
                    recordatoriosViewModel.limpiarEstadoDeSesion()
                    autenticacionViewModel.cerrarSesion()
                }
            )
        }

        else -> {
            PantallaAutenticacion(
                estado = estado,
                onEmailChange = autenticacionViewModel::cambiarEmail,
                onClaveChange = autenticacionViewModel::cambiarClave,
                onAutenticar = autenticacionViewModel::autenticar,
                onCambiarModo = autenticacionViewModel::cambiarModo
            )
        }
    }
}