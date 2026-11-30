package com.example.mealmatch.data.mapper

import com.example.mealmatch.data.dto.AreaDto
import com.example.mealmatch.domain.model.Area

fun AreaDto.toDomain(): Area? =
    strArea?.trim()
        ?.takeIf { it.isNotEmpty() && !it.equals("Unknown", ignoreCase = true) }
        ?.let { Area(name = it) }

@JvmName("areaDtoListToDomain")
fun List<AreaDto>?.toDomain(): List<Area> =
    this.orEmpty()
        .mapNotNull { it.toDomain() }
        .distinctBy { it.name.lowercase() }
        .sortedBy { it.name }
