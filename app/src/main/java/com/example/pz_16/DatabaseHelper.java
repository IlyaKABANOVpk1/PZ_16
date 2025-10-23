package com.example.pz_16;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "usercontact.db";
    private static final int SCHEMA = 3;
    static final String TABLE_USERS = "users";
    static final String TABLE_DEPARTMENTS = "departments";

    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_NAME = "name";
    public static final String COLUMN_YEAR = "year";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_DEPARTMENT_ID = "department_id";
    public static final String COLUMN_DEPARTMENT_NAME = "department_name";
    public static final String COLUMN_DEPARTMENT_CODE = "department_code";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, SCHEMA);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_DEPARTMENTS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_DEPARTMENT_NAME + " TEXT, "
                + COLUMN_DEPARTMENT_CODE + " TEXT);");

        db.execSQL("CREATE TABLE " + TABLE_USERS + " ("
                + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COLUMN_NAME + " TEXT, "
                + COLUMN_YEAR + " INTEGER, "
                + COLUMN_EMAIL + " TEXT, "
                + COLUMN_DEPARTMENT_ID + " INTEGER, "
                + "FOREIGN KEY(" + COLUMN_DEPARTMENT_ID + ") REFERENCES " + TABLE_DEPARTMENTS + "(" + COLUMN_ID + "));");

        db.execSQL("INSERT INTO "+ TABLE_DEPARTMENTS +" (" + COLUMN_DEPARTMENT_NAME
                + ", " + COLUMN_DEPARTMENT_CODE + ") VALUES "
                + "('IT отдел', 'IT001'),"
                + "('Отдел продаж', 'SALES002'),"
                + "('Бухгалтерия', 'ACC003');");

        db.execSQL("INSERT INTO "+ TABLE_USERS +" (" + COLUMN_NAME
                + ", " + COLUMN_YEAR + ", " + COLUMN_EMAIL + ", " + COLUMN_DEPARTMENT_ID + ") VALUES "
                + "('Руслан Гамшитав', 1978, 'ruslan@mail.ru', 1),"
                + "('Татьяна Стрельцова', 1992, 'tanya@mail.ru', 2),"
                + "('Иван Петров', 1985, 'ivan@mail.ru', 1);");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DEPARTMENTS);
        onCreate(db);
    }
}
