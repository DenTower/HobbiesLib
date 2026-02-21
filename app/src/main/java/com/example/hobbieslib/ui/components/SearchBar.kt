package com.example.hobbieslib.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.hobbieslib.ui.MediaViewModel

// Поле поиска
@Composable
fun SearchBar(vm: MediaViewModel) {

    Column {

        OutlinedTextField(

            // текст поля связан напрямую со state ViewModel
            value = vm.searchQuery,

            // каждый ввод символа обновляет state
            onValueChange = { vm.searchQuery = it },

            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),

            shape = RoundedCornerShape(12.dp)
        )
    }
}