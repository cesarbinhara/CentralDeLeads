package com.example.centraldeleads;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.example.centraldeleads.database.LeadDAO;
import com.example.centraldeleads.model.Lead;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ListView listViewLeads;
    private FloatingActionButton fabAdicionar;
    private EditText editBuscaNome;
    private Spinner spinnerFiltroStatus;
    private LeadDAO dao;
    private List<Lead> listaDeLeads;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listViewLeads = findViewById(R.id.listViewLeads);
        fabAdicionar = findViewById(R.id.fabAdicionar);
        editBuscaNome = findViewById(R.id.editBuscaNome);
        spinnerFiltroStatus = findViewById(R.id.spinnerFiltroStatus);

        dao = new LeadDAO(this);

        // Configurar opções do Filtro de Status
        String[] opcoesFiltro = {"Todos os Status", "Novo", "Em Negociação", "Convertido", "Perdido"};
        ArrayAdapter<String> adapterFiltro = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opcoesFiltro);
        spinnerFiltroStatus.setAdapter(adapterFiltro);

        // Ação do Botão Flutuante (Ir para tela de cadastro)
        fabAdicionar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, LeadFormActivity.class);
                startActivity(intent);
            }
        });

        // Ação de Clique num Item da Lista (Ir para tela de edição)
        listViewLeads.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Lead leadSelecionado = listaDeLeads.get(position);
                Intent intent = new Intent(MainActivity.this, LeadFormActivity.class);
                intent.putExtra("leadSelecionado", leadSelecionado); // Passa o objeto para a outra tela
                startActivity(intent);
            }
        });

        // Evento de digitação na Busca por Nome
        editBuscaNome.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                carregarLista(); // Recarrega a lista filtrando pelo texto
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Evento de mudança no Spinner de Status
        spinnerFiltroStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                carregarLista();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    // Usamos o onResume para a lista atualizar sempre que voltarmos da tela de cadastro
    @Override
    protected void onResume() {
        super.onResume();
        carregarLista();
    }

    private void carregarLista() {
        String filtroNome = editBuscaNome.getText().toString();
        String filtroStatus = spinnerFiltroStatus.getSelectedItem() != null ? spinnerFiltroStatus.getSelectedItem().toString() : "Todos os Status";

        // Busca no banco com os filtros e ordenação aplicada
        listaDeLeads = dao.listar(filtroNome, filtroStatus);

        ArrayAdapter<Lead> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaDeLeads);
        listViewLeads.setAdapter(adapter);
    }
}