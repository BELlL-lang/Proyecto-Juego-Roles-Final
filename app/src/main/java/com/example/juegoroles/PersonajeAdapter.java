package com.example.juegoroles;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.List;

public class PersonajeAdapter extends BaseAdapter {

    private final Context context;
    private final List<Personaje> personajes;

    public PersonajeAdapter(Context context, List<Personaje> personajes) {
        this.context = context;
        this.personajes = personajes;
    }

    @Override
    public int getCount() {
        return personajes.size();
    }

    @Override
    public Object getItem(int position) {
        return personajes.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_personaje_combate, parent, false);
            holder = new ViewHolder();
            holder.tvNombre = convertView.findViewById(R.id.tvItemNombre);
            holder.pbVida = convertView.findViewById(R.id.pbItemVida);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Personaje p = personajes.get(position);
        holder.pbVida.setMax(p.getVidaMax());
        holder.pbVida.setProgress(p.getVidaActual());
        holder.tvNombre.setText(p.getNombre() + " (" + p.getVidaActual() + "/" + p.getVidaMax() + ")"
                + " | ATK:" + p.getAtaqueTemporal() + " DEF:" + p.getDefensa());

        return convertView;
    }

    private static class ViewHolder {
        TextView tvNombre;
        ProgressBar pbVida;
    }
}