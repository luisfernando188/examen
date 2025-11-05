package com.example.examen

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.content.Intent.FLAG_ACTIVITY_NEW_TASK
class MusicWidgetProvider : AppWidgetProvider() {

    // Se llama cuando hay que actualizar el widget
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // Actualiza cada widget que el usuario tenga en su pantalla
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    // Nuestra función para configurar los botones
    // Nuestra función para configurar los botones
    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        // 1. Obtiene el layout del widget
        val views = RemoteViews(context.packageName, R.layout.widget_layout)

        // 2. Configura el clic para el botón Play/Pause
        val playPauseIntent = Intent(context, PlaybackService::class.java).apply {
            action = "ACTION_PLAY_PAUSE"
        }
        val playPausePendingIntent = PendingIntent.getService(
            context, 0, playPauseIntent, PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.btnWidgetPlayPause, playPausePendingIntent)

        // 3. Configura el clic para el botón Stop
        val stopIntent = Intent(context, PlaybackService::class.java).apply {
            action = "ACTION_STOP"
        }
        val stopPendingIntent = PendingIntent.getService(
            context, 1, stopIntent, PendingIntent.FLAG_IMMUTABLE
        )
        views.setOnClickPendingIntent(R.id.btnWidgetStop, stopPendingIntent)

        // --- ESTE ES EL CÓDIGO CORREGIDO QUE FALTABA ---
        // 4. Configura el clic para que el ícono/título abran la app

        // 4.1. Crea un Intent para abrir MainActivity
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = FLAG_ACTIVITY_NEW_TASK // Necesario para iniciar una Activity desde un widget
        }

        // 4.2. Crea el PendingIntent
        val openAppPendingIntent = PendingIntent.getActivity(
            context, 2, openAppIntent, PendingIntent.FLAG_IMMUTABLE
        )

        // 4.3. Asigna este clic al ícono Y al título del widget
        views.setOnClickPendingIntent(R.id.ivWidgetIcon, openAppPendingIntent)
        views.setOnClickPendingIntent(R.id.tvWidgetSongTitle, openAppPendingIntent)
        // --- FIN DEL CÓDIGO CORREGIDO ---


        // 5. Le dice al manager que aplique los cambios al widget
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }
}