package com.example.ui.screens.completed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.TaskListRepository
import com.example.data.repository.TaskRepository
import com.example.domain.model.Priority
import com.example.domain.model.Task
import com.example.domain.model.TaskFilterState
import com.example.domain.model.TaskList
import com.example.domain.model.TaskQueryEngine
import com.example.domain.model.TaskSortOption
import com.example.domain.model.TaskStatusFilter
import com.example.domain.util.CalmDateUtils
import com.example.ui.navigation.CalmTaskRoutes
import com.example.ui.screens.taskeditor.TaskEditorResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface CompletedUiState {
    data object Loading : CompletedUiState

    data class Ready(
        val todayIso: String,
        val filterState: TaskFilterState,
        val filteredTasks: List<Task>,
        val totalCompletedCount: Int,
        val totalTaskCount: Int,
        val lists: List<TaskList>,
        val listNamesById: Map<String, String>,
        val hasUnassignedTasks: Boolean
    ) : CompletedUiState {
        val isShowingDefaultEmptyCompleted: Boolean
            get() = !filterState.hasActiveQueryOrFilters && totalCompletedCount == 0

        val isNoSearchOrFilterResults: Boolean
            get() = filteredTasks.isEmpty() && !isShowingDefaultEmptyCompleted
    }

    data class Error(val message: String) : CompletedUiState
}

sealed interface CompletedUiEffect {
    data object TaskRestoredToActive : CompletedUiEffect
    data object TaskCompleted : CompletedUiEffect
    data object TaskUpdated : CompletedUiEffect
    data class TaskDeleted(val taskTitle: String) : CompletedUiEffect
    data object TaskDeleteUndone : CompletedUiEffect
    data object ActionError : CompletedUiEffect
}

class CompletedViewModel(
    private val taskRepository: TaskRepository,
    private val taskListRepository: TaskListRepository,
    private val clockMillisProvider: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val _filterState = MutableStateFlow(TaskFilterState())

    private val _uiState = MutableStateFlow<CompletedUiState>(CompletedUiState.Loading)
    val uiState: StateFlow<CompletedUiState> = _uiState.asStateFlow()

    private val _effects = Channel<CompletedUiEffect>(Channel.BUFFERED)
    val effects: Flow<CompletedUiEffect> = _effects.receiveAsFlow()

    private var recentlyDeletedTask: Task? = null
    private var observeJob: Job? = null

    init {
        observeTasksData()
    }

    fun retry() {
        _uiState.value = CompletedUiState.Loading
        observeTasksData()
    }

    private fun observeTasksData() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            runCatching {
                taskListRepository.ensureDefaultListsSeeded()
            }

            val todayIso = CalmDateUtils.todayIso(clockMillisProvider())

            combine(
                taskRepository.observeAllTasks(),
                taskListRepository.observeAllLists(),
                _filterState
            ) { allTasks, lists, filterState ->
                val listNamesById = lists.associate { it.id to it.name }
                val effectiveFilterState = if (
                    filterState.listId != null &&
                    filterState.listId != CalmTaskRoutes.UNASSIGNED_LIST_ID &&
                    filterState.listId !in listNamesById
                ) {
                    filterState.copy(listId = null)
                } else {
                    filterState
                }
                val filtered = TaskQueryEngine.apply(
                    tasks = allTasks,
                    listNamesById = listNamesById,
                    filterState = effectiveFilterState
                )
                CompletedUiState.Ready(
                    todayIso = todayIso,
                    filterState = effectiveFilterState,
                    filteredTasks = filtered,
                    totalCompletedCount = allTasks.count { it.completed },
                    totalTaskCount = allTasks.size,
                    lists = lists,
                    listNamesById = listNamesById,
                    hasUnassignedTasks = allTasks.any { it.listId == null }
                )
            }
                .catch {
                    _uiState.value = CompletedUiState.Error("Unable to load tasks")
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }

    fun onQueryChange(query: String) {
        _filterState.update { it.copy(query = query) }
    }

    fun onSelectStatus(status: TaskStatusFilter) {
        _filterState.update { it.copy(status = status) }
    }

    fun onSelectPriority(priority: Priority?) {
        _filterState.update { it.copy(priority = priority) }
    }

    fun onSelectList(listId: String?) {
        _filterState.update { it.copy(listId = listId) }
    }

    fun onSelectSort(sortBy: TaskSortOption) {
        _filterState.update { it.copy(sortBy = sortBy) }
    }

    fun resetFilters() {
        _filterState.value = TaskFilterState()
    }

    fun toggleTaskCompletion(task: Task, completed: Boolean) {
        viewModelScope.launch {
            runCatching {
                taskRepository.setTaskCompleted(
                    taskId = task.id,
                    completed = completed,
                    timestamp = clockMillisProvider()
                )
                _effects.send(
                    if (completed) {
                        CompletedUiEffect.TaskCompleted
                    } else {
                        CompletedUiEffect.TaskRestoredToActive
                    }
                )
            }.onFailure {
                _effects.send(CompletedUiEffect.ActionError)
            }
        }
    }

    fun saveTask(result: TaskEditorResult, existingTask: Task) {
        viewModelScope.launch {
            runCatching {
                val now = clockMillisProvider()
                taskRepository.upsertTask(
                    existingTask.copy(
                        title = result.title,
                        description = result.description,
                        dueDate = result.dueDate,
                        dueTime = result.dueTime,
                        priority = result.priority,
                        listId = result.listId,
                        updatedAt = now
                    )
                )
                _effects.send(CompletedUiEffect.TaskUpdated)
            }.onFailure {
                _effects.send(CompletedUiEffect.ActionError)
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            runCatching {
                recentlyDeletedTask = task
                taskRepository.deleteTask(task.id)
                _effects.send(CompletedUiEffect.TaskDeleted(task.title))
            }.onFailure {
                _effects.send(CompletedUiEffect.ActionError)
            }
        }
    }

    fun undoDelete() {
        val taskToRestore = recentlyDeletedTask ?: return
        recentlyDeletedTask = null
        viewModelScope.launch {
            runCatching {
                taskRepository.upsertTask(taskToRestore)
                _effects.send(CompletedUiEffect.TaskDeleteUndone)
            }.onFailure {
                _effects.send(CompletedUiEffect.ActionError)
            }
        }
    }

    companion object {
        fun factory(
            taskRepository: TaskRepository,
            taskListRepository: TaskListRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(CompletedViewModel::class.java)) {
                    "Unknown ViewModel class: ${modelClass.name}"
                }
                return CompletedViewModel(taskRepository, taskListRepository) as T
            }
        }
    }
}
