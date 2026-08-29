package com.example.juegoroles;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Spinner spEqA1, spEqA2, spEqA3, spEqA4;
    private EditText etEqA1, etEqA2, etEqA3, etEqA4;
    private Spinner spEqB1, spEqB2, spEqB3, spEqB4;
    private EditText etEqB1, etEqB2, etEqB3, etEqB4;
    private Button btnConfirmarA, btnConfirmarB, btnComenzar;

    private final String[] opciones = {"Guerrero", "Mago", "Místico"};

    private Equipo equipoAConfirmado = null;
    private Equipo equipoBConfirmado = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        vincularVistas();
        configurarSpinners();
        actualizarEstadoBotonComenzar();

        btnConfirmarA.setOnClickListener(v -> {
            Equipo equipoA = crearEquipo("Equipo A",
                    new Spinner[]{spEqA1, spEqA2, spEqA3, spEqA4},
                    new EditText[]{etEqA1, etEqA2, etEqA3, etEqA4});

            if (validarComposicion(equipoA)) {
                equipoAConfirmado = equipoA;
                Toast.makeText(this, "✅ Equipo A confirmado", Toast.LENGTH_SHORT).show();
                setEquipoHabilitado(false, spEqA1, spEqA2, spEqA3, spEqA4, etEqA1, etEqA2, etEqA3, etEqA4);
                btnConfirmarA.setEnabled(false);
            } else {
                equipoAConfirmado = null;
                Toast.makeText(this, "El Equipo A debe tener: 2 Guerreros, 1 Mago y 1 Místico", Toast.LENGTH_LONG).show();
            }
            actualizarEstadoBotonComenzar();
        });

        btnConfirmarB.setOnClickListener(v -> {
            Equipo equipoB = crearEquipo("Equipo B",
                    new Spinner[]{spEqB1, spEqB2, spEqB3, spEqB4},
                    new EditText[]{etEqB1, etEqB2, etEqB3, etEqB4});

            if (validarComposicion(equipoB)) {
                equipoBConfirmado = equipoB;
                Toast.makeText(this, "✅ Equipo B confirmado", Toast.LENGTH_SHORT).show();
                setEquipoHabilitado(false, spEqB1, spEqB2, spEqB3, spEqB4, etEqB1, etEqB2, etEqB3, etEqB4);
                btnConfirmarB.setEnabled(false);
            } else {
                equipoBConfirmado = null;
                Toast.makeText(this, "El Equipo B debe tener: 2 Guerreros, 1 Mago y 1 Místico", Toast.LENGTH_LONG).show();
            }
            actualizarEstadoBotonComenzar();
        });

        btnComenzar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CombateActivity.class);
            intent.putExtra("EQUIPO_A", equipoAConfirmado);
            intent.putExtra("EQUIPO_B", equipoBConfirmado);
            startActivity(intent);
        });
    }

    private void vincularVistas() {
        spEqA1 = findViewById(R.id.spEqA1);
        spEqA2 = findViewById(R.id.spEqA2);
        spEqA3 = findViewById(R.id.spEqA3);
        spEqA4 = findViewById(R.id.spEqA4);

        etEqA1 = findViewById(R.id.etEqA1);
        etEqA2 = findViewById(R.id.etEqA2);
        etEqA3 = findViewById(R.id.etEqA3);
        etEqA4 = findViewById(R.id.etEqA4);

        spEqB1 = findViewById(R.id.spEqB1);
        spEqB2 = findViewById(R.id.spEqB2);
        spEqB3 = findViewById(R.id.spEqB3);
        spEqB4 = findViewById(R.id.spEqB4);

        etEqB1 = findViewById(R.id.etEqB1);
        etEqB2 = findViewById(R.id.etEqB2);
        etEqB3 = findViewById(R.id.etEqB3);
        etEqB4 = findViewById(R.id.etEqB4);

        btnConfirmarA = findViewById(R.id.btnConfirmarA);
        btnConfirmarB = findViewById(R.id.btnConfirmarB);
        btnComenzar = findViewById(R.id.btnComenzar);
    }

    private void configurarSpinners() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opciones);
        Spinner[] spinners = {spEqA1, spEqA2, spEqA3, spEqA4, spEqB1, spEqB2, spEqB3, spEqB4};
        for (Spinner sp : spinners) {
            sp.setAdapter(adapter);
        }
    }

    private Equipo crearEquipo(String nombre, Spinner[] spinners, EditText[] edits) {
        Equipo eq = new Equipo(nombre);
        for (int i = 0; i < 4; i++) {
            String tipo = spinners[i].getSelectedItem().toString();
            String nom = edits[i].getText().toString().trim();
            if (nom.isEmpty()) {
                nom = tipo + " " + (i + 1);
            }

            switch (tipo) {
                case "Guerrero":
                    eq.agregarPersonaje(new Guerrero(nom));
                    break;
                case "Mago":
                    eq.agregarPersonaje(new Mago(nom));
                    break;
                case "Místico":
                    eq.agregarPersonaje(new Mistico(nom));
                    break;
            }
        }
        return eq;
    }

    private boolean validarComposicion(Equipo eq) {
        int g = 0, m = 0, mis = 0;
        for (Personaje p : eq.getPersonajes()) {
            if (p instanceof Guerrero) g++;
            else if (p instanceof Mago) m++;
            else if (p instanceof Mistico) mis++;
        }
        return (g == 2 && m == 1 && mis == 1);
    }

    private void setEquipoHabilitado(boolean habilitado, Spinner s1, Spinner s2, Spinner s3, Spinner s4,
                                     EditText e1, EditText e2, EditText e3, EditText e4) {
        s1.setEnabled(habilitado);
        s2.setEnabled(habilitado);
        s3.setEnabled(habilitado);
        s4.setEnabled(habilitado);
        e1.setEnabled(habilitado);
        e2.setEnabled(habilitado);
        e3.setEnabled(habilitado);
        e4.setEnabled(habilitado);
    }

    private void actualizarEstadoBotonComenzar() {
        btnComenzar.setEnabled(equipoAConfirmado != null && equipoBConfirmado != null);
    }
}