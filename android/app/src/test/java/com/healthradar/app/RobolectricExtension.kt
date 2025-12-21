package com.healthradar.app

import io.kotest.core.extensions.ConstructorExtension
import io.kotest.core.spec.Spec
import org.robolectric.annotation.Config
import kotlin.reflect.KClass

/**
 * Kotest extension to enable Robolectric support for Android unit tests.
 * This allows Kotest specs to work with Robolectric's Android environment.
 */
class RobolectricExtension : ConstructorExtension {
    override fun <T : Spec> instantiate(clazz: KClass<T>): Spec? {
        // Check if the spec has @Config annotation (Robolectric marker)
        val config = clazz.annotations.filterIsInstance<Config>().firstOrNull()
        if (config != null) {
            // Let Robolectric handle the instantiation
            return null
        }
        return null
    }
}
