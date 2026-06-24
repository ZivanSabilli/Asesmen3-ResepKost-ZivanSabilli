package com.zivansabilli3153.resepkost.network

import com.zivansabilli3153.resepkost.data.Recipe
import kotlin.math.absoluteValue

data class RecipeApiModel(
    val id: String = "",
    val nama: String = "",
    val namaLatin: String = "",
    val imageId: String = "",
    val mine: Int = 0
) {
    fun toRecipe(ownerEmail: String): Recipe {
        val serverIdValue = id.ifBlank {
            "$nama-$imageId"
        }

        return Recipe(
            id = serverIdValue.toLocalId(),
            serverId = serverIdValue,
            title = nama.ifBlank { "Resep Tanpa Nama" },
            category = "Resep Online",
            duration = "-",
            ingredients = namaLatin.ifBlank { "Bahan belum tersedia" },
            steps = namaLatin.ifBlank { "Langkah memasak belum tersedia" },
            imageId = imageId,
            imageUrl = RecipeApi.getImageUrl(imageId),
            ownerEmail = ownerEmail,
            isPrivate = mine == 1,
            fromServer = true
        )
    }
}

data class ApiResponse(
    val status: String = "",
    val message: String = ""
)

private fun String.toLocalId(): Long {
    val value = hashCode().toLong().absoluteValue
    return if (value == 0L) 1L else value
}
