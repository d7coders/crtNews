package com.samad.critical.data.dto


import com.google.gson.annotations.SerializedName
import com.samad.critical.domain.model.SourceModel

data class SourceDto(
    @SerializedName("id")
    val id: String?,
    @SerializedName("name")
    val name: String?
)

fun SourceDto.toModel(): SourceModel{
    return SourceModel(
        id = id ?: "",
        name = name ?: ""
    )
}