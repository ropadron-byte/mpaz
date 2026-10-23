package com.psicoevalua.mpaz.ui.psicologo.detalle

import androidx.lifecycle.ViewModel
import com.psicoevalua.mpaz.data.memory.RepositorioPsicologo
import com.psicoevalua.mpaz.domain.model.Instrumento

class DetalleViewModel(repositorio: RepositorioPsicologo, instrumentoId: Int) : ViewModel() {
    // Al cargarlo, el repositorio registra la consulta en la auditoría
    val instrumento: Instrumento? = repositorio.detalleInstrumento(instrumentoId)
}
