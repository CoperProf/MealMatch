package com.example.mealmatch.data.mapper

import com.example.mealmatch.data.dto.CategoryDto
import com.example.mealmatch.domain.model.Category

fun CategoryDto.toDomain(): Category? {
    val name = strCategory?.trim()?.takeIf { it.isNotEmpty() } ?: return null

    return Category(
        id = idCategory?.trim().orEmpty().ifEmpty { name },
        name = name,
        thumbnailUrl = strCategoryThumb?.trim().orEmpty(),
        description = strCategoryDescription?.trim().orEmpty()
    )
}

@JvmName("categoryDtoListToDomain")
fun List<CategoryDto>?.toDomain(): List<Category> =
    this.orEmpty()
        .mapNotNull { it.toDomain() }
        .sortedBy { it.name }
