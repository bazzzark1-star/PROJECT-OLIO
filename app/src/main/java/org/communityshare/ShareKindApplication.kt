package org.communityshare

import android.app.Application
import org.communityshare.di.AppContainer

class ShareKindApplication : Application() {
    val appContainer = AppContainer()
}
