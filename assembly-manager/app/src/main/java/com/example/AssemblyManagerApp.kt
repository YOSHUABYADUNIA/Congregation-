package com.example

import android.app.Application
import com.example.data.export.ExportManager
import com.example.data.local.AssemblyDatabase
import com.example.data.local.PreferencesManager
import com.example.data.remote.SupabaseClient
import com.example.data.repository.AssemblyRepository

class AssemblyManagerApp : Application() {
    lateinit var database: AssemblyDatabase
        private set
    lateinit var preferences: PreferencesManager
        private set
    lateinit var supabaseClient: SupabaseClient
        private set
    lateinit var repository: AssemblyRepository
        private set
    lateinit var exportManager: ExportManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = AssemblyDatabase.getInstance(this)
        preferences = PreferencesManager(this)
        supabaseClient = SupabaseClient()
        repository = AssemblyRepository(database.assemblyDao(), supabaseClient)
        exportManager = ExportManager(this)
    }
}
