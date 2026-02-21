package com.example.hobbieslib.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.hobbieslib.data.db.MediaItem
import com.example.hobbieslib.data.db.symbol

// Карточка - элемент списка
@Composable
fun MediaCard(
    item: MediaItem,   // объект данных, который нужно показать
    onClick: () -> Unit // callback при нажатии на карточку
) {

    // Card — Material контейнер с фоном, границей и кликом
    Card(
        modifier = Modifier
            .padding(horizontal = 10.dp, vertical = 6.dp) // внешний отступ
            .fillMaxWidth(), // ширина = вся строка

        // Цвет карточки из темы приложения
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),

        // убираем тень
        elevation = CardDefaults.cardElevation(0.dp),

        // граница карточки
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline
        ),

        // обработчик нажатия
        onClick = onClick
    ) {

        // Row — горизонтальный контейнер
        Row(
            Modifier
                .padding(12.dp)
                .fillMaxWidth(),

            // выравнивание по вертикали
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Column занимает всё свободное место
            Column(
                modifier = Modifier.weight(1f)
            ) {

                // Заголовок
                Text(
                    item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                // Статус
                Text("Статус: ${item.status.symbol()}")

                // ?.let — показать текст только если progress != null
                item.progress?.let {
                    Text("Остановился на: $it")
                }

                // рейтинг если есть
                item.rating?.let {
                    Text("Оценка: " + "⭐".repeat(it))
                }

                // комментарий если есть
                item.comment?.let {
                    Text(it)
                }
            }

            // расстояние между текстом и картинкой
            Spacer(Modifier.width(12.dp))

            /**
             * AsyncImage — загрузка изображения асинхронно.
             * Не блокирует UI поток.
             */
            AsyncImage(
                model = item.imageUri,
                contentDescription = null,
                modifier = Modifier
                    .width(80.dp)
                    .height(120.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        }
    }
}