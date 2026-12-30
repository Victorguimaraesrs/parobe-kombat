package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

class FighterRepository(private val fighterDao: FighterDao) {
    val allFighters: Flow<List<Fighter>> = fighterDao.getAllFighters()
        .map { list -> list.map { it.toDomain() } }

    suspend fun ensureSeeded() {
        fighterDao.renameBuiltIn("Rei da Tribuna", "JÓIA RARA")
        val existingNames = fighterDao.getBuiltInNames().toSet()
        val missing = MemePresets.builtInFighters.filter { it.name !in existingNames }
        if (missing.isNotEmpty()) {
            fighterDao.insertAll(missing)
        }
    }

    suspend fun saveFighter(fighter: Fighter): Long {
        return fighterDao.insert(fighter.toEntity())
    }

    suspend fun deleteCustomFighter(fighter: Fighter) {
        if (fighter.isBuiltIn) return
        fighter.photoPath?.let { path ->
            runCatching {
                val f = File(path)
                if (f.exists()) f.delete()
            }
        }
        fighterDao.deleteCustomById(fighter.id)
    }
}
