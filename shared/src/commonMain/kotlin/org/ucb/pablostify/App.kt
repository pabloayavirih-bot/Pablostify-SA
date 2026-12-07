package org.ucb.pablostify

import androidx.compose.runtime.*
import org.koin.compose.viewmodel.koinViewModel
import org.ucb.pablostify.music.presentation.screen.*
import org.ucb.pablostify.music.presentation.viewmodel.MusicViewModel

@Composable
fun App(requestNotifications: () -> Unit = {}, changeLanguage: (String) -> Unit = {}, importMusic: () -> Unit = {}, importing: Boolean = false) {
    val vm: MusicViewModel = koinViewModel()
    val state by vm.state.collectAsState()
    val appearanceStore = org.koin.compose.koinInject<org.ucb.pablostify.music.domain.repository.AppearanceStore>()
    var appearance by remember { mutableStateOf(appearanceStore.read()) }
    PabloTheme(appearance, { appearance=it; appearanceStore.save(it) }) { MusicScreen(state, vm::onEvent, requestNotifications, changeLanguage, importMusic, importing) }
}
