package com.example.pr5_lapikova;

import android.os.Bundle;
import android.os.Environment;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

public class ExternalStorageReaderActivity extends AppCompatActivity {

    private TextView tvReadContent;
    private Button btnRead, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_external_storage_reader);

        tvReadContent = findViewById(R.id.tvReadContent);
        btnRead = findViewById(R.id.btnReadInSecondActivity);
        btnBack = findViewById(R.id.btnBack);

        btnRead.setOnClickListener(v -> readExternalFile());

        btnBack.setOnClickListener(v -> finish());
    }

    private void readExternalFile() {
        if (!Environment.getExternalStorageState().equals(Environment.MEDIA_MOUNTED)) {
            Toast.makeText(this, "Внешнее хранилище недоступно", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            File storageDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
            File file = new File(storageDir, "example.txt");

            if (!file.exists()) {
                tvReadContent.setText("Файл не найден!\n\nСначала создайте файл в главной активности, нажав 'Записать во внешнее хранилище'");
                Toast.makeText(this, "Файл example.txt не найден", Toast.LENGTH_SHORT).show();
                return;
            }

            StringBuilder text = new StringBuilder();
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                text.append(line);
                text.append('\n');
            }
            br.close();

            String content = text.toString().trim();
            if (content.isEmpty()) {
                tvReadContent.setText("Файл пуст");
            } else {
                tvReadContent.setText("Содержимое файла example.txt:\n\n" + content);
            }

            Toast.makeText(this, "Файл успешно прочитан", Toast.LENGTH_SHORT).show();

        } catch (IOException e) {
            e.printStackTrace();
            tvReadContent.setText("Ошибка при чтении файла: " + e.getMessage());
            Toast.makeText(this, "Ошибка чтения: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }
}