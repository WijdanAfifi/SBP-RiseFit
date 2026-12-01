package com.risefit.app

import android.app.Application
import com.risefit.app.data.local.RiseFitDatabase
import com.risefit.app.data.local.SessionPreferences
import com.risefit.app.data.repository.RiseFitRepository

class RiseFitApplication : Application() {

    val database by lazy { RiseFitDatabase.getInstance(this) }
    val sessionPreferences by lazy { SessionPreferences(this) }
    val repository by lazy { RiseFitRepository(database, sessionPreferences) }
}
