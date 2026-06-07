package com.example.repository

import com.example.database.MatchHistoryDao
import com.example.database.MatchHistoryEntity
import kotlinx.coroutines.flow.Flow

class GameRepository(private val matchHistoryDao: MatchHistoryDao) {
    val allMatches: Flow<List<MatchHistoryEntity>> = matchHistoryDao.getAllMatches()

    suspend fun insertMatch(match: MatchHistoryEntity) {
        matchHistoryDao.insertMatch(match)
    }

    suspend fun clearHistory() {
        matchHistoryDao.clearHistory()
    }
}
