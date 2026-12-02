package cat.institut.dam.contactes

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.AlarmClock
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * ContacteDetallActivity — la fitxa d'un contacte.
 *
 * Rep només l'identificador de l'Intent i busca la resta de dades al
 * ContactesRepository. Des d'aquí s'obren altres aplicacions del sistema
 * amb Intents implícits.
 */
class ContacteDetallActivity : AppCompatActivity() {

    companion object {
        /** Clau de l'extra que transporta l'id del contacte. */
        const val EXTRA_ID = "extra_id"

        private const val REQUEST_FOTO = 200
    }

    private lateinit var ivFoto: ImageView
    private lateinit var tvNom: TextView
    private lateinit var tvEmail: TextView
    private lateinit var tvTelefon: TextView
    private lateinit var tvAdreca: TextView
    private lateinit var tvWeb: TextView
    private lateinit var chkFavorit: CheckBox
    private lateinit var btnTrucar: Button
    private lateinit var btnCorreu: Button
    private lateinit var btnMapa: Button
    private lateinit var btnWeb: Button
    private lateinit var btnAlarma: Button
    private lateinit var btnGaleria: Button

    private val filPrincipal = Handler(Looper.getMainLooper())

    private var contacteId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detall)
        Finestres.aplica(this, findViewById<View>(R.id.arrel))

        ivFoto = findViewById(R.id.ivFoto)
        tvNom = findViewById(R.id.tvNom)
        tvEmail = findViewById(R.id.tvEmail)
        tvTelefon = findViewById(R.id.tvTelefon)
        tvAdreca = findViewById(R.id.tvAdreca)
        tvWeb = findViewById(R.id.tvWeb)
        chkFavorit = findViewById(R.id.chkFavorit)
        btnTrucar = findViewById(R.id.btnTrucar)
        btnCorreu = findViewById(R.id.btnCorreu)
        btnMapa = findViewById(R.id.btnMapa)
        btnWeb = findViewById(R.id.btnWeb)
        btnAlarma = findViewById(R.id.btnAlarma)
        btnGaleria = findViewById(R.id.btnGaleria)

        contacteId = intent.getIntExtra(EXTRA_ID, -1)
        val contacte = ContactesRepository.contacte(contacteId)
        if (contacte == null) {
            Toast.makeText(this, R.string.error_contacte, Toast.LENGTH_LONG).show()
            finish()
            return
        }

        mostra(contacte)
        carregaFoto(contacte)
        configuraBotons(contacte)
    }

    /** Posa les dades del contacte a la pantalla. */
    private fun mostra(contacte: Contacte) {
        tvNom.text = contacte.nom
        tvEmail.text = contacte.email
        tvTelefon.text = contacte.telefon
        tvAdreca.text = contacte.adrecaCompleta
        tvWeb.text = contacte.web

        chkFavorit.setOnCheckedChangeListener(null)
        chkFavorit.isChecked = ContactesRepository.esFavorit(contacte.id)
        chkFavorit.setOnCheckedChangeListener { _, marcat ->
            ContactesRepository.marcaFavorit(contacte.id, marcat)
        }
    }

    /**
     * Mostra la foto triada per l'usuari o, si no n'hi ha, baixa l'avatar
     * del contacte en un fil de segon pla.
     */
    private fun carregaFoto(contacte: Contacte) {
        val fotoTriada = ContactesRepository.foto(contacte.id)
        if (fotoTriada != null) {
            ivFoto.setImageURI(fotoTriada)
            return
        }

        ivFoto.setImageResource(R.drawable.ic_contacte)
        Thread {
            val bitmap = ContactesService.baixaImatge(contacte.urlAvatar)
            if (bitmap != null) {
                filPrincipal.post { ivFoto.setImageBitmap(bitmap) }
            }
        }.start()
    }

    /** Connecta els sis botons amb els Intents implícits corresponents. */
    private fun configuraBotons(contacte: Contacte) {
        btnTrucar.setOnClickListener {
            obre(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${contacte.telefon}")))
        }

        btnCorreu.setOnClickListener {
            obre(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${contacte.email}")))
        }

        btnMapa.setOnClickListener {
            val etiqueta = Uri.encode(contacte.nom)
            obre(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(
                        "geo:${contacte.latitud},${contacte.longitud}" +
                            "?q=${contacte.latitud},${contacte.longitud}($etiqueta)"
                    )
                )
            )
        }

        btnWeb.setOnClickListener {
            var web = contacte.web
            if (!web.startsWith("http")) web = "https://$web"
            obre(Intent(Intent.ACTION_VIEW, Uri.parse(web)))
        }

        btnAlarma.setOnClickListener {
            val alarma = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, 9)
                putExtra(AlarmClock.EXTRA_MINUTES, 0)
                putExtra(
                    AlarmClock.EXTRA_MESSAGE,
                    getString(R.string.alarma_missatge, contacte.nom)
                )
            }
            obre(alarma)
        }

        btnGaleria.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
                addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                )
            }
            startActivityForResult(intent, REQUEST_FOTO)
        }
    }

    /** Obre una altra aplicació i avisa si no n'hi ha cap de disponible. */
    private fun obre(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_app_no_disponible, Toast.LENGTH_LONG).show()
        }
    }

    /** Resultat del selector de fotos: es desa la URI i es mostra la imatge. */
    @Deprecated("El projecte base fa servir startActivityForResult")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_FOTO || resultCode != RESULT_OK) return
        val uri = data?.data ?: return

        try {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (e: SecurityException) {
            // Alguns selectors no concedeixen un permís persistent.
        }

        ContactesRepository.desaFoto(contacteId, uri)
        ivFoto.setImageURI(uri)
    }
}
