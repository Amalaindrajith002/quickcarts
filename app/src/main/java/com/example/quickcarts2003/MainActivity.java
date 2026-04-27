package com.example.quickcarts2003;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ShoppingAdapter adapter;
    private List<ShoppingItem> itemList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private TextView statusText, profileInitial;
    private String userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        if (mAuth.getCurrentUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        userId = mAuth.getCurrentUser().getUid();

        recyclerView = findViewById(R.id.recyclerView);
        statusText = findViewById(R.id.statusText);
        profileInitial = findViewById(R.id.profileInitial);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        itemList = new ArrayList<>();
        adapter = new ShoppingAdapter(itemList, new ShoppingAdapter.OnItemClickListener() {
            @Override
            public void onCheckChanged(ShoppingItem item, boolean isChecked) {
                updateItemStatus(item, isChecked);
            }

            @Override
            public void onDeleteClick(ShoppingItem item) {
                deleteItem(item);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> showAddItemDialog());
        profileInitial.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ProfileActivity.class)));
        findViewById(R.id.infoIcon).setOnClickListener(v -> startActivity(new Intent(MainActivity.this, DeveloperInfoActivity.class)));

        loadUserData();
        loadShoppingItems();
    }

    private void loadUserData() {
        db.collection("users").document(userId).get().addOnSuccessListener(documentSnapshot -> {
            if (documentSnapshot.exists()) {
                String username = documentSnapshot.getString("username");
                if (username != null && !username.isEmpty()) {
                    profileInitial.setText(username.substring(0, 1).toUpperCase());
                }
            }
        });
    }

    private void loadShoppingItems() {
        db.collection("users").document(userId).collection("items")
                .addSnapshotListener((value, error) -> {
                    if (error != null) return;
                    itemList.clear();
                    int completedCount = 0;
                    for (QueryDocumentSnapshot doc : value) {
                        ShoppingItem item = doc.toObject(ShoppingItem.class);
                        item.setId(doc.getId());
                        itemList.add(item);
                        if (item.isCompleted()) completedCount++;
                    }
                    adapter.notifyDataSetChanged();
                    statusText.setText(completedCount + " of " + itemList.size() + " completed");
                });
    }

    private void showAddItemDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_item, null);
        EditText input = view.findViewById(R.id.editItemName);
        
        builder.setView(view)
                .setPositiveButton("ADD ITEM", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (!TextUtils.isEmpty(name)) {
                        addItem(name);
                    }
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void addItem(String name) {
        Map<String, Object> item = new HashMap<>();
        item.put("name", name);
        item.put("completed", false);
        db.collection("users").document(userId).collection("items").add(item);
    }

    private void updateItemStatus(ShoppingItem item, boolean isChecked) {
        db.collection("users").document(userId).collection("items").document(item.getId())
                .update("completed", isChecked);
    }

    private void deleteItem(ShoppingItem item) {
        db.collection("users").document(userId).collection("items").document(item.getId()).delete();
    }
}
