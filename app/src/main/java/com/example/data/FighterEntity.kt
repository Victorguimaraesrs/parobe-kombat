package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fighters")
data class FighterEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val victoryQuote: String,
    val specialName: String,
    val archetypeId: String,
    val accessoryId: String,
    val photoPath: String?,
    val defaultAvatarIndex: Int,
    val headScale: Float,
    val headOffsetX: Float,
    val headOffsetY: Float,
    val bigHeadMode: Boolean,
    val isBuiltIn: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)

fun FighterEntity.toDomain(): Fighter = Fighter(
    id = id,
    name = name,
    victoryQuote = victoryQuote,
    specialName = specialName,
    archetype = BodyArchetype.fromId(archetypeId),
    accessory = MemeAccessory.fromId(accessoryId),
    photoPath = photoPath,
    defaultAvatarIndex = defaultAvatarIndex,
    headScale = headScale,
    headOffsetX = headOffsetX,
    headOffsetY = headOffsetY,
    bigHeadMode = bigHeadMode,
    isBuiltIn = isBuiltIn
)

fun Fighter.toEntity(): FighterEntity = FighterEntity(
    id = id,
    name = name,
    victoryQuote = victoryQuote,
    specialName = specialName,
    archetypeId = archetype.id,
    accessoryId = accessory.id,
    photoPath = photoPath,
    defaultAvatarIndex = defaultAvatarIndex,
    headScale = headScale,
    headOffsetX = headOffsetX,
    headOffsetY = headOffsetY,
    bigHeadMode = bigHeadMode,
    isBuiltIn = isBuiltIn
)
