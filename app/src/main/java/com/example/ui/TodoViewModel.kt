package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.TodoItem
import com.example.data.TodoRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class TodoStats(
    val total: Int = 0,
    val completed: Int = 0,
    val pending: Int = 0,
    val pendingHighPriority: Int = 0,
    val completionRate: Float = 0f
)

class TodoViewModel(private val repository: TodoRepository) : ViewModel() {

    // Filter states
    val searchQuery = MutableStateFlow("")
    val selectedCategory = MutableStateFlow<String?>(null)
    val selectedPriority = MutableStateFlow<String?>(null)
    val statusFilter = MutableStateFlow("All") // "All", "Active", "Completed"

    // Reactive task list
    val filteredItems: StateFlow<List<TodoItem>> = combine(
        repository.allItems,
        searchQuery,
        selectedCategory,
        selectedPriority,
        statusFilter
    ) { items, query, cat, priority, state ->
        items.filter { item ->
            val matchesQuery = query.isEmpty() ||
                    item.title.contains(query, ignoreCase = true) ||
                    item.notes.contains(query, ignoreCase = true)
            
            val matchesCategory = cat == null || item.category.equals(cat, ignoreCase = true)
            
            val matchesPriority = priority == null || item.priority.equals(priority, ignoreCase = true)
            
            val matchesStatus = when (state) {
                "Active" -> !item.isCompleted
                "Completed" -> item.isCompleted
                else -> true
            }

            matchesQuery && matchesCategory && matchesPriority && matchesStatus
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Dynamic stats computation
    val stats: StateFlow<TodoStats> = repository.allItems
        .map { items ->
            val total = items.size
            val completed = items.count { it.isCompleted }
            val pending = total - completed
            val pendingHighPriority = items.count { !it.isCompleted && "High".equals(it.priority, ignoreCase = true) }
            val completionRate = if (total > 0) completed.toFloat() / total else 0f

            TodoStats(
                total = total,
                completed = completed,
                pending = pending,
                pendingHighPriority = pendingHighPriority,
                completionRate = completionRate
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = TodoStats()
        )

    // Expose all categories dynamically (fallback list + any user-created items)
    val categories: StateFlow<List<String>> = repository.allItems
        .map { items ->
            val defaultList = listOf("Personal", "Work", "Shopping", "Health", "Finance")
            val userList = items.map { it.category }.filter { it.isNotBlank() }
            (defaultList + userList).distinctBy { it.lowercase() }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = listOf("Personal", "Work", "Shopping", "Health", "Finance")
        )

    // Actions
    fun insertTodo(title: String, notes: String, category: String, priority: String, dueDate: Long?) {
        viewModelScope.launch {
            val todo = TodoItem(
                title = title,
                notes = notes,
                category = category.trim().ifEmpty { "Personal" },
                priority = priority,
                dueDate = dueDate
            )
            repository.insert(todo)
        }
    }

    fun toggleTodoCompletion(item: TodoItem) {
        viewModelScope.launch {
            repository.update(item.copy(isCompleted = !item.isCompleted))
        }
    }

    fun updateTodo(item: TodoItem) {
        viewModelScope.launch {
            repository.update(item)
        }
    }

    fun deleteTodo(item: TodoItem) {
        viewModelScope.launch {
            repository.delete(item)
        }
    }

    fun deleteCompleted() {
        viewModelScope.launch {
            repository.deleteCompleted()
        }
    }
}

class TodoViewModelFactory(private val repository: TodoRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TodoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TodoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
