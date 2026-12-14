package com.example

import android.app.Application
import com.example.data.local.MizaniyatiDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.MizaniyatiRepository

class MizaniyatiApplication : Application() {
    val database: MizaniyatiDatabase by lazy { MizaniyatiDatabase.getInstance(this) }
    val repository: MizaniyatiRepository by lazy { MizaniyatiRepository(database) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }
}
