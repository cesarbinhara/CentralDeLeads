package com.example.centraldeleads.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import com.example.centraldeleads.model.Lead; // Ajuste se seu pacote tiver nome diferente

import java.util.ArrayList;
import java.util.List;

public class LeadDAO {
    private SQLiteDatabase escreve;
    private SQLiteDatabase le;

    public LeadDAO(Context context) {
        DBHelper db = new DBHelper(context);
        escreve = db.getWritableDatabase();
        le = db.getReadableDatabase();
    }

    public boolean salvar(Lead lead) {
        ContentValues cv = new ContentValues();
        cv.put("nome", lead.getNome());
        cv.put("telefone", lead.getTelefone());
        cv.put("email", lead.getEmail());
        cv.put("status", lead.getStatus());

        try {
            escreve.insert("leads", null, cv);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean atualizar(Lead lead) {
        ContentValues cv = new ContentValues();
        cv.put("nome", lead.getNome());
        cv.put("telefone", lead.getTelefone());
        cv.put("email", lead.getEmail());
        cv.put("status", lead.getStatus());

        try {
            String[] args = {String.valueOf(lead.getId())};
            escreve.update("leads", cv, "id=?", args);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean deletar(Lead lead) {
        try {
            String[] args = {String.valueOf(lead.getId())};
            escreve.delete("leads", "id=?", args);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<Lead> listar(String filtroNome, String filtroStatus) {
        List<Lead> leads = new ArrayList<>();

        String sql = "SELECT * FROM leads WHERE 1=1";
        List<String> args = new ArrayList<>();

        // Filtro por Nome (Busca)
        if (filtroNome != null && !filtroNome.trim().isEmpty()) {
            sql += " AND nome LIKE ?";
            args.add("%" + filtroNome + "%");
        }

        // Filtro por Status
        if (filtroStatus != null && !filtroStatus.equals("Todos os Status")) {
            sql += " AND status = ?";
            args.add(filtroStatus);
        }

        // Regra de Negócio: Ordenação alfabética por nome
        sql += " ORDER BY nome ASC";

        Cursor c = le.rawQuery(sql, args.toArray(new String[0]));

        while (c.moveToNext()) {
            Lead lead = new Lead();
            lead.setId(c.getInt(c.getColumnIndexOrThrow("id")));
            lead.setNome(c.getString(c.getColumnIndexOrThrow("nome")));
            lead.setTelefone(c.getString(c.getColumnIndexOrThrow("telefone")));
            lead.setEmail(c.getString(c.getColumnIndexOrThrow("email")));
            lead.setStatus(c.getString(c.getColumnIndexOrThrow("status")));

            leads.add(lead);
        }
        c.close();
        return leads;
    }
}