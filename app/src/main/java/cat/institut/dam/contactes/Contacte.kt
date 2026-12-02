package cat.institut.dam.contactes

import org.json.JSONObject

/**
 * Contacte — el model de dades d'un contacte de l'agenda.
 *
 * Els noms de les propietats són en català; la conversió des del JSON del
 * servidor (en anglès) es fa al `companion object`.
 */
data class Contacte(
    val id: Int,
    val nom: String,
    val username: String,
    val email: String,
    val telefon: String,
    val web: String,
    val carrer: String,
    val ciutat: String,
    val codiPostal: String,
    val latitud: Double,
    val longitud: Double
) {

    /** Les inicials de fins a dues paraules del nom (per al cercle de la fila). */
    val inicials: String
        get() = nom.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .map { it.first().uppercaseChar() }
            .joinToString("")

    /** Carrer, codi postal i ciutat en una sola línia. */
    val adrecaCompleta: String
        get() = listOf(carrer, "$codiPostal $ciutat")
            .filter { it.isNotBlank() }
            .joinToString(", ")

    /** Adreça de la imatge del contacte a la xarxa. */
    val urlAvatar: String
        get() = "https://i.pravatar.cc/300?u=$username"

    companion object {

        /**
         * Converteix un objecte JSON del servidor en un [Contacte].
         * El JSON té objectes niuats: address i, dins seu, geo.
         */
        fun desDeJson(json: JSONObject): Contacte {
            val adreca = json.getJSONObject("address")
            val geo = adreca.optJSONObject("geo") ?: JSONObject()
            return Contacte(
                id = json.getInt("id"),
                nom = json.getString("name"),
                username = json.optString("username"),
                email = json.optString("email"),
                telefon = json.optString("phone"),
                web = json.optString("website"),
                carrer = adreca.optString("street"),
                ciutat = adreca.optString("city"),
                codiPostal = adreca.optString("zipcode"),
                latitud = geo.optString("lat").toDoubleOrNull() ?: 0.0,
                longitud = geo.optString("lng").toDoubleOrNull() ?: 0.0
            )
        }
    }
}
