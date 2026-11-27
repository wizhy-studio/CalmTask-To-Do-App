package com.example.ui.screens.lists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.TaskListRepository
import com.example.data.repository.TaskRepository
import com.example.domain.model.TaskList
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class TaskListSummary(
    val list: TaskList,
    val totalTasks: Int,
    val completedTasks: Int
) {
    val activeTasks: Int get() = (totalTasks - completedTasks).coerceAtLeast(0)
    val progress: Float
        get() = if (totalTasks == 0) 0f else completedTasks.toFloat() / totalTasks.toFloat()
}

sealed interface ListsUiState {
    data object Loading : ListsUiState

    data class Ready(
        val summaries: List<TaskListSummary>,
        val unassignedTotal: Int,
        val unassignedCompleted: Int
    ) : ListsUiState {
        val unassignedProgress: Float
            get() = if (unassignedTotal == 0) 0f else unassignedCompleted.toFloat() / unassignedTotal.toFloat()
        val isEmpty: Boolean get() = summaries.isEmpty() && unassignedTotal == 0
    }

    data class Error(val message: String) : ListsUiState
}

sealed interface ListsUiEffect {
    data object ListCreated : ListsUiEffect
    data object ListUpdated : ListsUiEffect
    data class ListDeleted(val listName: String, val preservedTaskCount: Int) : ListsUiEffect
    data object ActionError : ListsUiEffect
}

class ListsViewModel(
    private val taskListRepository: TaskListRepository,
    private val taskRepository: TaskRepository,
    private val clockMillisProvider: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val _uiState = MutableStateFlow<ListsUiState>(ListsUiState.Loading)
    val uiState: StateFlow<ListsUiState> = _uiState.asStateFlow()

    private val _effects = Channel<ListsUiEffect>(Channel.BUFFERED)
    val effects: Flow<ListsUiEffect> = _effects.receiveAsFlow()

    private var observeJob: Job? = null

    init {
        observeListsData()
    }

    fun retry() {
        _uiState.value = ListsUiState.Loading
        observeListsData()
    }

    private fun observeListsData() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            runCatching {
                taskListRepository.ensureDefaultListsSeeded()
            }

            combine(
                taskListRepository.observeAllLists(),
                taskRepository.observeAllTasks()
            ) { lists, tasks ->
                val tasksByListId = tasks.groupBy { it.listId }
                val knownListIds = lists.map { it.id }.toSet()

                val summaries = lists.map { list ->
                    val listTasks = tasksByListId[list.id].orEmpty()
                    TaskListSummary(
                        list = list,
                        totalTasks = listTasks.size,
                        completedTasks = listTasks.count { it.completed }
                    )
                }

                val unassignedTasks = tasks.filter { it.listId == null || it.listId !in knownListIds }
                ListsUiState.Ready(
                    summaries = summaries,
                    unassignedTotal = unassignedTasks.size,
                    unassignedCompleted = unassignedTasks.count { it.completed }
                )
            }
                .catch {
                    _uiState.value = ListsUiState.Error("Unable to load lists")
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }

    fun createList(name: String, iconKey: String, accentKey: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            runCatching {
                taskListRepository.createList(
                    name = trimmed,
                    iconKey = iconKey,
                    accentKey = accentKey,
                    now = clockMillisProvider()
                )
                _effects.send(ListsUiEffect.ListCreated)
            }.onFailure {
                _effects.send(ListsUiEffect.ActionError)
            }
        }
    }

    fun updateList(existing: TaskList, name: String, iconKey: String, accentKey: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            runCatching {
                taskListRepository.updateList(
                    existing.copy(
                        name = trimmed,
                        iconKey = iconKey,
                        accentKey = accentKey,
                        updatedAt = clockMillisProvider()
                    )
                )
                _effects.send(ListsUiEffect.ListUpdated)
            }.onFailure {
                _effects.send(ListsUiEffect.ActionError)
            }
        }
    }

    fun deleteList(summary: TaskListSummary) {
        viewModelScope.launch {
            runCatching {
                taskListRepository.deleteList(summary.list.id)
                _effects.send(
                    ListsUiEffect.ListDeleted(
                        listName = summary.list.name,
                        preservedTaskCount = summary.totalTasks
                    )
                )
            }.onFailure {
                _effects.send(ListsUiEffect.ActionError)
            }
        }
    }

    companion object {
        fun factory(
            taskListRepository: TaskListRepository,
            taskRepository: TaskRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(ListsViewModel::class.java)) {
                    "Unknown ViewModel class: ${modelClass.name}"
                }
                return ListsViewModel(taskListRepository, taskRepository) as T
            }
        }
    }
}
