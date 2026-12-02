package cat.institut.dam.contactes

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/**
 * MainActivity — la llista de contactes.
 *
 * Carrega les dades (xarxa i, si no hi ha, la còpia local), les mostra al
 * RecyclerView, les filtra amb el cercador i obre la fitxa del contacte.
 */
class MainActivity : AppCompatActivity() {

    companion object {
        /** Codi de la petició de permís de notificacions. */
        private const val REQUEST_NOTIFICACIONS = 100
    }

    private lateinit var etCerca: EditText
    private lateinit var btnActualitza: Button
    private lateinit var pbCarga: ProgressBar
    private lateinit var txtBuit: TextView
    private lateinit var txtAvis: TextView
    private lateinit var rvContactes: RecyclerView

    private lateinit var adapter: ContacteAdapter

    private val filPrincipal = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        Finestres.aplica(this, findViewById<View>(R.id.arrel))

        etCerca = findViewById(R.id.etCerca)
        btnActualitza = findViewById(R.id.btnActualitza)
        pbCarga = findViewById(R.id.pbCarga)
        txtBuit = findViewById(R.id.txtBuit)
        txtAvis = findViewById(R.id.txtAvis)
        txtAvis.setText(R.string.avis_dades_locals)
        rvContactes = findViewById(R.id.rvContactes)

        // L'adapter del RecyclerView, amb els dos callbacks.
        adapter = ContacteAdapter(
            onContacteClick = { contacte -> obreDetall(contacte) },
            onFavoritClick = { contacte -> ContactesRepository.alternaFavorit(contacte.id) }
        )
        rvContactes.layoutManager = LinearLayoutManager(this)
        rvContactes.adapter = adapter

        // El cercador filtra la llista a cada tecla.
        etCerca.doAfterTextChanged { text ->
            mostraLlista(text?.toString().orEmpty())
        }

        // El botó torna a carregar els contactes.
        btnActualitza.setOnClickListener { carrega() }

        carrega()
    }

    override fun onResume() {
        super.onResume()
        // En tornar de la fitxa, refresquem els favorits.
        if (::adapter.isInitialized && ContactesRepository.llista.isNotEmpty()) {
            mostraLlista(etCerca.text?.toString().orEmpty())
        }
    }

    /**
     * Carrega els contactes.
     *
     * La petició HTTP es fa en un fil de segon pla i el resultat torna al
     * fil principal amb el Handler. Si no hi ha xarxa, es mostra la còpia
     * local amb l'avís corresponent.
     */
    private fun carrega() {
        btnActualitza.isEnabled = false
        pbCarga.visibility = View.VISIBLE
        txtAvis.visibility = View.GONE

        Thread {
            var contactes: List<Contacte> = try {
                ContactesService.desDeXarxa()
            } catch (e: Exception) {
                emptyList()
            }

            val sonLocals = contactes.isEmpty()
            if (sonLocals) {
                contactes = try {
                    ContactesService.desDeRecurs(applicationContext)
                } catch (e: Exception) {
                    emptyList()
                }
            }

            filPrincipal.post {
                pbCarga.visibility = View.GONE
                btnActualitza.isEnabled = true

                if (contactes.isEmpty()) {
                    Toast.makeText(this, R.string.error_carrega, Toast.LENGTH_LONG).show()
                    return@post
                }

                ContactesRepository.actualitza(contactes)
                txtAvis.visibility = if (sonLocals) View.VISIBLE else View.GONE
                mostraLlista(etCerca.text?.toString().orEmpty())

                // El permís es demana després de carregar les dades.
                demanaPermisNotificacions()
                if (potNotificar()) {
                    Notificacions.mostra(this, contactes.size)
                }
            }
        }.start()
    }

    /** Pinta la llista filtrada pel text del cercador. */
    private fun mostraLlista(texte: String) {
        val filtrats = ContactesRepository.cerca(texte)
        adapter.actualitza(filtrats)

        if (filtrats.isEmpty()) {
            txtBuit.setText(if (texte.isBlank()) R.string.txt_buit else R.string.txt_buit_cerca)
            txtBuit.visibility = View.VISIBLE
        } else {
            txtBuit.visibility = View.GONE
        }
    }

    /** Obre la fitxa del contacte amb un Intent explícit que porta l'id. */
    private fun obreDetall(contacte: Contacte) {
        val intent = Intent(this, ContacteDetallActivity::class.java)
        intent.putExtra(ContacteDetallActivity.EXTRA_ID, contacte.id)
        startActivity(intent)
    }

    /** Indica si l'app pot mostrar notificacions. */
    private fun potNotificar(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return NotificationManagerCompat.from(this).areNotificationsEnabled()
        }
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * A partir d'Android 13 (API 33) cal demanar permís en temps d'execució
     * per poder mostrar notificacions. En versions anteriors el permís no
     * existeix i no cal demanar-lo.
     */
    private fun demanaPermisNotificacions() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val permissio = Manifest.permission.POST_NOTIFICATIONS
        if (ContextCompat.checkSelfPermission(this, permissio) == PackageManager.PERMISSION_GRANTED) {
            return
        }
        requestPermissions(arrayOf(permissio), REQUEST_NOTIFICACIONS)
    }

    /**
     * Resposta de l'usuari a la petició de permís: si el concedeix, es
     * mostra la notificació; si el denega, s'avisa i l'app continua igual.
     */
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_NOTIFICACIONS) {
            val concedit = grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            if (concedit) {
                Notificacions.mostra(this, ContactesRepository.llista.size)
            } else {
                // Avisa l'usuari que no es mostraran notificacions.
                Toast.makeText(this, R.string.permis_denegada, Toast.LENGTH_LONG).show()
            }
        }
    }
}
