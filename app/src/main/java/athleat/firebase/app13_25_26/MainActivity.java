package athleat.firebase.app13_25_26;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "preferencies_app13";
    private static final String KEY_NOM = "nom";
    private static final String KEY_COGNOM = "cognom";
    private static final String KEY_DNI = "dni";
    private static final String KEY_EMAIL = "email";

    private TextInputEditText etNom;
    private TextInputEditText etCognom;
    private TextInputEditText etDni;
    private TextInputEditText etEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        etNom = findViewById(R.id.etNom);
        etCognom = findViewById(R.id.etCognom);
        etDni = findViewById(R.id.etDni);
        etEmail = findViewById(R.id.etEmail);

        Button btnGuardar = findViewById(R.id.btnGuardar);
        Button btnRecuperar = findViewById(R.id.btnRecuperar);
        Button btnSegona = findViewById(R.id.btnSegonaPantalla);
        Button btnTancar = findViewById(R.id.btnTancar);

        btnGuardar.setOnClickListener(v -> guardarPreferencies());
        btnRecuperar.setOnClickListener(v -> recuperarPreferencies());
        btnSegona.setOnClickListener(v -> obrirSegonaPantalla());
        btnTancar.setOnClickListener(v -> finishAffinity());

        recuperarPreferencies();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_save) {
            guardarPreferencies();
            return true;
        } else if (itemId == R.id.action_load) {
            recuperarPreferencies();
            return true;
        } else if (itemId == R.id.action_second) {
            obrirSegonaPantalla();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void guardarPreferencies() {
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        preferences.edit()
                .putString(KEY_NOM, textOf(etNom))
                .putString(KEY_COGNOM, textOf(etCognom))
                .putString(KEY_DNI, textOf(etDni))
                .putString(KEY_EMAIL, textOf(etEmail))
                .apply();
        Toast.makeText(this, R.string.msg_saved_prefs, Toast.LENGTH_SHORT).show();
    }

    private void recuperarPreferencies() {
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        etNom.setText(preferences.getString(KEY_NOM, ""));
        etCognom.setText(preferences.getString(KEY_COGNOM, ""));
        etDni.setText(preferences.getString(KEY_DNI, ""));
        etEmail.setText(preferences.getString(KEY_EMAIL, ""));
    }

    private void obrirSegonaPantalla() {
        startActivity(new Intent(this, SecondActivity.class));
    }

    private String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}