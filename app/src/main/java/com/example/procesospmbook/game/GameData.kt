package com.example.procesospmbook.game

// Enum para los Grupos de Procesos
enum class ProcessGroup(val title: String) {
    INICIO("Inicio"),
    PLANIFICACION("Planificación"),
    EJECUCION("Ejecución"),
    MONITOREO("Monitoreo y Control"),
    CIERRE("Cierre")
}

// Data class para un proceso individual
data class ProcessItem(
    val id: Int,
    val name: String,
    val correctGroup: ProcessGroup
)

// Datos de ejemplo para la primera etapa del juego
fun getProcessesForStage1(): List<ProcessItem> {
    return listOf(
        ProcessItem(1, "Desarrollar el Acta de Constitución del Proyecto", ProcessGroup.INICIO),
        ProcessItem(2, "Identificar a los Interesados", ProcessGroup.INICIO),
        ProcessItem(3, "Desarrollar el Plan para la Dirección del Proyecto", ProcessGroup.PLANIFICACION),
        ProcessItem(4, "Planificar la Gestión del Alcance", ProcessGroup.PLANIFICACION),
        ProcessItem(5, "Recopilar Requisitos", ProcessGroup.PLANIFICACION),
        ProcessItem(6, "Definir el Alcance", ProcessGroup.PLANIFICACION),
        ProcessItem(7, "Dirigir y Gestionar el Trabajo del Proyecto", ProcessGroup.EJECUCION),
        ProcessItem(8, "Gestionar el Conocimiento del Proyecto", ProcessGroup.EJECUCION),
        ProcessItem(9, "Monitorear y Controlar el Trabajo del Proyecto", ProcessGroup.MONITOREO),
        ProcessItem(10, "Realizar el Control Integrado de Cambios", ProcessGroup.MONITOREO),
        ProcessItem(11, "Cerrar el Proyecto o Fase", ProcessGroup.CIERRE)
        // Puedes agregar más procesos aquí
    ).shuffled() // Los desordenamos para que cada partida sea diferente
}
