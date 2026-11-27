package com.example.ui.screens.taskdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.TaskListRepository
import com.example.data.repository.TaskRepository
import com.example.domain.model.Task
import com.example.domain.model.TaskList
import com.example.domain.util.CalmDateUtils
import com.example.ui.screens.taskeditor.TaskEditorResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface TaskDetailUiState {
    data object Loading : TaskDetailUiState

    data class Ready(
        val task: Task,
        val list: TaskList?,
        val allLists: List<TaskList>,
        val todayIso: String
    ) : TaskDetailUiState {
        val isOverdue: Boolean
            get() = !task.completed && CalmDateUtils.isOverdue(task.dueDate, todayIso)
    }

    data object NotFound : TaskDetailUiState

    data class Error(val message: String) : TaskDetailUiState
}

sealed interface TaskDetailUiEffect {
    data object TaskUpdated : TaskDetailUiEffect
    data object TaskCompleted : TaskDetailUiEffect
    data object TaskReopened : TaskDetailUiEffect
    data class TaskDeleted(val deletedTask: Task) : TaskDetailUiEffect
    data object ActionError : TaskDetailUiEffect
}

class TaskDetailViewModel(
    private val taskId: String,
    private val taskRepository: TaskRepository,
    private val taskListRepository: TaskListRepository,
    private val clockMillisProvider: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val _uiState = MutableStateFlow<TaskDetailUiState>(TaskDetailUiState.Loading)
    val uiState: StateFlow<TaskDetailUiState> = _uiState.asStateFlow()

    private val _effects = Channel<TaskDetailUiEffect>(Channel.BUFFERED)
    val effects: Flow<TaskDetailUiEffect> = _effects.receiveAsFlow()

    private var observeJob: Job? = null
    private val toggleMutex = Mutex()

    init {
        observeTaskDetail()
    }

    fun retry() {
        _uiState.value = TaskDetailUiState.Loading
        observeTaskDetail()
    }

    private fun observeTaskDetail() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            runCatching {
                taskListRepository.ensureDefaultListsSeeded()
            }

            val todayIso = CalmDateUtils.todayIso(clockMillisProvider())

            combine(
                taskRepository.observeTaskById(taskId),
                taskListRepository.observeAllLists()
            ) { task, allLists ->
                if (task == null) {
                    TaskDetailUiState.NotFound
                } else {
                    val assignedList = task.listId?.let { id -> allLists.firstOrNull { it.id == id } }
                    TaskDetailUiState.Ready(
                        task = task,
                        list = assignedList,
                        allLists = allLists,
                        todayIso = todayIso
                    )
                }
            }
                .catch {
                    _uiState.value = TaskDetailUiState.Error("Unable to load task")
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }

    fun toggleCompletion() {
        viewModelScope.launch {
            toggleMutex.withLock {
                runCatching {
                    val latestTask = taskRepository.observeTaskById(taskId).first()
                        ?: (uiState.value as? TaskDetailUiState.Ready)?.task
                        ?: return@withLock
                    val targetCompleted = !latestTask.completed
                    taskRepository.setTaskCompleted(
                        taskId = latestTask.id,
                        completed = targetCompleted,
                        timestamp = clockMillisProvider()
                    )
                    _effects.send(
                        if (targetCompleted) TaskDetailUiEffect.TaskCompleted else TaskDetailUiEffect.TaskReopened
                    )
                }.onFailure {
                    _effects.send(TaskDetailUiEffect.ActionError)
                }
            }
        }
    }

    fun saveEdit(result: TaskEditorResult) {
        val currentTask = (uiState.value as? TaskDetailUiState.Ready)?.task ?: return
        viewModelScope.launch {
            runCatching {
                val now = clockMillisProvider()
                taskRepository.upsertTask(
                    currentTask.copy(
                        title = result.title,
                        description = result.description,
                        dueDate = result.dueDate,
                        dueTime = result.dueTime,
                        priority = result.priority,
                        listId = result.listId,
                        updatedAt = now
                    )
                )
                _effects.send(TaskDetailUiEffect.TaskUpdated)
            }.onFailure {
                _effects.send(TaskDetailUiEffect.ActionError)
            }
        }
    }

    fun deleteTask() {
        val currentTask = (uiState.value as? TaskDetailUiState.Ready)?.task ?: return
        viewModelScope.launch {
            runCatching {
                taskRepository.deleteTask(currentTask.id)
                _effects.send(TaskDetailUiEffect.TaskDeleted(currentTask))
            }.onFailure {
                _effects.send(TaskDetailUiEffect.ActionError)
            }
        }
    }

    companion object {
        fun factory(
            taskId: String,
            taskRepository: TaskRepository,
            taskListRepository: TaskListRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(TaskDetailViewModel::class.java)) {
                    "Unknown ViewModel class: ${modelClass.name}"
                }
                return TaskDetailViewModel(taskId, taskRepository, taskListRepository) as T
            }
        }
    }
}
