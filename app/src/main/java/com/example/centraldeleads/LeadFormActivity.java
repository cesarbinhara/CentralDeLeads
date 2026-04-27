package com.example.centraldeleads;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.centraldeleads.database.LeadDAO;
import com.example.centraldeleads.model.Lead;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class LeadFormActivity extends AppCompatActivity {

    // Atualizado para os tipos do Material Design que usamos no XML
    private TextInputEditText editNome, editTelefone, editEmail;
    private Spinner spinnerStatus;
    private MaterialButton btnSalvar, btnExcluir;
    private Lead leadAtual;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lead_form);

        // Mapeando os componentes da tela
        editNome = findViewById(R.id.editNome);
        editTelefone = findViewById(R.id.editTelefone);
        editEmail = findViewById(R.id.editEmail);
        spinnerStatus = findViewById(R.id.spinnerStatusForm);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnExcluir = findViewById(R.id.btnExcluir);

        // Configurando as opções do Spinner (Status)
        String[] opcoesStatus = {"Novo", "Em Negociação", "Convertido", "Perdido"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, opcoesStatus);
        spinnerStatus.setAdapter(adapter);

        // Verificando se recebemos um Lead da tela principal (para Edição)
        leadAtual = (Lead) getIntent().getSerializableExtra("leadSelecionado");

        if (leadAtual != null) {
            editNome.setText(leadAtual.getNome());
            editTelefone.setText(leadAtual.getTelefone());
            editEmail.setText(leadAtual.getEmail());

            for (int i = 0; i < opcoesStatus.length; i++) {
                if (opcoesStatus[i].equals(leadAtual.getStatus())) {
                    spinnerStatus.setSelection(i);
                    break;
                }
            }

            btnSalvar.setText("Atualizar Lead");
            btnExcluir.setVisibility(View.VISIBLE);
        }

        btnSalvar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                salvarLead();
            }
        });

        btnExcluir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                LeadDAO dao = new LeadDAO(LeadFormActivity.this);
                dao.deletar(leadAtual);
                Toast.makeText(LeadFormActivity.this, "Lead excluído!", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void salvarLead() {
        String nome = editNome.getText() != null ? editNome.getText().toString() : "";
        String telefone = editTelefone.getText() != null ? editTelefone.getText().toString() : "";
        String email = editEmail.getText() != null ? editEmail.getText().toString() : "";
        String status = spinnerStatus.getSelectedItem().toString();

        // 1. Validação Avançada de Telefone
        String telefoneApenasNumeros = telefone.replaceAll("[^0-9]", "");

        if (telefone.contains("-") && telefone.indexOf("-") == 0) {
            Toast.makeText(this, "Telefone não pode ser um valor negativo!", Toast.LENGTH_SHORT).show();
            editTelefone.requestFocus();
            return;
        } else if (telefoneApenasNumeros.length() < 8 || telefoneApenasNumeros.length() > 11) {
            Toast.makeText(this, "O telefone deve ter entre 8 e 11 números!", Toast.LENGTH_SHORT).show();
            editTelefone.requestFocus();
            return;
        }

        // 2. Validando E-mail (Obrigatório e com @)
        if (email.trim().isEmpty() || !email.contains("@")) {
            Toast.makeText(this, "Informe um E-mail válido!", Toast.LENGTH_SHORT).show();
            editEmail.requestFocus();
            return;
        }

        // 3. Validação Avançada de Nome
        if (nome.trim().isEmpty()) {
            nome = "Lead sem nome";
        } else if (!nome.matches("^[a-zA-ZÀ-ÿ\\s]+$")) {
            Toast.makeText(this, "O nome não pode conter números ou símbolos especiais!", Toast.LENGTH_SHORT).show();
            editNome.requestFocus();
            return;
        }

        LeadDAO dao = new LeadDAO(this);

        if (leadAtual == null) {
            Lead novoLead = new Lead(nome, telefone, email, status);
            dao.salvar(novoLead);
            Toast.makeText(this, "Lead adicionado ao funil!", Toast.LENGTH_SHORT).show();
        } else {
            leadAtual.setNome(nome);
            leadAtual.setTelefone(telefone);
            leadAtual.setEmail(email);
            leadAtual.setStatus(status);
            dao.atualizar(leadAtual);
            Toast.makeText(this, "Status do Lead atualizado!", Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    }