package com.example.pz_16;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.SimpleCursorAdapter;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    ListView userList;
    DatabaseHelper databaseHelper;
    SQLiteDatabase db;
    Cursor userCursor;
    SimpleCursorAdapter userAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userList = findViewById(R.id.list);
        userList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Intent intent = new Intent(getApplicationContext(), UserActivity.class);
                intent.putExtra("id", id);
                startActivity(intent);
            }
        });

        databaseHelper = new DatabaseHelper(getApplicationContext());
    }

    @Override
    public void onResume() {
        super.onResume();
        db = databaseHelper.getReadableDatabase();

        userCursor = db.rawQuery("SELECT u.*, d." + DatabaseHelper.COLUMN_DEPARTMENT_NAME
                + " FROM " + DatabaseHelper.TABLE_USERS + " u "
                + " LEFT JOIN " + DatabaseHelper.TABLE_DEPARTMENTS + " d "
                + " ON u." + DatabaseHelper.COLUMN_DEPARTMENT_ID + " = d." + DatabaseHelper.COLUMN_ID, null);

        String[] headers = new String[]{
                DatabaseHelper.COLUMN_NAME,
                DatabaseHelper.COLUMN_YEAR,
                DatabaseHelper.COLUMN_EMAIL,
                DatabaseHelper.COLUMN_DEPARTMENT_NAME
        };

        userAdapter = new SimpleCursorAdapter(
                this,
                android.R.layout.simple_list_item_2,
                userCursor,
                headers,
                new int[]{android.R.id.text1, android.R.id.text2},
                0
        );

        userList.setAdapter(userAdapter);
    }

    public void add(View view) {
        Intent intent = new Intent(this, UserActivity.class);
        startActivity(intent);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (db != null) db.close();
        if (userCursor != null) userCursor.close();
    }
}