package com.example.quickcarts2003;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    private TextView profileName, infoUsername, infoEmail;
    private MaterialButton editProfileButton, signOutButton, addShoppingItemButton;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (mAuth.getCurrentUser() != null) {
            userId = mAuth.getCurrentUser().getUid();
        }

        profileName = findViewById(R.id.profileName);
        infoUsername = findViewById(R.id.infoUsername);
        infoEmail = findViewById(R.id.infoEmail);
        editProfileButton = findViewById(R.id.editProfileButton);
        signOutButton = findViewById(R.id.signOutButton);

        addShoppingItemButton = findViewById(R.id.addShoppingItemButton);

        MaterialToolbar toolbar = findViewById(R.id.profileToolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        editProfileButton.setOnClickListener(v -> showEditProfileDialog());
        signOutButton.setOnClickListener(v -> showSignOutDialog());

        if (addShoppingItemButton != null) {
            addShoppingItemButton.setOnClickListener(v -> showAddShoppingItemDialog());
        }

        loadUserData();
    }

    private void loadUserData() {
        db.collection("users").document(userId).addSnapshotListener((documentSnapshot, error) -> {
            if (documentSnapshot != null && documentSnapshot.exists()) {
                String username = documentSnapshot.getString("username");
                String email = documentSnapshot.getString("email");
                profileName.setText(username);
                infoUsername.setText(username);
                infoEmail.setText(email);
            }
        });
    }

    private void showAddShoppingItemDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add New Item");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_item, null);
        EditText editItemName = view.findViewById(R.id.editItemName);
        EditText editQuantity = view.findViewById(R.id.editQuantity);

        builder.setView(view)
                .setPositiveButton("ADD TO LIST", (dialog, which) -> {
                    String itemName = editItemName.getText().toString().trim();
                    String quantity = editQuantity.getText().toString().trim();

                    if (!itemName.isEmpty()) {
                        saveItemToFirestore(itemName, quantity);
                    } else {
                        Toast.makeText(this, "Item name cannot be empty", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void saveItemToFirestore(String name, String qty) {
        Map<String, Object> item = new HashMap<>();
        item.put("itemName", name);
        item.put("quantity", qty);
        item.put("addedOn", FieldValue.serverTimestamp());

        db.collection("users")
                .document(userId)
                .collection("shopping_list")
                .add(item)
                .addOnSuccessListener(documentReference ->
                        Toast.makeText(ProfileActivity.this, "Item added to your list", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(ProfileActivity.this, "Failed to add item", Toast.LENGTH_SHORT).show());
    }

    private void showEditProfileDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_edit_profile, null);
        EditText editUsername = view.findViewById(R.id.editUsername);
        EditText editEmail = view.findViewById(R.id.editEmail);

        editUsername.setText(infoUsername.getText());
        editEmail.setText(infoEmail.getText());

        builder.setView(view)
                .setPositiveButton("SAVE CHANGES", (dialog, which) -> {
                    String newUsername = editUsername.getText().toString().trim();
                    String newEmail = editEmail.getText().toString().trim();
                    updateProfile(newUsername, newEmail);
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void updateProfile(String username, String email) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            user.verifyBeforeUpdateEmail(email).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Map<String, Object> updates = new HashMap<>();
                    updates.put("username", username);
                    updates.put("email", email);

                    db.collection("users").document(userId).update(updates)
                            .addOnSuccessListener(aVoid -> Toast.makeText(ProfileActivity.this, "Profile updated. Please verify your new email.", Toast.LENGTH_LONG).show())
                            .addOnFailureListener(e -> Toast.makeText(ProfileActivity.this, "Firestore update failed", Toast.LENGTH_SHORT).show());
                } else {
                    Toast.makeText(ProfileActivity.this, "Failed to send verification email: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void showSignOutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Sign Out")
                .setMessage("Are you sure you want to sign out?")
                .setPositiveButton("SIGN OUT", (dialog, which) -> {
                    mAuth.signOut();
                    Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }
}
