package com.example.juegoroles;
import com.example.juegoroles.R;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Random;

public class CombateActivity extends AppCompatActivity {

    private Equipo equipoA, equipoB;
    private int rondaActual = 1;
    private int turnoPersonajeA = 0;
    private int turnoPersonajeB = 0;
    private boolean turnoEquipoA = true;
    private boolean estrategiaUsada = false;

    private TextView tvRonda, tvLogCombate, tvTurnoInfo;
    private ScrollView svLog;
    private Button btnEstrategia, btnAtacar;

    private ProgressBar[] pbEquipoA = new ProgressBar[4];
    private ProgressBar[] pbEquipoB = new ProgressBar[4];
    private TextView[] tvNombresA = new TextView[4];
    private TextView[] tvNombresB = new TextView[4];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_combate);

        equipoA = (Equipo) getIntent().getSerializableExtra("EQUIPO_A");
        equipoB = (Equipo) getIntent().getSerializableExtra("EQUIPO_B");

        inicializarComponentes();
        actualizarInterfaz();

        btnEstrategia.setOnClickListener(v -> ejecutarEstrategia());
        btnAtacar.setOnClickListener(v -> ejecutarAtaque());
    }

    private void inicializarComponentes() {
        tvRonda = findViewById(R.id.tvRonda);
        tvLogCombate = findViewById(R.id.tvLogCombate);
        tvTurnoInfo = findViewById(R.id.tvTurnoInfo);
        svLog = findViewById(R.id.svLog);
        btnEstrategia = findViewById(R.id.btnEstrategia);
        btnAtacar = findViewById(R.id.btnAtacar);

        int[] idPbA = {R.id.pbA1, R.id.pbA2, R.id.pbA3, R.id.pbA4};
        int[] idPbB = {R.id.pbB1, R.id.pbB2, R.id.pbB3, R.id.pbB4};
        int[] idTvA = {R.id.tvNomA1, R.id.tvNomA2, R.id.tvNomA3, R.id.tvNomA4};
        int[] idTvB = {R.id.tvNomB1, R.id.tvNomB2, R.id.tvNomB3, R.id.tvNomB4};

        for (int i = 0; i < 4; i++) {
            pbEquipoA[i] = findViewById(idPbA[i]);
            pbEquipoB[i] = findViewById(idPbB[i]);
            tvNombresA[i] = findViewById(idTvA[i]);
            tvNombresB[i] = findViewById(idTvB[i]);
        }
    }

    private void ejecutarEstrategia() {
        if (estrategiaUsada) {
            agregarLog("⚠️ Ya usaste la estrategia en este turno.");
            return;
        }

        Equipo atacanteEq = turnoEquipoA ? equipoA : equipoB;
        int index = turnoEquipoA ? turnoPersonajeA : turnoPersonajeB;
        Personaje atacante = atacanteEq.getPersonajes().get(index);

        if (atacante instanceof Mistico) {
            mostrarDialogoMistico((Mistico) atacante, atacanteEq);
        } else {
            String res = atacante.usarEstrategia(atacanteEq);            agregarLog("⚡ " + res);
            estrategiaUsada = true;
            actualizarInterfaz();
        }
    }

    private void mostrarDialogoMistico(Mistico mistico, Equipo atacanteEq) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Predicción Mística (1 al 6)");
        final EditText input = new EditText(this);
        input.setHint("Ingresa un número entre 1 y 6");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        builder.setView(input);

        builder.setPositiveButton("Predecir", null);
        builder.setCancelable(false);

        AlertDialog dialog = builder.create();
        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String texto = input.getText().toString().trim();

            if (texto.isEmpty()) {
                android.widget.Toast.makeText(this, "Ingresa un número", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }

            int numUsuario;
            try {
                numUsuario = Integer.parseInt(texto);
            } catch (Exception e) {
                android.widget.Toast.makeText(this, "Número inválido", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }

            if (numUsuario < 1 || numUsuario > 6) {
                android.widget.Toast.makeText(this, "Debe ser estrictamente entre 1 y 6", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }

            dialog.dismiss();

            int dado = new java.util.Random().nextInt(6) + 1;
            if (numUsuario == dado) {
                int extra = atacanteEq.getUltimoDanoRealTotal();
                mistico.setAtaqueTemporal(mistico.getAtaqueTemporal() + extra);
                agregarLog("🎯 ¡Místico acertó el número " + dado + "! Suma +" + extra + " de daño.");
            } else {
                agregarLog("❌ Místico falló. Salió " + dado + " (elegiste " + numUsuario + ").");
            }
            estrategiaUsada = true;
            actualizarInterfaz();
        });
    }

    private void ejecutarAtaque() {
        Equipo atacanteEq = turnoEquipoA ? equipoA : equipoB;
        Equipo defensorEq = turnoEquipoA ? equipoB : equipoA;

        int index = turnoEquipoA ? turnoPersonajeA : turnoPersonajeB;
        Personaje atacante = atacanteEq.getPersonajes().get(index);
        Personaje defensor = defensorEq.obtenerSiguienteVivo(0);

        if (defensor != null) {
            int dano = atacante.realizarAtaque(defensor);
            atacanteEq.acumularDano(dano);
            agregarLog("⚔️ " + atacante.getNombre() + " inflige " + dano + " de daño a " + defensor.getNombre() +
                    " (Vida restante: " + defensor.getVidaActual() + ")");
        }

        estrategiaUsada = false;
        pasarTurno();
    }

    private void pasarTurno() {
        if (verificarFinJuego()) return;

        if (turnoEquipoA) {
            turnoPersonajeA = (turnoPersonajeA + 1) % 4;
            while (!equipoA.getPersonajes().get(turnoPersonajeA).estaVivo()) {
                turnoPersonajeA = (turnoPersonajeA + 1) % 4;
            }
            turnoEquipoA = false;
        } else {
            turnoPersonajeB = (turnoPersonajeB + 1) % 4;
            while (!equipoB.getPersonajes().get(turnoPersonajeB).estaVivo()) {
                turnoPersonajeB = (turnoPersonajeB + 1) % 4;
            }
            turnoEquipoA = true;
            rondaActual++;
        }

        if (rondaActual > 15) {
            declararGanadorPorPuntos();
            return;
        }

        actualizarInterfaz();
    }

    private boolean verificarFinJuego() {
        if (equipoA.estaDerrotado()) {
            mostrarFinJuego("🏆 ¡" + equipoB.getNombre() + " ha ganado por eliminación!");
            return true;
        }
        if (equipoB.estaDerrotado()) {
            mostrarFinJuego("🏆 ¡" + equipoA.getNombre() + " ha ganado por eliminación!");
            return true;
        }
        return false;
    }

    private void declararGanadorPorPuntos() {
        int vidaA = equipoA.vidaTotal();
        int vidaB = equipoB.vidaTotal();
        String mensaje = "Fin de las 15 rondas.\nVida Equipo A: " + vidaA + " | Vida Equipo B: " + vidaB + "\n";
        if (vidaA > vidaB) mensaje += "🏆 Ganador: " + equipoA.getNombre();
        else if (vidaB > vidaA) mensaje += "🏆 Ganador: " + equipoB.getNombre();
        else mensaje += "🤝 ¡Empate!";
        mostrarFinJuego(mensaje);
    }

    private void mostrarFinJuego(String mensaje) {
        btnAtacar.setEnabled(false);
        btnEstrategia.setEnabled(false);
        new AlertDialog.Builder(this)
                .setTitle("Fin del Combate")
                .setMessage(mensaje)
                .setPositiveButton("Salir", (d, w) -> finish())
                .setCancelable(false)
                .show();
    }

    private void actualizarInterfaz() {
        tvRonda.setText("Ronda: " + rondaActual + " / 15");
        Personaje pActual = (turnoEquipoA ? equipoA : equipoB).getPersonajes().get(turnoEquipoA ? turnoPersonajeA : turnoPersonajeB);
        tvTurnoInfo.setText("Turno de: " + (turnoEquipoA ? "Equipo A" : "Equipo B") + " - " + pActual.getNombre());

        for (int i = 0; i < 4; i++) {
            Personaje pa = equipoA.getPersonajes().get(i);
            pbEquipoA[i].setMax(pa.getVidaMax());
            pbEquipoA[i].setProgress(pa.getVidaActual());
            tvNombresA[i].setText(pa.getNombre() + " (" + pa.getVidaActual() + "/" + pa.getVidaMax() + ")");

            Personaje pb = equipoB.getPersonajes().get(i);
            pbEquipoB[i].setMax(pb.getVidaMax());
            pbEquipoB[i].setProgress(pb.getVidaActual());
            tvNombresB[i].setText(pb.getNombre() + " (" + pb.getVidaActual() + "/" + pb.getVidaMax() + ")");
        }
    }

    private void agregarLog(String texto) {
        tvLogCombate.append("\n" + texto);
        svLog.post(() -> svLog.fullScroll(ScrollView.FOCUS_DOWN));
    }
}