package app.gamenative

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import com.winlator.container.ContainerManager

/**
 * Home-screen shortcut that starts the already-imported Galvan custom game.
 * If Galvan has not been set up yet, it opens the normal GameNative screen.
 */
class GalvanGameLauncher : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val gameId = findGalvanId()
        val intent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)

        if (gameId != null) {
            intent.action = "app.gamenative.LAUNCH_GAME"
            intent.putExtra("app_id", gameId)
            intent.putExtra("game_source", "CUSTOM_GAME")
        } else {
            Toast.makeText(
                this,
                "Galvan not found. Add the game folder as a Custom Game and play it once.",
                Toast.LENGTH_LONG,
            ).show()
        }

        startActivity(intent)
        finish()
    }

    private fun findGalvanId(): Int? = runCatching {
        ContainerManager(applicationContext).containers
            .firstOrNull { container ->
                container.id.startsWith("CUSTOM_GAME_") &&
                    (container.executablePath.contains("galvan", ignoreCase = true) ||
                        container.drives.contains("galvan", ignoreCase = true))
            }
            ?.id
            ?.removePrefix("CUSTOM_GAME_")
            ?.takeWhile { it.isDigit() }
            ?.toIntOrNull()
    }.getOrNull()
}
