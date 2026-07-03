package com.wilboor.listacompras.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wilboor.listacompras.data.ShoppingList
import com.wilboor.listacompras.ui.theme.AppBackground
import com.wilboor.listacompras.ui.theme.CardIndigo
import com.wilboor.listacompras.ui.theme.CriarRed
import com.wilboor.listacompras.ui.theme.ListFieldBlue
import com.wilboor.listacompras.ui.theme.NameFieldBlue
import com.wilboor.listacompras.ui.theme.TitleSlate

@Composable
fun HomeScreen(
    vm: AppViewModel,
    userName: String,
    onNameChange: (String) -> Unit
) {
    val lists by vm.lists.collectAsStateWithLifecycle()
    var newListName by remember { mutableStateOf("") }
    val scroll = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .verticalScroll(scroll)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Lista de Compras",
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = TitleSlate
        )

        Spacer(Modifier.height(18.dp))

        // Campo "Seu nome" (com o anel branco/preto do layout)
        FilledField(
            value = userName,
            onValueChange = onNameChange,
            placeholder = "Seu nome",
            fill = NameFieldBlue,
            bordered = true
        )

        Spacer(Modifier.height(40.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Listas Ativas",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = TitleSlate
            )
        }

        Spacer(Modifier.height(16.dp))

        // Campo "Nome da nova lista"
        FilledField(
            value = newListName,
            onValueChange = { newListName = it },
            placeholder = "Nome da nova lista",
            fill = ListFieldBlue
        )

        Spacer(Modifier.height(10.dp))

        // Botão "Criar"
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (canCreate(userName, newListName)) CriarRed else CriarRed.copy(alpha = 0.5f))
                .clickable(enabled = canCreate(userName, newListName)) {
                    vm.createList(newListName.trim(), userName.trim())
                    newListName = ""
                }
                .padding(vertical = 18.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Criar",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(Modifier.height(20.dp))

        if (lists.isEmpty()) {
            EmptyBox()
        } else {
            lists.forEach { list ->
                ListRow(
                    list = list,
                    onOpen = { vm.openList(list.id) },
                    onDelete = { vm.deleteList(list.id) }
                )
                Spacer(Modifier.height(12.dp))
            }
        }

        Spacer(Modifier.height(24.dp))
    }
}

private fun canCreate(userName: String, listName: String): Boolean =
    userName.trim().isNotEmpty() && listName.trim().isNotEmpty()

@Composable
private fun EmptyBox() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardIndigo)
            .padding(vertical = 40.dp, horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Nenhuma lista ativa. Crie a primeira!",
            color = Color.White,
            fontSize = 22.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ListRow(
    list: ShoppingList,
    onOpen: () -> Unit,
    onDelete: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardIndigo)
            .clickable { onOpen() }
            .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(vertical = 12.dp)) {
                Text(
                    text = list.name,
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                if (list.owner.isNotBlank()) {
                    Text(
                        text = "criada por ${list.owner}",
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 14.sp
                    )
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Excluir lista",
                    tint = Color.White
                )
            }
        }
    }
}
