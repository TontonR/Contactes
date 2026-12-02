package cat.institut.dam.contactes

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.AlarmClock
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.security.SecurityPermission

class ContacteDetallActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "extra_id"
        private const val REQUEST_FOTO = 200
    }

    private lateinit var ivFoto: ImageView
    private val filPrincipal = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detall)
        Finestres.aplica(this, findViewById(R.id.arrel))

        val id = intent.getIntExtra(EXTRA_ID, -1)
        val contacte = ContactesRepository.contacte(id)

        if (contacte == null){
            Toast.makeText(this, R.string.error_contacte, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        findViewById<TextView>(R.id.tvNom).text = contacte.nom
        findViewById<TextView>(R.id.tvCorreu).text = contacte.email
        findViewById<TextView>(R.id.tvTelefon).text = contacte.telefon
        findViewById<TextView>(R.id.tvAdreca).text = contacte.adrecaCompleta
        findViewById<TextView>(R.id.tvWeb).text = contacte.web

        val chkFavorite = findViewById<CheckBox>(R.id.chkFavorit)
        chkFavorite.isChecked = ContactesRepository.esFavorit(contacte.id)
        chkFavorite.setOnCheckedChangeListener { _, _ ->
            ContactesRepository.alternaFavorit(contacte.id)
        }

        ivFoto = findViewById(R.id.ivFoto)
        val fotoLocal = ContactesRepository.foto(contacte.id)
        if (fotoLocal != null){
            ivFoto.setImageURI(fotoLocal)
        } else {
            ivFoto.setImageResource(R.drawable.ic_contacte)
            Thread {
                val bitmap = ContactesService.baixaImatge(contacte.urlAvatar)
                if (bitmap != null){
                    filPrincipal.post { ivFoto.setImageBitmap(bitmap) }
                }
            }.start()
        }

        findViewById<Button>(R.id.btnTrucar).setOnClickListener {
            obreIntent(Intent(Intent.ACTION_DIAL, Uri.parse("tel:\${contacte.telefon}")))
        }

        findViewById<Button>(R.id.btnCorreu).setOnClickListener {
            obreIntent(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${contacte.email}")))
        }
        findViewById<Button>(R.id.btnMapa).setOnClickListener {
            val etiqueta = Uri.encode(contacte.nom)
            val uri = Uri.parse("geo:${contacte.latitud},${contacte.longitud}?q=${contacte.latitud},${contacte.longitud}($etiqueta)")
            obreIntent(Intent(Intent.ACTION_VIEW, uri))
        }
        findViewById<Button>(R.id.btnWeb).setOnClickListener {
            var web = contacte.web
            if (!web.startsWith("http")) web = "https://$web"
            obreIntent(Intent(Intent.ACTION_VIEW, Uri.parse(web)))
        }
        findViewById<Button>(R.id.btnAlarma).setOnClickListener {
            val alarma = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                putExtra(AlarmClock.EXTRA_HOUR, 9)
                putExtra(AlarmClock.EXTRA_MINUTES, 0)
                putExtra(AlarmClock.EXTRA_MESSAGE, getString(R.string.alarma_missatge, contacte.nom))
            }
            obreIntent(alarma)
        }
        findViewById<Button>(R.id.btnGaleria).setOnClickListener {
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

    private fun obreIntent(intent: Intent){
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, R.string.error_app_no_disponible, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_FOTO || resultCode != RESULT_OK) return
        val uri = data?.data ?: return
        try {
            contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
        } catch (_: SecurityException) {}
        val id = intent.getIntExtra(EXTRA_ID, -1)
        ContactesRepository.desaFoto(id, uri)
        ivFoto.setImageURI(uri)
    }
}