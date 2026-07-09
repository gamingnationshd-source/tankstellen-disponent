package de.jozo.tankdisponent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import de.jozo.tankdisponent.ui.AppNav
import de.jozo.tankdisponent.ui.GameViewModel
import de.jozo.tankdisponent.ui.theme.TankTheme

class MainActivity : ComponentActivity() {

    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TankTheme {
                AppNav(vm)
            }
        }
    }

    override fun onPause() {
        super.onPause()
        vm.speichern()
    }
}
