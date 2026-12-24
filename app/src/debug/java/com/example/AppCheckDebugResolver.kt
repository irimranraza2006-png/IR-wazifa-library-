package com.example

import com.google.firebase.appcheck.AppCheckProviderFactory
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory

internal object AppCheckDebugResolver {
    fun debugFactoryOrNull(): AppCheckProviderFactory? =
        DebugAppCheckProviderFactory.getInstance()
}
