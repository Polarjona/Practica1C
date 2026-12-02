package cat.institut.dam.contactes

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/**
 * Notificacions — el canal i la notificació de «contactes carregats».
 *
 * A partir d'Android 8 tota notificació ha de pertànyer a un canal, i a
 * partir d'Android 13 cal el permís POST_NOTIFICATIONS.
 */
object Notificacions {

    private const val CANAL_ID = "contactes_carregats"
    private const val ID_NOTIFICACIO = 1

    /** Crea el canal de notificacions (es pot cridar més d'un cop). */
    fun creaCanal(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val canal = NotificationChannel(
            CANAL_ID,
            context.getString(R.string.canal_notificacions),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    /**
     * Mostra la notificació amb el nombre de contactes. Si l'usuari ha
     * denegat el permís, no es mostra res i l'app continua funcionant.
     */
    fun mostra(context: Context, quantitat: Int) {
        val gestor = NotificationManagerCompat.from(context)
        if (!gestor.areNotificationsEnabled()) return

        creaCanal(context)

        val notificacio = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(R.drawable.ic_notificacio)
            .setContentTitle(context.getString(R.string.notificacio_titol))
            .setContentText(context.getString(R.string.notificacio_text, quantitat))
            .setAutoCancel(true)
            .build()

        try {
            gestor.notify(ID_NOTIFICACIO, notificacio)
        } catch (e: SecurityException) {
            // El permís pot haver-se revocat: l'app ha de continuar igualment.
        }
    }
}
