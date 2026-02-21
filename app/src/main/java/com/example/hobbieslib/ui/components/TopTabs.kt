package com.example.hobbieslib.ui.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.hobbieslib.ui.MediaViewModel
import com.example.hobbieslib.ui.Tab

@Composable
fun TopTabs(vm: MediaViewModel) {

    // список названий вкладок
    val tabs = listOf("Все", "Книги", "Фильмы", "Сериалы")

    TabRow(
        selectedTabIndex = vm.selectedTab.ordinal,
        containerColor = MaterialTheme.colorScheme.surfaceVariant,

        // убираем линию под вкладками
        divider = {}
    ) {

        tabs.forEachIndexed { index, title ->

            Tab(
                selected = vm.selectedTab.ordinal == index,

                // меняем выбранную вкладку
                onClick = {
                    vm.selectedTab = Tab.entries.toTypedArray()[index]
                },

                text = { Text(title) }
            )
        }
    }
}