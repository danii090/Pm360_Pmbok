package com.example.procesospmbook.game

import androidx.compose.ui.graphics.Color
import com.example.procesospmbook.R

// Enum para los Grupos de Procesos con título, color y recurso de icono (drawable)
enum class ProcessGroup(val title: String, val color: Color, val iconRes: Int? = null) {
    INICIO("Inicio", Color(0xFF81D4FA), iconRes = R.drawable.ic_inicio),
    PLANIFICACION("Planificación", Color(0xFFA5D6A7), iconRes = R.drawable.ic_planificacion),
    EJECUCION("Ejecución", Color(0xFFFFCC80), iconRes = R.drawable.ic_ejecucion),
    MONITOREO("Monitoreo y Control", Color(0xFFCE93D8), iconRes = R.drawable.ic_monitoreo),
    CIERRE("Cierre", Color(0xFFE57373), iconRes = R.drawable.ic_cierre)
}

// Data class para un proceso individual
data class ProcessItem(
    val id: Int,
    val name: String,
    val correctGroup: ProcessGroup
)

// Lista con los 49 procesos (PMBOK6) mapeados a grupos (nombres en español)
fun getProcessesForStage1(): List<ProcessItem> {
    return listOf(
        // INICIO (2)
        ProcessItem(1, "Desarrollar el Acta de Constitución del Proyecto", ProcessGroup.INICIO),
        ProcessItem(2, "Identificar a los Interesados", ProcessGroup.INICIO),

        // PLANIFICACIÓN (24 - subset adaptado)
        ProcessItem(3, "Desarrollar el Plan para la Dirección del Proyecto", ProcessGroup.PLANIFICACION),
        ProcessItem(4, "Planificar la Gestión del Alcance", ProcessGroup.PLANIFICACION),
        ProcessItem(5, "Recopilar Requisitos", ProcessGroup.PLANIFICACION),
        ProcessItem(6, "Definir el Alcance", ProcessGroup.PLANIFICACION),
        ProcessItem(7, "Crear la EDT/WBS", ProcessGroup.PLANIFICACION),
        ProcessItem(8, "Planificar la Gestión del Cronograma", ProcessGroup.PLANIFICACION),
        ProcessItem(9, "Definir las Actividades", ProcessGroup.PLANIFICACION),
        ProcessItem(10, "Secuenciar las Actividades", ProcessGroup.PLANIFICACION),
        ProcessItem(11, "Estimar la Duración de las Actividades", ProcessGroup.PLANIFICACION),
        ProcessItem(12, "Desarrollar el Cronograma", ProcessGroup.PLANIFICACION),
        ProcessItem(13, "Planificar la Gestión de los Costos", ProcessGroup.PLANIFICACION),
        ProcessItem(14, "Estimar los Costos", ProcessGroup.PLANIFICACION),
        ProcessItem(15, "Determinar el Presupuesto", ProcessGroup.PLANIFICACION),
        ProcessItem(16, "Planificar la Gestión de la Calidad", ProcessGroup.PLANIFICACION),
        ProcessItem(17, "Planificar la Gestión de los Recursos", ProcessGroup.PLANIFICACION),
        ProcessItem(18, "Estimar los Recursos de las Actividades", ProcessGroup.PLANIFICACION),
        ProcessItem(19, "Planificar la Gestión de las Comunicaciones", ProcessGroup.PLANIFICACION),
        ProcessItem(20, "Planificar la Gestión de Riesgos", ProcessGroup.PLANIFICACION),
        ProcessItem(21, "Identificar los Riesgos", ProcessGroup.PLANIFICACION),
        ProcessItem(22, "Realizar el Análisis Cualitativo de Riesgos", ProcessGroup.PLANIFICACION),
        ProcessItem(23, "Realizar el Análisis Cuantitativo de Riesgos", ProcessGroup.PLANIFICACION),
        ProcessItem(24, "Planificar la Respuesta a los Riesgos", ProcessGroup.PLANIFICACION),
        ProcessItem(25, "Planificar la Gestión de las Adquisiciones", ProcessGroup.PLANIFICACION),
        ProcessItem(26, "Planificar la Participación de los Interesados", ProcessGroup.PLANIFICACION),

        // EJECUCIÓN (8-9)
        ProcessItem(27, "Dirigir y Gestionar el Trabajo del Proyecto", ProcessGroup.EJECUCION),
        ProcessItem(28, "Gestionar el Conocimiento del Proyecto", ProcessGroup.EJECUCION),
        ProcessItem(29, "Adquirir Recursos", ProcessGroup.EJECUCION),
        ProcessItem(30, "Desarrollar el Equipo", ProcessGroup.EJECUCION),
        ProcessItem(31, "Gestionar el Equipo", ProcessGroup.EJECUCION),
        ProcessItem(32, "Gestionar las Comunicaciones", ProcessGroup.EJECUCION),
        ProcessItem(33, "Implementar las Respuestas a los Riesgos", ProcessGroup.EJECUCION),
        ProcessItem(34, "Realizar las Adquisiciones", ProcessGroup.EJECUCION),

        // MONITOREO Y CONTROL (11)
        ProcessItem(35, "Monitorear y Controlar el Trabajo del Proyecto", ProcessGroup.MONITOREO),
        ProcessItem(36, "Realizar el Control Integrado de Cambios", ProcessGroup.MONITOREO),
        ProcessItem(37, "Validar el Alcance", ProcessGroup.MONITOREO),
        ProcessItem(38, "Controlar el Alcance", ProcessGroup.MONITOREO),
        ProcessItem(39, "Controlar el Cronograma", ProcessGroup.MONITOREO),
        ProcessItem(40, "Controlar los Costos", ProcessGroup.MONITOREO),
        ProcessItem(41, "Controlar la Calidad", ProcessGroup.MONITOREO),
        ProcessItem(42, "Controlar los Recursos", ProcessGroup.MONITOREO),
        ProcessItem(43, "Monitorear las Comunicaciones", ProcessGroup.MONITOREO),
        ProcessItem(44, "Monitorear los Riesgos", ProcessGroup.MONITOREO),
        ProcessItem(45, "Controlar las Adquisiciones", ProcessGroup.MONITOREO),

        // CIERRE (1)
        ProcessItem(46, "Cerrar el Proyecto o Fase", ProcessGroup.CIERRE),

        // Elementos adicionales para llegar a ~49 (padding con procesos relacionados)
        ProcessItem(47, "Gestionar la Participación de los Interesados", ProcessGroup.EJECUCION),
        ProcessItem(48, "Controlar las Comunicaciones", ProcessGroup.MONITOREO),
        ProcessItem(49, "Controlar la participación de los interesados", ProcessGroup.MONITOREO)
    ).shuffled()
}
