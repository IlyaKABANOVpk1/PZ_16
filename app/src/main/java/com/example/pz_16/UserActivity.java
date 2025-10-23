package com.example.pz_16;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class UserActivity extends AppCompatActivity {

    EditText nameBox;
    EditText yearBox;
    EditText emailBox;
    Spinner departmentSpinner;
    Button delButton;
    Button saveButton;

    DatabaseHelper sqlHelper;
    SQLiteDatabase db;
    Cursor userCursor;
    long userId = 0;

    HashMap<String, Long> departmentMap = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user);

        nameBox = findViewById(R.id.name);
        yearBox = findViewById(R.id.year);
        emailBox = findViewById(R.id.email);
        departmentSpinner = findViewById(R.id.departmentSpinner);
        delButton = findViewById(R.id.deleteButton);
        saveButton = findViewById(R.id.saveButton);

        sqlHelper = new DatabaseHelper(this);
        db = sqlHelper.getWritableDatabase();

        loadDepartments();

        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            userId = extras.getLong("id");
        }

        if (userId > 0) {
            userCursor = db.rawQuery("SELECT u.*, d." + DatabaseHelper.COLUMN_DEPARTMENT_NAME
                            + " FROM " + DatabaseHelper.TABLE_USERS + " u "
                            + " LEFT JOIN " + DatabaseHelper.TABLE_DEPARTMENTS + " d "
                            + " ON u." + DatabaseHelper.COLUMN_DEPARTMENT_ID + " = d." + DatabaseHelper.COLUMN_ID
                            + " WHERE u." + DatabaseHelper.COLUMN_ID + "=?",
                    new String[]{String.valueOf(userId)});
            userCursor.moveToFirst();
            nameBox.setText(userCursor.getString(1));
            yearBox.setText(String.valueOf(userCursor.getInt(2)));
            emailBox.setText(userCursor.getString(3));

            String departmentName = userCursor.getString(5);
            if (departmentName != null) {
                int position = ((ArrayAdapter)departmentSpinner.getAdapter()).getPosition(departmentName);
                departmentSpinner.setSelection(position);
            }

            userCursor.close();
        } else {
            delButton.setVisibility(View.GONE);
        }
    }

    private void loadDepartments() {
        Cursor cursor = db.rawQuery("SELECT * FROM " + DatabaseHelper.TABLE_DEPARTMENTS, null);
        List<String> departments = new ArrayList<>();
        departments.add("Не выбран");
        departmentMap.put("Не выбран", 0L);

        while (cursor.moveToNext()) {
            String departmentName = cursor.getString(1);
            long departmentId = cursor.getLong(0);
            departments.add(departmentName);
            departmentMap.put(departmentName, departmentId);
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, departments);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        departmentSpinner.setAdapter(adapter);
    }

    public void save(View view) {
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.COLUMN_NAME, nameBox.getText().toString());
        cv.put(DatabaseHelper.COLUMN_YEAR, Integer.parseInt(yearBox.getText().toString()));
        cv.put(DatabaseHelper.COLUMN_EMAIL, emailBox.getText().toString());

        String selectedDepartment = departmentSpinner.getSelectedItem().toString();
        Long departmentId = departmentMap.get(selectedDepartment);
        if (departmentId != null && departmentId > 0) {
            cv.put(DatabaseHelper.COLUMN_DEPARTMENT_ID, departmentId);
        }

        if (userId > 0) {
            db.update(DatabaseHelper.TABLE_USERS, cv, DatabaseHelper.COLUMN_ID + "=" + userId, null);
        } else {
            db.insert(DatabaseHelper.TABLE_USERS, null, cv);
        }
        goHome();
    }

    public void delete(View view) {
        db.delete(DatabaseHelper.TABLE_USERS, "_id = ?", new String[]{String.valueOf(userId)});
        goHome();
    }

    private void goHome() {
        db.close();
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }
}