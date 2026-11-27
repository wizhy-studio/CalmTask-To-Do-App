package com.example.ui.screens.upcoming

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.TaskListRepository
import com.example.data.repository.TaskRepository
import com.example.domain.model.Task
import com.example.domain.model.TaskList
import com.example.domain.util.CalmDateUtils
import com.example.domain.util.DateStripItem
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
import kotlinx.coroutines.launch

/**
 * Chronological group displayed on the Upcoming screen (Tomorrow, Future date, Selected date, or No due date).
 */
data class UpcomingDateGroup(
    val id: String,
    val isoDate: String?,
    val headerLabel: String?,
    val isNoDate: Boolean,
    val tasks: List<Task>
) {
    val totalCount: Int get() = tasks.size
    val activeCount: Int get() = tasks.count { !it.completed }
}

sealed interface UpcomingUiState {
    data object Loading : UpcomingUiState

    data class Ready(
        val todayIso: String,
        val tomorrowIso: String,
        val selectedDateIso: String?,
        val showCompleted: Boolean,
        val dateStrip: List<DateStripItem>,
        val taskCountsByDate: Map<String, Int>,
        val groups: List<UpcomingDateGroup>,
        val totalActiveUpcomingCount: Int,
        val completedCountInScope: Int,
        val lists: List<TaskList>,
        val listNamesById: Map<String, String>
    ) : UpcomingUiState {
        val isEmpty: Boolean get() = groups.isEmpty()
        val isSelectedDateOutsideStrip: Boolean
            get() = selectedDateIso != null && dateStrip.none { it.isoDate == selectedDateIso }
    }

    data class Error(val message: String) : UpcomingUiState
}

sealed interface UpcomingUiEffect {
    data object TaskCreated : UpcomingUiEffect
    data object TaskUpdated : UpcomingUiEffect
    data object TaskCompleted : UpcomingUiEffect
    data object TaskReopened : UpcomingUiEffect
    data class TaskDeleted(val taskTitle: String) : UpcomingUiEffect
    data object TaskRestored : UpcomingUiEffect
    data object ActionError : UpcomingUiEffect
}

class UpcomingViewModel(
    private val taskRepository: TaskRepository,
    private val taskListRepository: TaskListRepository,
    private val clockMillisProvider: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val selectedDateIsoFlow = MutableStateFlow<String?>(null)
    private val showCompletedFlow = MutableStateFlow(true)

    private val _uiState = MutableStateFlow<UpcomingUiState>(UpcomingUiState.Loading)
    val uiState: StateFlow<UpcomingUiState> = _uiState.asStateFlow()

    private val _effects = Channel<UpcomingUiEffect>(Channel.BUFFERED)
    val effects: Flow<UpcomingUiEffect> = _effects.receiveAsFlow()

    private var recentlyDeletedTask: Task? = null
    private var observeJob: Job? = null

    init {
        observeUpcomingData()
    }

    fun selectDate(isoDate: String?) {
        selectedDateIsoFlow.value = isoDate
    }

    fun toggleShowCompleted() {
        showCompletedFlow.value = !showCompletedFlow.value
    }

    fun retry() {
        _uiState.value = UpcomingUiState.Loading
        observeUpcomingData()
    }

    private fun observeUpcomingData() {
        observeJob?.cancel()
        observeJob = viewModelScope.launch {
            runCatching {
                taskListRepository.ensureDefaultListsSeeded()
            }

            val todayIso = CalmDateUtils.todayIso(clockMillisProvider())
            val tomorrowIso = CalmDateUtils.tomorrowIso(todayIso)
            val dateStrip = CalmDateUtils.buildUpcomingDateStrip(todayIso = todayIso, daysCount = 14)

            combine(
                taskRepository.observeAllTasks(),
                taskListRepository.observeAllLists(),
                selectedDateIsoFlow,
                showCompletedFlow
            ) { allTasks, lists, selectedDateIso, showCompleted ->
                buildReadyState(
                    allTasks = allTasks,
                    lists = lists,
                    todayIso = todayIso,
                    tomorrowIso = tomorrowIso,
                    dateStrip = dateStrip,
                    selectedDateIso = selectedDateIso,
                    showCompleted = showCompleted
                )
            }
                .catch {
                    _uiState.value = UpcomingUiState.Error("Unable to load upcoming tasks")
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }

    private fun buildReadyState(
        allTasks: List<Task>,
        lists: List<TaskList>,
        todayIso: String,
        tomorrowIso: String,
        dateStrip: List<DateStripItem>,
        selectedDateIso: String?,
        showCompleted: Boolean
    ): UpcomingUiState.Ready {
        val taskComparator = compareBy<Task> { it.completed }
            .thenBy { it.dueTime == null }
            .thenBy { it.dueTime ?: "99:99" }
            .thenByDescending { it.priority.sortWeight }
            .thenByDescending { it.createdAt }

        val activeCountsByDate = allTasks
            .filter { !it.completed && !it.dueDate.isNullOrBlank() }
            .groupingBy { it.dueDate!! }
            .eachCount()

        val groups: List<UpcomingDateGroup>
        val completedCountInScope: Int

        if (selectedDateIso != null) {
            val tasksForDate = allTasks.filter { it.dueDate == selectedDateIso }
            completedCountInScope = tasksForDate.count { it.completed }
            val visibleTasks = tasksForDate
                .filter { showCompleted || !it.completed }
                .sortedWith(taskComparator)

            groups = if (visibleTasks.isEmpty()) {
                emptyList()
            } else {
                listOf(
                    UpcomingDateGroup(
                        id = "date_$selectedDateIso",
                        isoDate = selectedDateIso,
                        headerLabel = CalmDateUtils.formatUpcomingSectionHeader(selectedDateIso, todayIso),
                        isNoDate = false,
                        tasks = visibleTasks
                    )
                )
            }
        } else {
            // Default All Upcoming: Tomorrow, Future dates (> today), and No-date tasks
            val futureDatedTasks = allTasks.filter { CalmDateUtils.isFutureDate(it.dueDate, todayIso) }
            val noDateTasks = allTasks.filter { it.dueDate.isNullOrBlank() }
            completedCountInScope = futureDatedTasks.count { it.completed } + noDateTasks.count { it.completed }

            val visibleFutureDated = futureDatedTasks.filter { showCompleted || !it.completed }
            val visibleNoDate = noDateTasks.filter { showCompleted || !it.completed }.sortedWith(taskComparator)

            val groupedFuture = visibleFutureDated
                .groupBy { it.dueDate!! }
                .toSortedMap()
                .map { (isoDate, tasksForDay) ->
                    UpcomingDateGroup(
                        id = "date_$isoDate",
                        isoDate = isoDate,
                        headerLabel = CalmDateUtils.formatUpcomingSectionHeader(isoDate, todayIso),
                        isNoDate = false,
                        tasks = tasksForDay.sortedWith(taskComparator)
                    )
                }

            groups = buildList {
                addAll(groupedFuture)
                if (visibleNoDate.isNotEmpty()) {
                    add(
                        UpcomingDateGroup(
                            id = "no_date",
                            isoDate = null,
                            headerLabel = null,
                            isNoDate = true,
                            tasks = visibleNoDate
                        )
                    )
                }
            }
        }

        val totalActiveUpcoming = allTasks.count { task ->
            !task.completed && (CalmDateUtils.isFutureDate(task.dueDate, todayIso) || task.dueDate.isNullOrBlank())
        }

        return UpcomingUiState.Ready(
            todayIso = todayIso,
            tomorrowIso = tomorrowIso,
            selectedDateIso = selectedDateIso,
            showCompleted = showCompleted,
            dateStrip = dateStrip,
            taskCountsByDate = activeCountsByDate,
            groups = groups,
            totalActiveUpcomingCount = totalActiveUpcoming,
            completedCountInScope = completedCountInScope,
            lists = lists,
            listNamesById = lists.associate { it.id to it.name }
        )
    }

    fun saveTask(result: TaskEditorResult, existingTask: Task?) {
        viewModelScope.launch {
            runCatching {
                val now = clockMillisProvider()
                val taskToSave = if (existingTask != null) {
                    existingTask.copy(
                        title = result.title,
                        description = result.description,
                        dueDate = result.dueDate,
                        dueTime = result.dueTime,
                        priority = result.priority,
                        listId = result.listId,
                        updatedAt = now
                    )
                } else {
                    Task(
                        title = result.title,
                        description = result.description,
                        completed = false,
                        completedAt = null,
                        dueDate = result.dueDate,
                        dueTime = result.dueTime,
                        priority = result.priority,
                        listId = result.listId,
                        createdAt = now,
                        updatedAt = now
                    )
                }

                taskRepository.upsertTask(taskToSave)
                _effects.send(
                    if (existingTask != null) UpcomingUiEffect.TaskUpdated else UpcomingUiEffect.TaskCreated
                )
            }.onFailure {
                _effects.send(UpcomingUiEffect.ActionError)
            }
        }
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
                    if (completed) UpcomingUiEffect.TaskCompleted else UpcomingUiEffect.TaskReopened
                )
            }.onFailure {
                _effects.send(UpcomingUiEffect.ActionError)
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            runCatching {
                recentlyDeletedTask = task
                taskRepository.deleteTask(task.id)
                _effects.send(UpcomingUiEffect.TaskDeleted(task.title))
            }.onFailure {
                _effects.send(UpcomingUiEffect.ActionError)
            }
        }
    }

    fun undoDelete() {
        val taskToRestore = recentlyDeletedTask ?: return
        recentlyDeletedTask = null
        viewModelScope.launch {
            runCatching {
                taskRepository.upsertTask(taskToRestore)
                _effects.send(UpcomingUiEffect.TaskRestored)
            }.onFailure {
                _effects.send(UpcomingUiEffect.ActionError)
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
                require(modelClass.isAssignableFrom(UpcomingViewModel::class.java)) {
                    "Unknown ViewModel class: ${modelClass.name}"
                }
                return UpcomingViewModel(taskRepository, taskListRepository) as T
            }
        }
    }
}
