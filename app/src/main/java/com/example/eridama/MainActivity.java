package com.example.eridama;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private RecyclerView usersRecyclerView;
    private ProgressBar progressBar;
    private UserAdapter userAdapter;
    private FloatingActionButton addUserFab;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        usersRecyclerView = findViewById(R.id.usersRecyclerView);
        progressBar = findViewById(R.id.progressBar);
        addUserFab = findViewById(R.id.addUserFab);

        setupRecyclerView();
        setupApi();
        fetchUsers();
        setupFabClickListener();
    }

    private void setupApi() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://crudcrud.com/api/5424892ba300402d81f75ec194d4c55e/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);
    }

    private void setupRecyclerView() {
        userAdapter = new UserAdapter(null, new UserAdapter.OnUserActionListener() {
            @Override
            public void onEditUser(User user) {
                showEditUserDialog(user);
            }

            @Override
            public void onDeleteUser(User user) {
                showDeleteUserDialog(user);
            }
        });
        usersRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        usersRecyclerView.setAdapter(userAdapter);
    }

    private void setupFabClickListener() {
        addUserFab.setOnClickListener(v -> showAddUserDialog());
    }

    private void showAddUserDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_user, null);
        
        EditText nameEditText = dialogView.findViewById(R.id.nameEditText);
        EditText codeEditText = dialogView.findViewById(R.id.codeEditText);
        Button addButton = dialogView.findViewById(R.id.addButton);
        Button cancelButton = dialogView.findViewById(R.id.cancelButton);

        AlertDialog dialog = builder.setView(dialogView).create();

        cancelButton.setOnClickListener(v -> dialog.dismiss());

        addButton.setOnClickListener(v -> {
            String name = nameEditText.getText().toString().trim();
            String code = codeEditText.getText().toString().trim();

            if (name.isEmpty() || code.isEmpty()) {
                Toast.makeText(MainActivity.this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            addUser(name, code, dialog);
        });

        dialog.show();
    }

    private void addUser(String name, String code, AlertDialog dialog) {
        User newUser = new User(name, code, null);
        
        Call<User> call = apiService.createUser(newUser);
        
        call.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "Utilisateur ajouté avec succès", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    fetchUsers(); // Refresh the list
                } else {
                    Toast.makeText(MainActivity.this, "Erreur lors de l'ajout", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Erreur réseau: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditUserDialog(User user) {
        // Debug logs
        android.util.Log.d("MainActivity", "Edit user clicked - ID: " + user.getId() + ", Name: " + user.getName());
        
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_user, null);
        
        EditText nameEditText = dialogView.findViewById(R.id.nameEditText);
        EditText codeEditText = dialogView.findViewById(R.id.codeEditText);
        Button addButton = dialogView.findViewById(R.id.addButton);
        Button cancelButton = dialogView.findViewById(R.id.cancelButton);

        // Pre-fill with existing data
        nameEditText.setText(user.getName());
        codeEditText.setText(user.getCode());
        addButton.setText("Modifier");

        AlertDialog dialog = builder.setView(dialogView).create();

        cancelButton.setOnClickListener(v -> dialog.dismiss());

        addButton.setOnClickListener(v -> {
            String name = nameEditText.getText().toString().trim();
            String code = codeEditText.getText().toString().trim();

            android.util.Log.d("MainActivity", "Attempting to update user - ID: " + user.getId() + ", New Name: " + name + ", New Code: " + code);

            if (name.isEmpty() || code.isEmpty()) {
                Toast.makeText(MainActivity.this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            updateUser(user.getId(), name, code, dialog);
        });

        dialog.show();
    }

    private void updateUser(String userId, String name, String code, AlertDialog dialog) {
        android.util.Log.d("MainActivity", "updateUser called with ID: " + userId + ", Name: " + name + ", Code: " + code);
        
        User updatedUser = new User(name, code, userId);
        
        Call<User> call = apiService.updateUser(userId, updatedUser);
        
        android.util.Log.d("MainActivity", "Making API call to update user");
        
        call.enqueue(new Callback<User>() {
            @Override
            public void onResponse(Call<User> call, Response<User> response) {
                android.util.Log.d("MainActivity", "Update response - successful: " + response.isSuccessful() + ", code: " + response.code());
                
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "Utilisateur modifié avec succès", Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                    fetchUsers(); // Refresh the list
                } else {
                    android.util.Log.e("MainActivity", "Update failed - response: " + response.message());
                    Toast.makeText(MainActivity.this, "Erreur lors de la modification: " + response.message(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<User> call, Throwable t) {
                android.util.Log.e("MainActivity", "Update network error", t);
                Toast.makeText(MainActivity.this, "Erreur réseau: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showDeleteUserDialog(User user) {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Supprimer l'utilisateur")
                .setMessage("Voulez-vous vraiment supprimer " + user.getName() + " ?")
                .setPositiveButton("Supprimer", (dialog, which) -> deleteUser(user))
                .setNegativeButton("Annuler", null)
                .show();
    }

    private void deleteUser(User user) {
        Call<Void> call = apiService.deleteUser(user.getId());
        
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(MainActivity.this, "Utilisateur supprimé avec succès", Toast.LENGTH_SHORT).show();
                    fetchUsers(); // Refresh the list
                } else {
                    Toast.makeText(MainActivity.this, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(MainActivity.this, "Erreur réseau: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchUsers() {
        progressBar.setVisibility(View.VISIBLE);

        Call<List<User>> call = apiService.getUsers();

        call.enqueue(new Callback<List<User>>() {
            @Override
            public void onResponse(Call<List<User>> call, Response<List<User>> response) {
                progressBar.setVisibility(View.GONE);
                if (response.isSuccessful() && response.body() != null) {
                    List<User> users = response.body();
                    userAdapter.updateUsers(users);
                } else {
                    Toast.makeText(MainActivity.this, "Erreur lors du chargement des données", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<User>> call, Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(MainActivity.this, "Erreur réseau: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}