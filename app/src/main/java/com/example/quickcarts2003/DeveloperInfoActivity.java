package com.example.quickcarts2003;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;

public class DeveloperInfoActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_developer_info);

        MaterialToolbar toolbar = findViewById(R.id.devToolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
    }
}
