package cat.institut.dam.contactes

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

/**
 * ContactesService — d'on surten les dades.
 *
 * Fa la petició HTTP al servidor, llegeix la còpia local dels assets, passa
 * el JSON a [Contacte] i baixa les imatges. Tots els mètodes que fan xarxa
 * s'han de cridar fora del fil principal.
 */
object ContactesService {

    const val URL_CONTACTES = "https://jsonplaceholder.typicode.com/users"

    private const val TEMPS_ESPERA = 8000

    /**
     * Fa la petició HTTP i torna la llista de contactes del servidor.
     * Llança una excepció si el servidor no respon correctament.
     */
    fun desDeXarxa(): List<Contacte> {
        val connexio = URL(URL_CONTACTES).openConnection() as HttpURLConnection
        try {
            connexio.requestMethod = "GET"
            connexio.connectTimeout = TEMPS_ESPERA
            connexio.readTimeout = TEMPS_ESPERA

            if (connexio.responseCode != HttpURLConnection.HTTP_OK) {
                throw IllegalStateException("El servidor ha respost amb ${connexio.responseCode}")
            }

            val text = connexio.inputStream.bufferedReader().use { it.readText() }
            return parseja(text)
        } finally {
            connexio.disconnect()
        }
    }

    /** Llegeix la còpia local `assets/contactes.json` i en torna la llista. */
    fun desDeRecurs(context: Context): List<Contacte> {
        val text = context.assets.open("contactes.json").bufferedReader().use { it.readText() }
        return parseja(text)
    }

    /** Converteix el text JSON (un array d'objectes) en una llista de contactes. */
    fun parseja(text: String): List<Contacte> {
        val array = JSONArray(text)
        val contactes = mutableListOf<Contacte>()
        for (i in 0 until array.length()) {
            contactes.add(Contacte.desDeJson(array.getJSONObject(i)))
        }
        return contactes
    }

    /** Baixa una imatge de la xarxa; torna null si no se n'ha pogut baixar. */
    fun baixaImatge(url: String): Bitmap? {
        val connexio = URL(url).openConnection() as HttpURLConnection
        return try {
            connexio.connectTimeout = TEMPS_ESPERA
            connexio.readTimeout = TEMPS_ESPERA
            if (connexio.responseCode != HttpURLConnection.HTTP_OK) return null
            BitmapFactory.decodeStream(connexio.inputStream)
        } catch (e: Exception) {
            null
        } finally {
            connexio.disconnect()
        }
    }
}
