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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.Circle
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wilboor.listacompras.data.ShoppingItem
import com.wilboor.listacompras.data.ShoppingList
import com.wilboor.listacompras.ui.theme.AppBackground
import com.wilboor.listacompras.ui.theme.CardIndigo
import com.wilboor.listacompras.ui.theme.CriarRed
import com.wilboor.listacompras.ui.theme.ListFieldBlue
import com.wilboor.listacompras.ui.theme.TitleSlate

@Composable
fun ListDetailScreen(
    vm: AppViewModel,
    list: ShoppingList,
    userName: String,
    onBack: () -> Unit
) {
    val items by vm.items.collectAsStateWithLifecycle()
    var itemName by remember { mutableStateOf("") }
    var itemQty by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Cabeçalho com voltar + título
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Voltar",
                    tint = TitleSlate
                )
            }
            Text(
                text = list.name,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = TitleSlate,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        Spacer(Modifier.height(12.dp))

        // Adicionar item: nome + quantidade + botão
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                FilledField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    placeholder = "Item",
                    fill = ListFieldBlue
                )
            }
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.width(100.dp)) {
                FilledField(
                    value = itemQty,
                    onValueChange = { itemQty = it },
                    placeholder = "Qtd",
                    fill = ListFieldBlue
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        val canAdd = itemName.trim().isNotEmpty()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (canAdd) CriarRed else CriarRed.copy(alpha = 0.5f))
                .clickable(enabled = canAdd) {
                    vm.addItem(
                        listId = list.id,
                        name = itemName.trim(),
                        quantity = itemQty.trim(),
                        addedBy = userName.trim()
                    )
                    itemName = ""
                    itemQty = ""
                }
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Add, contentDescription = null, tint = Color.White)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "Adicionar",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardIndigo)
                    .padding(vertical = 36.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Lista vazia. Adicione o que você precisa!",
                    color = Color.White,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    ItemRow(
                        item = item,
                        onToggle = { vm.toggleItem(list.id, item.id, !item.done) },
                        onDelete = { vm.deleteItem(list.id, item.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ItemRow(
    item: ShoppingItem,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CardIndigo)
            .padding(start = 8.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onToggle) {
            Icon(
                imageVector = if (item.done) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                contentDescription = if (item.done) "Concluído" else "Marcar",
                tint = Color.White
            )
        }
        Column(modifier = Modifier.weight(1f).padding(vertical = 8.dp)) {
            val qtySuffix = if (item.quantity.isNotBlank()) "  (${item.quantity})" else ""
            Text(
                text = item.name + qtySuffix,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None
            )
            if (item.addedBy.isNotBlank()) {
                Text(
                    text = "por ${item.addedBy}",
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 13.sp
                )
            }
        }
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Filled.Delete,
                contentDescription = "Remover item",
                tint = Color.White
            )
        }
    }
}
