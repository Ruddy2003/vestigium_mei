package io.github.ruddy2003.vestigium.data

import kotlinx.serialization.Serializable

// Se guarda en la configuración (Config.zonas, en data/Modelo.kt): mismo paquete y mismo nombre, así el JSON no cambia. Está
// en :base desde la fase 2 de los módulos (dic 2026) porque la usa data/Fechas.kt.

/** Desde [desde] (ISO) el teléfono estuvo en la zona [zona] («America/Mexico_City», o un desfase fijo como «-05:00»). */
@Serializable
data class CambioZona(val desde: String, val zona: String)
