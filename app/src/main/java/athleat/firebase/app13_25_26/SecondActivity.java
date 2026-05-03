package athleat.firebase.app13_25_26;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class SecondActivity extends AppCompatActivity {

    private static final String FILE_NAME = "dades_alumnes.txt";

    private TextInputEditText etAdreca;
    private TextInputEditText etCodiPostal;
    private TextInputEditText etPoblacio;
    private Spinner spEstudis;
    private TextInputEditText etEscola;
    private TextInputEditText etEstatura;
    private RadioGroup rgTreball;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        etAdreca = findViewById(R.id.etAdreca);
        etCodiPostal = findViewById(R.id.etCodiPostal);
        etPoblacio = findViewById(R.id.etPoblacio);
        spEstudis = findViewById(R.id.spEstudis);
        etEscola = findViewById(R.id.etEscola);
        etEstatura = findViewById(R.id.etEstatura);
        rgTreball = findViewById(R.id.rgTreball);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this,
                R.array.estudis_items,
                android.R.layout.simple_spinner_item
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEstudis.setAdapter(adapter);

        Button btnGuardar = findViewById(R.id.btnGuardar);
        Button btnRecuperar = findViewById(R.id.btnRecuperar);
        Button btnPrimera = findViewById(R.id.btnPrimeraPantalla);

        btnGuardar.setOnClickListener(v -> guardarFitxer());
        btnRecuperar.setOnClickListener(v -> recuperarFitxer());
        btnPrimera.setOnClickListener(v -> tornarPrimeraPantalla());

        recuperarFitxer();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_second, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_save) {
            guardarFitxer();
            return true;
        } else if (itemId == R.id.action_load) {
            recuperarFitxer();
            return true;
        } else if (itemId == R.id.action_first) {
            tornarPrimeraPantalla();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void guardarFitxer() {
        String contingut = buildFileContent();

        try (FileOutputStream fos = openFileOutput(FILE_NAME, MODE_PRIVATE)) {
            fos.write(contingut.getBytes(StandardCharsets.UTF_8));
            Toast.makeText(this, R.string.msg_saved_file, Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, getString(R.string.msg_error_saving, e.getMessage()), Toast.LENGTH_LONG).show();
        }
    }

    private void recuperarFitxer() {
        try (FileInputStream fis = openFileInput(FILE_NAME);
             BufferedReader reader = new BufferedReader(new InputStreamReader(fis, StandardCharsets.UTF_8))) {
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line).append('\n');
            }
            applyFileContent(builder.toString());
        } catch (IOException e) {
            Toast.makeText(this, R.string.msg_no_file_yet, Toast.LENGTH_SHORT).show();
        }
    }

    private String buildFileContent() {
        StringBuilder builder = new StringBuilder();
        appendLine(builder, "adreca", textOf(etAdreca));
        appendLine(builder, "codiPostal", textOf(etCodiPostal));
        appendLine(builder, "poblacio", textOf(etPoblacio));
        appendLine(builder, "estudis", selectedSpinnerValue());
        appendLine(builder, "escola", textOf(etEscola));
        appendLine(builder, "estatura", textOf(etEstatura));
        appendLine(builder, "treball", selectedTreball());
        return builder.toString();
    }

    private void applyFileContent(String content) {
        String[] lines = content.split("\\r?\\n");
        for (String line : lines) {
            int separator = line.indexOf('=');
            if (separator <= 0) {
                continue;
            }
            String key = line.substring(0, separator);
            String value = line.substring(separator + 1);
            switch (key) {
                case "adreca":
                    etAdreca.setText(value);
                    break;
                case "codiPostal":
                    etCodiPostal.setText(value);
                    break;
                case "poblacio":
                    etPoblacio.setText(value);
                    break;
                case "estudis":
                    selectSpinnerValue(value);
                    break;
                case "escola":
                    etEscola.setText(value);
                    break;
                case "estatura":
                    etEstatura.setText(value);
                    break;
                case "treball":
                    selectTreball(value);
                    break;
                default:
                    break;
            }
        }
    }

    private void appendLine(StringBuilder builder, String key, String value) {
        builder.append(key).append('=').append(value == null ? "" : value).append('\n');
    }

    private String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }

    private String selectedSpinnerValue() {
        Object selectedItem = spEstudis.getSelectedItem();
        return selectedItem == null ? "" : selectedItem.toString();
    }

    private void selectSpinnerValue(String value) {
        ArrayAdapter<?> adapter = (ArrayAdapter<?>) spEstudis.getAdapter();
        if (adapter == null) {
            return;
        }
        for (int i = 0; i < adapter.getCount(); i++) {
            Object item = adapter.getItem(i);
            if (item != null && item.toString().equals(value)) {
                spEstudis.setSelection(i);
                return;
            }
        }
    }

    private String selectedTreball() {
        int checkedId = rgTreball.getCheckedRadioButtonId();
        if (checkedId == R.id.rbSi) {
            return getString(R.string.treball_si);
        }
        if (checkedId == R.id.rbNo) {
            return getString(R.string.treball_no);
        }
        return "";
    }

    private void selectTreball(String value) {
        if (getString(R.string.treball_si).equalsIgnoreCase(value) || "Si".equalsIgnoreCase(value)) {
            rgTreball.check(R.id.rbSi);
        } else if (getString(R.string.treball_no).equalsIgnoreCase(value) || "No".equalsIgnoreCase(value)) {
            rgTreball.check(R.id.rbNo);
        } else {
            rgTreball.clearCheck();
        }
    }

    private void tornarPrimeraPantalla() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}

