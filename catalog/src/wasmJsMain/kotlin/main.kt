import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import androidx.navigation.ExperimentalBrowserHistoryApi
import androidx.navigation.bindToBrowserNavigation
import androidx.navigation.compose.rememberNavController
import com.gabrieldrn.carbon.catalog.Catalog
import com.gabrieldrn.carbon.catalog.di.appModule
import com.gabrieldrn.carbon.catalog.embed.renderEmbeddedDemo
import com.gabrieldrn.carbon.catalog.embed.requestedEmbedRoute
import kotlinx.browser.document
import org.koin.core.context.startKoin

fun main() {
    // When loaded with `?embed=<route>`, only render the minimal demo of that component (used by
    // the documentation website). Otherwise, render the full catalog.
    val embedRoute = requestedEmbedRoute()
    if (embedRoute != null) {
        renderEmbeddedDemo(embedRoute, onUnknownRoute = ::renderCatalog)
    } else {
        renderCatalog()
    }
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalBrowserHistoryApi::class)
private fun renderCatalog() {
    startKoin {
        modules(appModule())
    }

    val body = document.body ?: return
    ComposeViewport(body) {
        val navController = rememberNavController()
        Catalog(navController = navController)

        LaunchedEffect(Unit) {
            navController.bindToBrowserNavigation()
        }
    }
}
