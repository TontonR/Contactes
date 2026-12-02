package cat.institut.dam.contactes

import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ContacteDetallActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "extra_id"
    }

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
        findViewById<TextView>(R.id.tvWeb).text = contacte.email
    }
}