package cat.institut.dam.contactes

import android.net.Uri

/**
 * ContactesRepository — l'estat compartit per totes les pantalles.
 *
 * És un `object`, de manera que MainActivity i ContacteDetallActivity veuen
 * sempre les mateixes dades: la llista de contactes, els favorits i les
 * fotografies que l'usuari ha triat de la galeria.
 */
object ContactesRepository {

    private val contactes = mutableListOf<Contacte>()
    private val favorits = mutableSetOf<Int>()
    private val fotos = mutableMapOf<Int, Uri>()

    /** La llista de contactes carregats (buida abans de la primera càrrega). */
    val llista: List<Contacte>
        get() = contactes

    /** Busca un contacte pel seu identificador; torna null si no hi és. */
    fun contacte(id: Int): Contacte? = contactes.firstOrNull { it.id == id }

    /** Substitueix la llista de contactes per la que s'acaba de carregar. */
    fun actualitza(novs: List<Contacte>) {
        contactes.clear()
        contactes.addAll(novs)
    }

    /** Indica si un contacte està marcat com a favorit. */
    fun esFavorit(id: Int): Boolean = favorits.contains(id)

    /** Marca o desmarca un favorit segons el valor indicat. */
    fun marcaFavorit(id: Int, favorit: Boolean) {
        if (favorit) favorits.add(id) else favorits.remove(id)
    }

    /** Canvia l'estat de favorit i torna el valor resultant. */
    fun alternaFavorit(id: Int): Boolean {
        if (!favorits.add(id)) favorits.remove(id)
        return favorits.contains(id)
    }

    /**
     * Filtra la llista pel nom, la ciutat o el correu. Amb el text buit
     * torna tots els contactes.
     */
    fun cerca(texte: String): List<Contacte> {
        val consulta = texte.trim()
        if (consulta.isEmpty()) return contactes.toList()
        return contactes.filter { contacte ->
            contacte.nom.contains(consulta, ignoreCase = true) ||
                contacte.ciutat.contains(consulta, ignoreCase = true) ||
                contacte.email.contains(consulta, ignoreCase = true)
        }
    }

    /** Desa la foto triada a la galeria per a un contacte. */
    fun desaFoto(id: Int, uri: Uri?) {
        if (uri == null) fotos.remove(id) else fotos[id] = uri
    }

    /** La foto triada per a un contacte, o null si encara no n'hi ha. */
    fun foto(id: Int): Uri? = fotos[id]
}
