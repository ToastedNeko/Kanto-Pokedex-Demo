/*
* Runs when the app starts up, before any screen shows to a user.
* Sets Coil--image loading--up for the entire app
*
* */

package com.puggles.pokedexdemo

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory

class PokedexApp : Application(), ImageLoaderFactory {
    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
        // ignore Github refreshing only for 5 minutes note
        // sprites don't change; saved copy will work offline
            .respectCacheHeaders(false)
            .build()
    }
}