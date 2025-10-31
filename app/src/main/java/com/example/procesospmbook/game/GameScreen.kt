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
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.mutableStateMapOf
import kotlin.math.roundToInt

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
    val allProcessesCompleted =
        processes.value.isNotEmpty() && completedProcesses.value.size == processes.value.size

    val dragAndDropState = rememberDragAndDropState()

    // ✅ Contenedor principal
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
    ) {

        // ✅ Toda la estructura visual principal
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("PMBOK Game - Fase 1") },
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
                val groups = ProcessGroup.entries.toTypedArray()

                Column(Modifier.fillMaxHeight(0.6f)) {
                    DropTargetRow(
                        Modifier.weight(1f),
                        groups.sliceArray(0..1),
                        dragAndDropState
                    ) { isCorrect ->
                        if (isCorrect) score++
                        dragAndDropState.draggedItem?.let { completedProcesses.value += it.id }
                    }
                    DropTargetRow(
                        Modifier.weight(1f),
                        groups.sliceArray(2..3),
                        dragAndDropState
                    ) { isCorrect ->
                        if (isCorrect) score++
                        dragAndDropState.draggedItem?.let { completedProcesses.value += it.id }
                    }
                    DropTargetRow(
                        Modifier.weight(1f),
                        groups.sliceArray(4..4),
                        dragAndDropState
                    ) { isCorrect ->
                        if (isCorrect) score++
                        dragAndDropState.draggedItem?.let { completedProcesses.value += it.id }
                    }
                }

                Spacer(Modifier.height(16.dp))

                ProcessTray(
                    processes.value.filter { it.id !in completedProcesses.value },
                    dragAndDropState
                )
            }
        }

        // ✅ El item que se está arrastrando
        DraggableItem(dragAndDropState)

        // ✅ Pantalla de retroalimentación al terminar
        androidx.compose.animation.AnimatedVisibility(
            visible = allProcessesCompleted,
            enter = fadeIn() + slideInVertically(),
            exit = fadeOut() + slideOutVertically()
        ) {
            CongratulationsScreen {
                completedProcesses.value = emptySet()
                score = 0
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
        groups.forEach { group ->
            DropTarget(Modifier.weight(1f), group = group, state = state, onDrop = onDrop)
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
                MaterialTheme.colorScheme.secondaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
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
        // El Card ahora solo es el fondo visual
        Card(
            modifier = Modifier.fillMaxSize(),
            elevation = CardDefaults.cardElevation(defaultElevation = elevation),
            colors = CardDefaults.cardColors(containerColor = color)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = group.title,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }

        // AnimatedVisibility está ahora fuera del scope del Card, directamente en el Box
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
fun ProcessTray(processes: List<ProcessItem>, state: DragAndDropState) {
    Card(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Arrastra un Proceso", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(16.dp))
            if (processes.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(processes, key = { it.id }) { process ->
                        DraggableProcessCard(process = process, state = state)
                    }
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
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = process.name, modifier = Modifier.padding(16.dp), textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun DraggableItem(state: DragAndDropState) {
    state.draggedItem?.let { item ->
        val scale by animateFloatAsState(if (state.isDragging) 1.1f else 1f, label = "scale")
        Card(
            modifier = Modifier
                .zIndex(1f)
                .graphicsLayer {
                    translationX = state.dragPosition.x
                    translationY = state.dragPosition.y
                    scaleX = scale
                    scaleY = scale
                    shadowElevation = 12.dp.toPx()
                },
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Box(modifier = Modifier.size(200.dp, 120.dp), contentAlignment = Alignment.Center) {
                Text(text = item.name, modifier = Modifier.padding(16.dp), textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun CongratulationsScreen(onPlayAgain: () -> Unit) {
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
            Text(
                "Has completado todos los procesos.",
                fontSize = 24.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(32.dp))
            Button(onClick = onPlayAgain) {
                Text("Jugar de Nuevo")
            }
        }
    }
}
