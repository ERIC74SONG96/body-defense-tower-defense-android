package com.example.myapplicationbodytd.utils

import android.app.Application
import android.content.Context
import android.util.Log

class ApplicationContextProvider : Application() {
    companion object {
        private var instance: ApplicationContextProvider? = null

        fun getContext(): ApplicationContextProvider {
            if (instance == null) {
                Log.e("ApplicationContextProvider", "Le contexte n'est pas initialisé !")
                throw IllegalStateException("Le contexte n'est pas initialisé. Assurez-vous que ApplicationContextProvider est déclaré dans le AndroidManifest.xml")
            }
            return instance!!
        }
    }

    override fun onCreate() {
        super.onCreate()
        Log.d("ApplicationContextProvider", "Initialisation du contexte")
        instance = this
    }
} 