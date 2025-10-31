package com.example.procesospmbook.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateMapOf

enum class DropTargetStatus { NEUTRAL, CORRECT, INCORRECT }

class DragAndDropState {
    var isDragging by mutableStateOf(false)
    var dragPosition by mutableStateOf(Offset.Zero)
    var draggedItem by mutableStateOf<ProcessItem?>(null)
    var dropTarget by mutableStateOf<ProcessGroup?>(null)
    // Mapa para almacenar los bounds en root de cada DropTarget
    val boundsByGroup: MutableMap<ProcessGroup, androidx.compose.ui.geometry.Rect> =
        mutableStateMapOf()
}

@Composable
fun rememberDragAndDropState() = remember { DragAndDropState() }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen() {
    val processes = remember { mutableStateOf(getProcessesForStage1()) }
    var score by remember { mutableIntStateOf(0) }
    val completedProcesses = remember { mutableStateOf<Set<Int>>(emptySet()) }
    // Registra errores históricos: si un proceso fue colocado mal alguna vez se queda registrado
    val everIncorrectProcesses = remember { mutableStateOf<Set<Int>>(emptySet()) }
    val allProcessesCompleted =
        processes.value.isNotEmpty() && completedProcesses.value.size == processes.value.size

    val dragAndDropState = rememberDragAndDropState()

    // ✅ Contenedor principal (nuevo fondo)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B1020)) // fondo oscuro agradable para legibilidad
    ) {

        // Definimos una tipografía local más agradable (usa Sans-Serif del sistema)
        val customTypography = MaterialTheme.typography.copy(
            titleLarge = MaterialTheme.typography.titleLarge.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold, fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif),
            headlineSmall = MaterialTheme.typography.headlineSmall.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif),
            bodyLarge = MaterialTheme.typography.bodyLarge.copy(fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif)
        )

        MaterialTheme(
            colorScheme = MaterialTheme.colorScheme,
            typography = customTypography
        ) {
            // ✅ Toda la estructura visual principal
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = { Text("PM360 - Grupos de PMBOK", style = MaterialTheme.typography.titleLarge) },
                        actions = {
                            Text(
                                text = "Score: $score",
                                modifier = Modifier.padding(end = 16.dp),
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                    )
                }
            ) { paddingValues ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(8.dp)
                ) {
                    val groups = ProcessGroup.values()

                    // Hacemos que la zona de grupos ocupe la parte superior y empuje el tray hacia abajo
                    Column(Modifier.weight(1f)) {
                        DropTargetRow(
                            modifier = Modifier.weight(1f),
                            groups = groups.sliceArray(0..1),
                            state = dragAndDropState
                        ) { isCorrect ->
                            dragAndDropState.draggedItem?.let { item ->
                                if (isCorrect) {
                                    score++
                                    completedProcesses.value = completedProcesses.value + item.id
                                    // notamos que fue corregido, pero mantenemos el histórico de errores
                                } else {
                                    // marcar como incorrecto (histórico)
                                    everIncorrectProcesses.value = everIncorrectProcesses.value + item.id
                                }
                            }
                        }
                        DropTargetRow(
                            modifier = Modifier.weight(1f),
                            groups = groups.sliceArray(2..3),
                            state = dragAndDropState
                        ) { isCorrect ->
                            dragAndDropState.draggedItem?.let { item ->
                                if (isCorrect) {
                                    score++
                                    completedProcesses.value = completedProcesses.value + item.id
                                } else {
                                    everIncorrectProcesses.value = everIncorrectProcesses.value + item.id
                                }
                            }
                        }
                        DropTargetRow(
                            modifier = Modifier.weight(1f),
                            groups = groups.sliceArray(4..4),
                            state = dragAndDropState
                        ) { isCorrect ->
                            dragAndDropState.draggedItem?.let { item ->
                                if (isCorrect) {
                                    score++
                                    completedProcesses.value = completedProcesses.value + item.id
                                } else {
                                    everIncorrectProcesses.value = everIncorrectProcesses.value + item.id
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    // Tray con procesos: más grande, más redondeado y anclado abajo
                    ProcessTray(
                        processes = processes.value.filter { it.id !in completedProcesses.value },
                        state = dragAndDropState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        trayColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            // ✅ El item que se está arrastrando
            DraggableItem(dragAndDropState)

            // ✅ Pantalla de retroalimentación al terminar
            AnimatedVisibility(
                visible = allProcessesCompleted,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut() + slideOutVertically()
            ) {
                CongratulationsScreen(
                    completed = completedProcesses.value,
                    incorrect = everIncorrectProcesses.value,
                    allProcesses = processes.value
                ) {
                    completedProcesses.value = emptySet()
                    everIncorrectProcesses.value = emptySet()
                    score = 0
                }
            }
        }
    }
}

// --- FUNCIONES AUXILIARES ---

@Composable
fun ColumnScope.DropTargetRow(
    modifier: Modifier = Modifier,
    groups: Array<ProcessGroup>,
    state: DragAndDropState,
    onDrop: (Boolean) -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (groups.size == 1) {
            // Si solo hay una cajita en la fila, la centramos y le damos la mitad del ancho
            DropTarget(Modifier.fillMaxWidth(0.5f), group = groups[0], state = state, onDrop = onDrop)
        } else {
            groups.forEach { group ->
                DropTarget(Modifier.weight(1f), group = group, state = state, onDrop = onDrop)
            }
        }
    }
}

@Composable
fun RowScope.DropTarget(
    modifier: Modifier = Modifier,
    group: ProcessGroup,
    state: DragAndDropState,
    onDrop: (Boolean) -> Unit
) {
    var targetStatus by remember { mutableStateOf(DropTargetStatus.NEUTRAL) }
    val elevation by animateDpAsState(
        if (state.dropTarget == group) 12.dp else 4.dp,
        label = "elevation"
    )
    val scale by animateFloatAsState(
        if (state.dropTarget == group) 1.05f else 1f,
        label = "scale"
    )
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val shakeController = remember { Animatable(0f) }

    fun triggerShake() = scope.launch {
        shakeController.animateTo(15f, tween(50))
        shakeController.animateTo(-15f, tween(50))
        shakeController.animateTo(0f, tween(50))
    }

    LaunchedEffect(targetStatus) {
        if (targetStatus != DropTargetStatus.NEUTRAL) {
            delay(800)
            targetStatus = DropTargetStatus.NEUTRAL
        }
    }

    val color by animateColorAsState(
        targetValue = when (targetStatus) {
            DropTargetStatus.CORRECT -> Color(0xFF4CAF50).copy(alpha = 0.6f)
            DropTargetStatus.INCORRECT -> Color(0xFFF44336).copy(alpha = 0.6f)
            else -> if (state.dropTarget == group)
                group.color.copy(alpha = 0.95f)
            else
                group.color.copy(alpha = 0.6f)
        },
        label = "color_animation"
    )

    // Usamos un Box como contenedor principal para desacoplar los scopes
    Box(
        modifier = modifier
            .padding(8.dp)
            .fillMaxHeight()
            .graphicsLayer { rotationZ = shakeController.value }
            .scale(scale)
            .onGloballyPositioned { coordinates ->
                val bounds = coordinates.boundsInRoot()
                // siempre actualizamos los bounds para este grupo
                state.boundsByGroup[group] = bounds

                // si se está arrastrando, actualizamos el dropTarget en vivo para dar feedback
                if (state.isDragging) {
                    state.dropTarget = if (bounds.contains(state.dragPosition)) group
                    else if (state.dropTarget == group) null
                    else state.dropTarget
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // El Card ahora solo es el fondo visual con mejor diseño
        Card(
            modifier = Modifier
                .fillMaxSize(),
            elevation = CardDefaults.cardElevation(defaultElevation = elevation),
            colors = CardDefaults.cardColors(containerColor = color),
            shape = RoundedCornerShape(16.dp)
        ) {
            // Contenido: título centrado arriba y icono centrado abajo (ambos centrados)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Texto en la parte superior, centrado
                Text(
                    text = group.title,
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                    textAlign = TextAlign.Center,
                    color = Color.White,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )

                Spacer(Modifier.height(6.dp))

                // Icono centrado abajo — ocupa gran parte de la altura (~80-85%)
                if (group.iconRes != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.8f),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = group.iconRes),
                            contentDescription = null,
                            modifier = Modifier
                                .fillMaxHeight(0.85f)
                                .aspectRatio(1f)
                        )
                    }
                }
            }
        }

        // AnimatedVisibility está ahora fuera del scope del Card, directamente en el Box
        // Usamos androidx.compose.animation.AnimatedVisibility explícitamente
        androidx.compose.animation.AnimatedVisibility(
            visible = targetStatus != DropTargetStatus.NEUTRAL,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val feedbackText =
                if (targetStatus == DropTargetStatus.CORRECT) "¡Correcto!" else "Intenta otra vez"
            Text(feedbackText, fontSize = 20.sp, color = Color.White)
        }

        if (!state.isDragging && state.dropTarget == group && state.draggedItem != null) {
            val isCorrect = state.draggedItem!!.correctGroup == group
            targetStatus =
                if (isCorrect) DropTargetStatus.CORRECT else DropTargetStatus.INCORRECT
            if (!isCorrect) triggerShake()
            haptics.performHapticFeedback(
                if (isCorrect) HapticFeedbackType.LongPress
                else HapticFeedbackType.TextHandleMove
            )
            onDrop(isCorrect)
            state.dropTarget = null
            state.draggedItem = null
        }
    }
}

@Composable
fun ProcessTray(
    processes: List<ProcessItem>,
    state: DragAndDropState,
    modifier: Modifier = Modifier,
    trayColor: Color = Color(0xFF111827)
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        colors = CardDefaults.cardColors(containerColor = trayColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                "Arrastra un Proceso",
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp),
                color = Color.White
            )
            Spacer(Modifier.height(8.dp))
            if (processes.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(processes, key = { it.id }) { process ->
                        DraggableProcessCard(process = process, state = state)
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No hay procesos", color = Color.LightGray)
                }
            }
        }
    }
}

@Composable
fun DraggableProcessCard(process: ProcessItem, state: DragAndDropState) {
    var isBeingDragged by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(if (isBeingDragged) 0.0f else 1f, label = "alpha")
    var startingPosition by remember { mutableStateOf(Offset.Zero) }

    Card(
        modifier = Modifier
            .width(200.dp)
            .height(120.dp)
            .alpha(alpha)
            .onGloballyPositioned {
                if (!isBeingDragged) {
                    startingPosition = it.localToRoot(Offset.Zero)
                }
            }
            .pointerInput(process) {
                detectDragGestures(
                    onDragStart = { offset ->
                        isBeingDragged = true
                        state.isDragging = true
                        state.draggedItem = process
                        state.dragPosition = startingPosition + offset
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        state.dragPosition += dragAmount
                        // actualizar el dropTarget dinámicamente según los bounds conocidos
                        val hovered = state.boundsByGroup.entries.find { it.value.contains(state.dragPosition) }?.key
                        state.dropTarget = hovered
                    },
                    onDragEnd = {
                        // determinar objetivo final antes de marcar que terminó el arrastre
                        val dropGroup = state.boundsByGroup.entries.find { it.value.contains(state.dragPosition) }?.key
                        if (dropGroup != null) {
                            state.dropTarget = dropGroup
                        }

                        isBeingDragged = false
                        state.isDragging = false
                    }
                )
            },
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        // Diseño de la tarjeta draggable: texto a la izquierda, icono/placeholder a la derecha
        Row(modifier = Modifier.fillMaxSize().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = process.name,
                    modifier = Modifier.padding(start = 8.dp, end = 8.dp),
                    textAlign = TextAlign.Start,
                    color = Color.White,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun DraggableItem(state: DragAndDropState) {
    state.draggedItem?.let { item ->
        val scale by animateFloatAsState(if (state.isDragging) 1.1f else 1f, label = "scale")
        val bgColor = item.correctGroup.color.copy(alpha = 0.95f)
        val textColor = if (bgColor.luminance() > 0.5f) Color.Black else Color.White

        val elevationPx = with(LocalDensity.current) { 12.dp.toPx() }
        Card(
            modifier = Modifier
                .zIndex(1f)
                .graphicsLayer {
                    translationX = state.dragPosition.x
                    translationY = state.dragPosition.y
                    scaleX = scale
                    scaleY = scale
                    shadowElevation = elevationPx
                },
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
            colors = CardDefaults.cardColors(containerColor = bgColor)
        ) {
            Box(modifier = Modifier.size(200.dp, 120.dp), contentAlignment = Alignment.Center) {
                Text(text = item.name, modifier = Modifier.padding(16.dp), textAlign = TextAlign.Center, color = textColor)
            }
        }
    }
}

@Composable
fun CongratulationsScreen(
    completed: Set<Int>,
    incorrect: Set<Int>,
    allProcesses: List<ProcessItem>,
    onPlayAgain: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f))
            .zIndex(2f),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("¡Felicidades!", fontSize = 48.sp, color = Color.White)
            Spacer(Modifier.height(8.dp))
            Text(
                "Has completado todos los procesos.",
                fontSize = 20.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Text("Aciertos: ${completed.size}   Errores (históricos): ${incorrect.size}", color = Color.White)
            Spacer(Modifier.height(12.dp))

            if (incorrect.isEmpty()) {
                Text("¡Perfecto! No hubo errores.", color = Color.Green.copy(alpha = 0.9f))
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Revisa los siguientes procesos:", color = Color.White)
                    Spacer(Modifier.height(8.dp))
                    val lookup = allProcesses.associateBy { it.id }
                    incorrect.forEach { id ->
                        val name = lookup[id]?.name ?: "Proceso #$id"
                        Text("• $name", color = Color(0xFFFFCDD2))
                    }
                    Spacer(Modifier.height(8.dp))

                    // Analizar por grupo y dar una sugerencia concreta
                    val groupCounts: Map<ProcessGroup, Int> =
                        incorrect.mapNotNull { lookup[it]?.correctGroup }
                            .groupingBy { it }
                            .eachCount()

                    val worstGroup = groupCounts.maxByOrNull { it.value }?.key
                    if (worstGroup != null) {
                        Spacer(Modifier.height(8.dp))
                        Text("Áreas a mejorar: ${worstGroup.title}", color = Color(0xFFFFEE58))
                        val tip = when (worstGroup) {
                            ProcessGroup.INICIO -> "Repasa qué inicia el proyecto: Acta de Constitución, identificación de interesados y objetivos. Pista: piensa quién autoriza el proyecto."
                            ProcessGroup.PLANIFICACION -> "Enfócate en alcance, cronograma y costos. Pista: muchos errores vienen de confundir 'definir' vs 'planificar'."
                            ProcessGroup.EJECUCION -> "Revisa cómo se gestionan recursos y comunicaciones en la práctica. Pista: la ejecución es donde se entrega el trabajo."
                            ProcessGroup.MONITOREO -> "Estudia control integrado de cambios y seguimiento del desempeño. Pista: monitoreo detecta variaciones respecto al plan."
                            ProcessGroup.CIERRE -> "Repasa actividades de cierre y lecciones aprendidas. Pista: cierre valida aceptación y documentación final."
                        }
                        Text(tip, color = Color.White, fontSize = 14.sp, modifier = Modifier.padding(8.dp), textAlign = TextAlign.Center)
                    } else {
                        Text(
                            "Consejo: repasa la planificación y el propósito de cada grupo de procesos.",
                            color = Color.White,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Button(onClick = onPlayAgain) {
                Text("Jugar de Nuevo")
            }
        }
    }
}