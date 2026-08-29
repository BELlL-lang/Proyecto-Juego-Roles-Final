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
    private Button btnComenzar;

    private final String[] opciones = {"Guerrero", "Mago", "Místico"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        vincularVistas();
        configurarSpinners();

        btnComenzar.setOnClickListener(v -> {
            Equipo equipoA = crearEquipo("Equipo A",
                    new Spinner[]{spEqA1, spEqA2, spEqA3, spEqA4},
                    new EditText[]{etEqA1, etEqA2, etEqA3, etEqA4});

            Equipo equipoB = crearEquipo("Equipo B",
                    new Spinner[]{spEqB1, spEqB2, spEqB3, spEqB4},
                    new EditText[]{etEqB1, etEqB2, etEqB3, etEqB4});

            if (validarComposicion(equipoA) && validarComposicion(equipoB)) {
                Intent intent = new Intent(MainActivity.this, CombateActivity.class);
                intent.putExtra("EQUIPO_A", equipoA);
                intent.putExtra("EQUIPO_B", equipoB);
                startActivity(intent);
            } else {
                Toast.makeText(this, "Cada equipo debe tener: 2 Guerreros, 1 Mago y 1 Místico", Toast.LENGTH_LONG).show();
            }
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
}