package com.example.pr5_lapikova;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {

    private EditText editUsername;
    private TextView tvDisplayUsername;
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "MyAppPreferences";
    private static final String KEY_USERNAME = "username";

    private EditText editFileName, editFileContent;
    private TextView tvFileContent;

    private EditText editExternalContent;
    private TextView tvExternalContent;

    private EditText editContactName, editContactPhone, editContactEmail, editContactAddress, editContactAge;
    private TextView tvContactResult;
    private DatabaseHelper databaseHelper;

    private static final String STATE_FILENAME = "state_filename";
    private static final String STATE_FILECONTENT = "state_filecontent";
    private static final String STATE_EXTERNALCONTENT = "state_externalcontent";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initUI();

        setupSharedPreferences();

        setupInternalStorage(savedInstanceState);

        setupExternalStorage();

        setupDatabase();
    }

    private void initUI() {
        editUsername = findViewById(R.id.editUsername);
        tvDisplayUsername = findViewById(R.id.tvDisplayUsername);

        editFileName = findViewById(R.id.editFileName);
        editFileContent = findViewById(R.id.editFileContent);
        tvFileContent = findViewById(R.id.tvFileContent);

        editExternalContent = findViewById(R.id.editExternalContent);
        tvExternalContent = findViewById(R.id.tvExternalContent);

        editContactName = findViewById(R.id.editContactName);
        editContactPhone = findViewById(R.id.editContactPhone);
        editContactEmail = findViewById(R.id.editContactEmail);
        editContactAddress = findViewById(R.id.editContactAddress);
        editContactAge = findViewById(R.id.editContactAge);
        tvContactResult = findViewById(R.id.tvContactResult);
    }

    private void setupSharedPreferences() {
        sharedPreferences = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        Button btnSave = findViewById(R.id.btnSaveUsername);
        Button btnLoad = findViewById(R.id.btnLoadUsername);
        Button btnDelete = findViewById(R.id.btnDeleteUsername);

        btnSave.setOnClickListener(v -> {
            String username = editUsername.getText().toString().trim();
            if (username.isEmpty()) {
                Toast.makeText(this, "Введите имя пользователя", Toast.LENGTH_SHORT).show();
                return;
            }
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString(KEY_USERNAME, username);
            editor.apply();
            Toast.makeText(this, "Имя сохранено!", Toast.LENGTH_SHORT).show();
        });

        btnLoad.setOnClickListener(v -> {
            String savedUsername = sharedPreferences.getString(KEY_USERNAME, "не задано");
            tvDisplayUsername.setText("Сохраненное имя: " + savedUsername);
            Toast.makeText(this, "Имя загружено", Toast.LENGTH_SHORT).show();
        });

        btnDelete.setOnClickListener(v -> {
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.remove(KEY_USERNAME);
            editor.apply();
            tvDisplayUsername.setText("Сохраненное имя: (нет)");
            editUsername.setText("");
            Toast.makeText(this, "Имя удалено из SharedPreferences", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupInternalStorage(Bundle savedInstanceState) {
        if (savedInstanceState != null) {
            editFileName.setText(savedInstanceState.getString(STATE_FILENAME, ""));
            editFileContent.setText(savedInstanceState.getString(STATE_FILECONTENT, ""));
            tvFileContent.setText(savedInstanceState.getString("savedFileContent", "Содержимое файла: (пока не прочитано)"));
        }

        Button btnCreate = findViewById(R.id.btnCreateFile);
        Button btnAppend = findViewById(R.id.btnAppendFile);
        Button btnRead = findViewById(R.id.btnReadFile);
        Button btnDelete = findViewById(R.id.btnDeleteFile);

        btnCreate.setOnClickListener(v -> {
            String fileName = editFileName.getText().toString().trim();
            String content = editFileContent.getText().toString().trim();

            if (fileName.isEmpty()) {
                Toast.makeText(this, "Введите имя файла", Toast.LENGTH_SHORT).show();
                return;
            }

            try (FileOutputStream fos = openFileOutput(fileName, Context.MODE_PRIVATE)) {
                fos.write(content.getBytes());
                Toast.makeText(this, "Файл создан и записан!", Toast.LENGTH_SHORT).show();
                tvFileContent.setText("Содержимое файла: (обновлено - файл перезаписан)");
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        btnAppend.setOnClickListener(v -> {
            String fileName = editFileName.getText().toString().trim();
            String content = editFileContent.getText().toString().trim();

            if (fileName.isEmpty()) {
                Toast.makeText(this, "Введите имя файла", Toast.LENGTH_SHORT).show();
                return;
            }

            try (FileOutputStream fos = openFileOutput(fileName, Context.MODE_APPEND)) {
                fos.write(content.getBytes());
                Toast.makeText(this, "Данные дописаны в файл!", Toast.LENGTH_SHORT).show();
                tvFileContent.setText("Содержимое файла: (данные дописаны)");
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Ошибка: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        btnRead.setOnClickListener(v -> {
            String fileName = editFileName.getText().toString().trim();
            if (fileName.isEmpty()) {
                Toast.makeText(this, "Введите имя файла", Toast.LENGTH_SHORT).show();
                return;
            }

            try (FileInputStream fis = openFileInput(fileName);
                 InputStreamReader isr = new InputStreamReader(fis, StandardCharsets.UTF_8);
                 BufferedReader reader = new BufferedReader(isr)) {

                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }

                String content = sb.toString().trim();
                if (content.isEmpty()) {
                    tvFileContent.setText("Содержимое файла: (файл пуст)");
                } else {
                    tvFileContent.setText("Содержимое файла:\n" + content);
                }
                Toast.makeText(this, "Файл прочитан", Toast.LENGTH_SHORT).show();

            } catch (IOException e) {
                e.printStackTrace();
                tvFileContent.setText("Содержимое файла: (ошибка чтения или файл не существует)");
                Toast.makeText(this, "Файл не найден!", Toast.LENGTH_SHORT).show();
            }
        });

        btnDelete.setOnClickListener(v -> {
            String fileName = editFileName.getText().toString().trim();
            if (fileName.isEmpty()) {
                Toast.makeText(this, "Введите имя файла", Toast.LENGTH_SHORT).show();
                return;
            }

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Подтверждение удаления");
            builder.setMessage("Вы действительно хотите удалить файл \"" + fileName + "\"?");
            builder.setPositiveButton("Да", (dialog, which) -> {
                File dir = getFilesDir();
                File file = new File(dir, fileName);
                if (file.exists()) {
                    if (file.delete()) {
                        Toast.makeText(this, "Файл \"" + fileName + "\" удален", Toast.LENGTH_SHORT).show();
                        tvFileContent.setText("Содержимое файла: (файл удален)");
                        editFileName.setText("");
                        editFileContent.setText("");
                    } else {
                        Toast.makeText(this, "Не удалось удалить файл", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Файл не существует", Toast.LENGTH_SHORT).show();
                }
            });
            builder.setNegativeButton("Нет", (dialog, which) -> {
                Toast.makeText(this, "Удаление отменено", Toast.LENGTH_SHORT).show();
            });
            builder.show();
        });
    }

    private void setupExternalStorage() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE},
                        100);
            }
        }

        Button btnWrite = findViewById(R.id.btnWriteExternal);
        Button btnRead = findViewById(R.id.btnReadExternal);
        Button btnOpenReader = findViewById(R.id.btnOpenReaderActivity);

        btnWrite.setOnClickListener(v -> {
            String content = editExternalContent.getText().toString().trim();

            if (!Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
                Toast.makeText(this, "Внешнее хранилище недоступно", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                File storageDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
                if (!storageDir.exists()) {
                    storageDir.mkdirs();
                }
                File file = new File(storageDir, "example.txt");

                FileWriter writer = new FileWriter(file);
                writer.append(content);
                writer.flush();
                writer.close();

                Toast.makeText(this, "Файл записан во внешнее хранилище!\nПуть: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Ошибка записи: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        btnRead.setOnClickListener(v -> {
            if (!Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
                Toast.makeText(this, "Внешнее хранилище недоступно", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                File storageDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
                File file = new File(storageDir, "example.txt");

                if (!file.exists()) {
                    tvExternalContent.setText("Файл example.txt не найден в Documents");
                    Toast.makeText(this, "Файл не найден", Toast.LENGTH_SHORT).show();
                    return;
                }

                StringBuilder text = new StringBuilder();
                BufferedReader br = new BufferedReader(new FileReader(file));
                String line;
                while ((line = br.readLine()) != null) {
                    text.append(line).append("\n");
                }
                br.close();

                String content = text.toString().trim();
                if (content.isEmpty()) {
                    tvExternalContent.setText("Содержимое внешнего файла: (пусто)");
                } else {
                    tvExternalContent.setText("Содержимое внешнего файла:\n" + content);
                }
                Toast.makeText(this, "Файл прочитан", Toast.LENGTH_SHORT).show();

            } catch (IOException e) {
                e.printStackTrace();
                tvExternalContent.setText("Ошибка чтения: " + e.getMessage());
            }
        });

        btnOpenReader.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ExternalStorageReaderActivity.class);
            startActivity(intent);
        });
    }

    private void setupDatabase() {
        databaseHelper = new DatabaseHelper(this);

        Button btnAdd = findViewById(R.id.btnAddContact);
        Button btnSearch = findViewById(R.id.btnSearchContact);
        Button btnUpdate = findViewById(R.id.btnUpdateContact);
        Button btnDelete = findViewById(R.id.btnDeleteContact);
        Button btnShowAll = findViewById(R.id.btnShowAllContacts);

        btnAdd.setOnClickListener(v -> {
            String name = editContactName.getText().toString().trim();
            String phone = editContactPhone.getText().toString().trim();
            String email = editContactEmail.getText().toString().trim();
            String address = editContactAddress.getText().toString().trim();
            String ageStr = editContactAge.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Имя и телефон обязательны", Toast.LENGTH_SHORT).show();
                return;
            }

            int age = ageStr.isEmpty() ? 0 : Integer.parseInt(ageStr);
            Contact contact = new Contact(name, phone, email, address, age);

            if (databaseHelper.addContact(contact)) {
                Toast.makeText(this, "Контакт добавлен!", Toast.LENGTH_SHORT).show();
                clearContactFields();
                tvContactResult.setText("Контакт добавлен: " + name);
            } else {
                Toast.makeText(this, "Ошибка добавления", Toast.LENGTH_SHORT).show();
            }
        });

        btnSearch.setOnClickListener(v -> {
            String phone = editContactPhone.getText().toString().trim();
            if (phone.isEmpty()) {
                Toast.makeText(this, "Введите номер телефона для поиска", Toast.LENGTH_SHORT).show();
                return;
            }

            Contact found = databaseHelper.findContactByPhone(phone);
            if (found != null) {
                editContactName.setText(found.getName());
                editContactPhone.setText(found.getPhone());
                editContactEmail.setText(found.getEmail());
                editContactAddress.setText(found.getAddress());
                editContactAge.setText(String.valueOf(found.getAge()));
                tvContactResult.setText("Контакт найден:\n" + found.toString());
                Toast.makeText(this, "Контакт найден: " + found.getName(), Toast.LENGTH_SHORT).show();
            } else {
                tvContactResult.setText("Контакт с номером " + phone + " не найден");
                Toast.makeText(this, "Контакт не найден", Toast.LENGTH_SHORT).show();
            }
        });

        btnUpdate.setOnClickListener(v -> {
            String oldPhone = editContactPhone.getText().toString().trim();
            String newName = editContactName.getText().toString().trim();
            String newPhone = editContactPhone.getText().toString().trim();
            String newEmail = editContactEmail.getText().toString().trim();
            String newAddress = editContactAddress.getText().toString().trim();
            String newAgeStr = editContactAge.getText().toString().trim();

            if (oldPhone.isEmpty()) {
                Toast.makeText(this, "Введите номер телефона контакта для обновления", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newName.isEmpty()) {
                Toast.makeText(this, "Введите новое имя", Toast.LENGTH_SHORT).show();
                return;
            }

            int newAge = newAgeStr.isEmpty() ? 0 : Integer.parseInt(newAgeStr);

            if (databaseHelper.updateContact(oldPhone, newName, newPhone, newEmail, newAddress, newAge)) {
                Toast.makeText(this, "Контакт обновлен!", Toast.LENGTH_SHORT).show();
                tvContactResult.setText("Контакт с номером " + oldPhone + " обновлен");
            } else {
                Toast.makeText(this, "Контакт не найден или ошибка обновления", Toast.LENGTH_SHORT).show();
            }
        });

        btnDelete.setOnClickListener(v -> {
            String phone = editContactPhone.getText().toString().trim();
            if (phone.isEmpty()) {
                Toast.makeText(this, "Введите номер телефона для удаления", Toast.LENGTH_SHORT).show();
                return;
            }

            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setTitle("Удаление контакта");
            builder.setMessage("Вы уверены, что хотите удалить контакт с номером " + phone + "?");
            builder.setPositiveButton("Да", (dialog, which) -> {
                if (databaseHelper.deleteContact(phone)) {
                    Toast.makeText(this, "Контакт удален", Toast.LENGTH_SHORT).show();
                    clearContactFields();
                    tvContactResult.setText("Контакт с номером " + phone + " удален");
                } else {
                    Toast.makeText(this, "Контакт не найден", Toast.LENGTH_SHORT).show();
                }
            });
            builder.setNegativeButton("Нет", null);
            builder.show();
        });

        btnShowAll.setOnClickListener(v -> {
            String allContacts = databaseHelper.getAllContactsAsString();
            tvContactResult.setText("ВСЕ КОНТАКТЫ:\n" + allContacts);
            Toast.makeText(this, "Загружено " + databaseHelper.getAllContacts().size() + " контактов", Toast.LENGTH_SHORT).show();
        });
    }

    private void clearContactFields() {
        editContactName.setText("");
        editContactPhone.setText("");
        editContactEmail.setText("");
        editContactAddress.setText("");
        editContactAge.setText("");
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(STATE_FILENAME, editFileName.getText().toString());
        outState.putString(STATE_FILECONTENT, editFileContent.getText().toString());
        outState.putString("savedFileContent", tvFileContent.getText().toString());
        outState.putString("savedExternalContent", tvExternalContent.getText().toString());

        Toast.makeText(this, "Состояние сохранено при повороте", Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Разрешения получены", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Разрешения не получены. Внешнее хранилище не будет работать", Toast.LENGTH_LONG).show();
            }
        }
    }
}