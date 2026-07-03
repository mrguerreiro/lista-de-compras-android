package com.wilboor.listacompras.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wilboor.listacompras.data.ListRepository
import com.wilboor.listacompras.data.ShoppingItem
import com.wilboor.listacompras.data.ShoppingList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(
    private val repo: ListRepository = ListRepository()
) : ViewModel() {

    val lists: StateFlow<List<ShoppingList>> =
        repo.observeLists()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedListId = MutableStateFlow<String?>(null)
    val selectedListId: StateFlow<String?> = _selectedListId.asStateFlow()

    val items: StateFlow<List<ShoppingItem>> =
        _selectedListId.flatMapLatest { id ->
            if (id == null) flowOf(emptyList()) else repo.observeItems(id)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun openList(id: String) { _selectedListId.value = id }
    fun closeList() { _selectedListId.value = null }

    fun createList(name: String, owner: String) = viewModelScope.launch {
        repo.createList(name, owner)
    }

    fun deleteList(id: String) = viewModelScope.launch {
        repo.deleteList(id)
    }

    fun addItem(listId: String, name: String, quantity: String, addedBy: String) =
        viewModelScope.launch { repo.addItem(listId, name, quantity, addedBy) }

    fun toggleItem(listId: String, itemId: String, done: Boolean) =
        viewModelScope.launch { repo.toggleItem(listId, itemId, done) }

    fun deleteItem(listId: String, itemId: String) =
        viewModelScope.launch { repo.deleteItem(listId, itemId) }
}
