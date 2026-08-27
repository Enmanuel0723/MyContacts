package com.example.mycontactsapp.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStorePreferencias by preferencesDataStore(name = "preferencias_app")

data class PreferenciasLogin(
    val recordar: Boolean = false,
    val username: String = ""
)

@Singleton
class PreferenciasApp @Inject constructor(
    private val context: Context
) {
    private val claveRecordar = booleanPreferencesKey("recordar_login")
    private val claveUsername = stringPreferencesKey("username_recordado")

    val preferenciasLogin: Flow<PreferenciasLogin> = context.dataStorePreferencias.data.map { p ->
        PreferenciasLogin(
            recordar = p[claveRecordar] ?: false,
            username = p[claveUsername] ?: ""
        )
    }

    suspend fun guardarLoginRecordado(username: String) {
        context.dataStorePreferencias.edit { p ->
            p[claveRecordar] = true
            p[claveUsername] = username
        }
    }

    suspend fun olvidarLogin() {
        context.dataStorePreferencias.edit { p ->
            p[claveRecordar] = false
            p[claveUsername] = ""
        }
    }
}
