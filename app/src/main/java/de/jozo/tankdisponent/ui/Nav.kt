package de.jozo.tankdisponent.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import de.jozo.tankdisponent.ui.screens.BeladungScreen
import de.jozo.tankdisponent.ui.screens.FahrerScreen
import de.jozo.tankdisponent.ui.screens.KarteScreen
import de.jozo.tankdisponent.ui.screens.MaroScreen
import de.jozo.tankdisponent.ui.screens.MenuScreen
import de.jozo.tankdisponent.ui.screens.StationScreen
import de.jozo.tankdisponent.ui.screens.StatistikScreen
import de.jozo.tankdisponent.ui.screens.TourPlanungScreen

@Composable
fun AppNav(vm: GameViewModel) {
    val tick = vm.tick.collectAsState().value
    val nav = rememberNavController()
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        if (vm.game == null || tick < 0) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Lade Spielstand…", color = MaterialTheme.colorScheme.primary)
            }
        } else {
            NavHost(navController = nav, startDestination = "menu") {
                composable("menu") { MenuScreen(vm, nav) }
                composable("maro") { MaroScreen(vm, nav) }
                composable("karte") { KarteScreen(vm, nav) }
                composable("fahrer") { FahrerScreen(vm, nav) }
                composable("tourplanung") { TourPlanungScreen(vm, nav) }
                composable("statistik") { StatistikScreen(vm, nav) }
                composable(
                    "station/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) { back ->
                    StationScreen(vm, back.arguments?.getInt("id") ?: -1, nav)
                }
                composable(
                    "beladung/{tourId}",
                    arguments = listOf(navArgument("tourId") { type = NavType.IntType })
                ) { back ->
                    BeladungScreen(vm, back.arguments?.getInt("tourId") ?: -1, nav)
                }
            }
        }
    }
}
