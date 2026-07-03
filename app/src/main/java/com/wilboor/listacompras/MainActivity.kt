package com.wilboor.listacompras

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wilboor.listacompras.ui.AppViewModel
import com.wilboor.listacompras.ui.HomeScreen
import com.wilboor.listacompras.ui.ListDetailScreen
import com.wilboor.listacompras.ui.theme.ListaComprasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            ListaComprasTheme {
                val vm: AppViewModel = viewModel()
                val selectedId by vm.selectedListId.collectAsStateWithLifecycle()
                val lists by vm.lists.collectAsStateWithLifecycle()

                val prefs = remember {
                    getSharedPreferences("listacompras_prefs", Context.MODE_PRIVATE)
                }
                var userName by remember {
                    mutableStateOf(prefs.getString("user_name", "") ?: "")
                }

                val selectedList = lists.find { it.id == selectedId }

                if (selectedId != null && selectedList != null) {
                    ListDetailScreen(
                        vm = vm,
                        list = selectedList,
                        userName = userName,
                        onBack = { vm.closeList() }
                    )
                } else {
                    HomeScreen(
                        vm = vm,
                        userName = userName,
                        onNameChange = { newName ->
                            userName = newName
                            prefs.edit { putString("user_name", newName) }
                        }
                    )
                }
            }
        }
    }
}
