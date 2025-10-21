package com.rbs.app.hitungluas;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar; // <-- IMPORT TOOLBAR
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // Deklarasi komponen UI
    private Toolbar toolbar; // <-- Variabel baru untuk Toolbar
    private Spinner spinnerShapes;
    private TextInputLayout inputLayout1, inputLayout2;
    private TextInputEditText edt1, edt2;
    private Button btnHitung, btnReset;
    private TextView txtLuas, txtKeliling;
    private CardView cardHasil;
    private ScrollView mainLayout;
    private AnimationDrawable animationDrawable;

    private LinearLayout unitConverterContainer;
    private LinearLayout historyContainer, historyItemContainer;
    private List<String> historyList = new ArrayList<>();
    private double currentLuas = 0;
    private double currentKeliling = 0;
    private String[] shapes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();

        // ** PERUBAHAN: Set Toolbar sebagai ActionBar **
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(""); // Kosongkan judul default jika ada
        }

        startBackgroundAnimation();
        setupSpinner();
        setupButtons();
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar); // <-- Hubungkan Toolbar
        mainLayout = findViewById(R.id.main_layout);
        spinnerShapes = findViewById(R.id.spinner_shapes);
        inputLayout1 = findViewById(R.id.input_layout_1);
        inputLayout2 = findViewById(R.id.input_layout_2);
        edt1 = findViewById(R.id.edt_1);
        edt2 = findViewById(R.id.edt_2);
        btnHitung = findViewById(R.id.btn_hitung);
        btnReset = findViewById(R.id.btn_reset);
        txtLuas = findViewById(R.id.txt_luas);
        txtKeliling = findViewById(R.id.txt_keliling);
        cardHasil = findViewById(R.id.card_hasil);
        unitConverterContainer = findViewById(R.id.unit_converter_container);
        historyContainer = findViewById(R.id.history_container);
        historyItemContainer = findViewById(R.id.history_item_container);
    }

    private void startBackgroundAnimation() {
        animationDrawable = (AnimationDrawable) mainLayout.getBackground();
        animationDrawable.setEnterFadeDuration(2000);
        animationDrawable.setExitFadeDuration(4000);
        animationDrawable.start();
    }

    private void setupSpinner() {
        shapes = new String[]{"Persegi Panjang", "Segitiga", "Lingkaran", "Trapesium", "Jajar Genjang", "Belah Ketupat"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_selected_item, shapes);
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerShapes.setAdapter(adapter);
        spinnerShapes.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateUIForShape(position);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void updateUIForShape(int position) {
        resetFields();
        switch (position) {
            case 0: inputLayout1.setHint("Panjang"); inputLayout2.setHint("Lebar"); inputLayout1.setVisibility(View.VISIBLE); inputLayout2.setVisibility(View.VISIBLE); break;
            case 1: inputLayout1.setHint("Alas"); inputLayout2.setHint("Tinggi"); inputLayout1.setVisibility(View.VISIBLE); inputLayout2.setVisibility(View.VISIBLE); break;
            case 2: inputLayout1.setHint("Jari-jari"); inputLayout1.setVisibility(View.VISIBLE); inputLayout2.setVisibility(View.GONE); break;
            case 3: inputLayout1.setHint("Jumlah Sisi Sejajar (a+b)"); inputLayout2.setHint("Tinggi"); inputLayout1.setVisibility(View.VISIBLE); inputLayout2.setVisibility(View.VISIBLE); break;
            case 4: inputLayout1.setHint("Alas"); inputLayout2.setHint("Tinggi"); inputLayout1.setVisibility(View.VISIBLE); inputLayout2.setVisibility(View.VISIBLE); break;
            case 5: inputLayout1.setHint("Diagonal 1 (d1)"); inputLayout2.setHint("Diagonal 2 (d2)"); inputLayout1.setVisibility(View.VISIBLE); inputLayout2.setVisibility(View.VISIBLE); break;
        }
    }

    private void setupButtons() {
        btnHitung.setOnClickListener(v -> calculate());
        btnReset.setOnClickListener(v -> {
            resetFields();
            historyList.clear();
            updateHistoryView();
        });
    }

    private void calculate() {
        hideKeyboard(btnHitung);
        int selectedPosition = spinnerShapes.getSelectedItemPosition();

        String value1Str = edt1.getText().toString();
        String value2Str = edt2.getText().toString();

        inputLayout1.setError(null);
        inputLayout2.setError(null);

        if (value1Str.isEmpty()) {
            inputLayout1.setError("Field ini tidak boleh kosong");
            return;
        }
        if (inputLayout2.getVisibility() == View.VISIBLE && value2Str.isEmpty()) {
            inputLayout2.setError("Field ini tidak boleh kosong");
            return;
        }

        double value1 = Double.parseDouble(value1Str);
        double value2 = (inputLayout2.getVisibility() == View.VISIBLE) ? Double.parseDouble(value2Str) : 0;
        double luas = 0, keliling = 0;

        switch (selectedPosition) {
            case 0: luas = value1 * value2; keliling = 2 * (value1 + value2); break;
            case 1: luas = 0.5 * value1 * value2; double sisiMiring = Math.sqrt(Math.pow(value1, 2) + Math.pow(value2, 2)); keliling = value1 + value2 + sisiMiring; break;
            case 2: luas = Math.PI * value1 * value1; keliling = 2 * Math.PI * value1; break;
            case 3: luas = 0.5 * value1 * value2; keliling = 0; break;
            case 4: luas = value1 * value2; keliling = 0; break;
            case 5: luas = 0.5 * value1 * value2; double sisi = Math.sqrt(Math.pow(0.5 * value1, 2) + Math.pow(0.5 * value2, 2)); keliling = 4 * sisi; break;
        }

        currentLuas = luas;
        currentKeliling = keliling;

        txtLuas.setText(String.format("%.2f", luas));
        if (keliling > 0) {
            txtKeliling.setText(String.format("%.2f", keliling));
        } else {
            txtKeliling.setText("-");
        }
        cardHasil.setVisibility(View.VISIBLE);

        String shapeName = spinnerShapes.getSelectedItem().toString();
        String detail = String.format("Luas: %.2f, Keliling: %s", luas, (keliling > 0) ? String.format("%.2f", keliling) : "-");
        addToHistory(shapeName, detail);
        setupUnitConverter();
    }

    private void setupUnitConverter() {
        unitConverterContainer.removeAllViews();
        String[] units = {"cm", "m", "inch", "ft", "mm", "km"};
        double[] areaFactors = {1.0, 0.0001, 0.155, 0.00107639, 100.0, 1e-10};
        double[] lengthFactors = {1.0, 0.01, 0.393701, 0.0328084, 10.0, 1e-5};

        for (int i = 0; i < units.length; i++) {
            TextView unitChip = (TextView) LayoutInflater.from(this).inflate(R.layout.unit_chip, unitConverterContainer, false);
            unitChip.setText(units[i]);

            final int index = i;
            unitChip.setOnClickListener(v -> {
                double convertedLuas = currentLuas * areaFactors[index];
                double convertedKeliling = currentKeliling * lengthFactors[index];
                txtLuas.setText(String.format("%.2f", convertedLuas));
                if (currentKeliling > 0) {
                    txtKeliling.setText(String.format("%.2f", convertedKeliling));
                }

                for (int j = 0; j < unitConverterContainer.getChildCount(); j++) {
                    TextView chip = (TextView) unitConverterContainer.getChildAt(j);
                    chip.setBackgroundResource(R.drawable.unit_chip_unselected);
                    chip.setTextColor(ContextCompat.getColor(this, R.color.white));
                }
                v.setBackgroundResource(R.drawable.unit_chip_selected);
                ((TextView) v).setTextColor(ContextCompat.getColor(this, R.color.textColorPrimary));
            });

            if (i == 0) {
                unitChip.setBackgroundResource(R.drawable.unit_chip_selected);
                unitChip.setTextColor(ContextCompat.getColor(this, R.color.textColorPrimary));
            }

            unitConverterContainer.addView(unitChip);
        }
    }

    private void addToHistory(String title, String detail) {
        historyList.add(0, title + "|" + detail);
        if (historyList.size() > 5) {
            historyList.remove(historyList.size() - 1);
        }
        updateHistoryView();
    }

    private void updateHistoryView() {
        historyItemContainer.removeAllViews();
        if (historyList.isEmpty()) {
            historyContainer.setVisibility(View.GONE);
            return;
        }
        historyContainer.setVisibility(View.VISIBLE);

        LayoutInflater inflater = LayoutInflater.from(this);
        for (String history : historyList) {
            View itemView = inflater.inflate(R.layout.history_item, historyItemContainer, false);
            TextView tvTitle = itemView.findViewById(R.id.tv_history_title);
            TextView tvDetail = itemView.findViewById(R.id.tv_history_detail);

            String[] parts = history.split("\\|");
            tvTitle.setText(parts[0]);
            tvDetail.setText(parts[1]);

            historyItemContainer.addView(itemView);
        }
    }

    private void resetFields() {
        edt1.setText("");
        edt2.setText("");
        cardHasil.setVisibility(View.GONE);
        inputLayout1.setError(null);
        inputLayout2.setError(null);
        edt1.requestFocus();
    }

    private void hideKeyboard(View view) {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }


    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_share) {
            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            String shareBody = "Coba aplikasi Kalkulator Geometri yang keren ini!";
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareBody);
            startActivity(Intent.createChooser(shareIntent, "Bagikan menggunakan"));
            return true;
        } else if (id == R.id.action_about) {
            Intent aboutIntent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(aboutIntent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}