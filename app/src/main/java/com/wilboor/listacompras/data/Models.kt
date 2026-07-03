package com.wilboor.listacompras.data

/** Uma lista de compras compartilhada (documento em "shopping_lists"). */
data class ShoppingList(
    val id: String = "",
    val name: String = "",
    val owner: String = ""
)

/** Um item dentro de uma lista (documento em "shopping_lists/{id}/items"). */
data class ShoppingItem(
    val id: String = "",
    val name: String = "",
    val quantity: String = "",
    val addedBy: String = "",
    val done: Boolean = false
)
