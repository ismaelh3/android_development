package hu.ait.ostrovu

import android.app.Application
import hu.ait.ostrovu.data.OstrovuDatabase


class MainApplication : Application() {
    // Using by lazy so the database is only created when it's first accessed
    val database by lazy { OstrovuDatabase.getDatabase(this) }
}
