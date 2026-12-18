package com.example.productcard;

import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Paint;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.productcard.databinding.ActivityMainBinding;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    private final ActivityResultLauncher<String> exportLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("text/plain"), uri -> {
                if (uri != null) {
                    writeProductToFile(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.priceOld.setPaintFlags(binding.priceOld.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);

        binding.tabDescription.setOnClickListener(v -> selectTab(0));
        binding.tabSpecs.setOnClickListener(v -> selectTab(1));
        binding.tabReviews.setOnClickListener(v -> selectTab(2));

        binding.btnShare.setOnClickListener(v -> {
            String text = getString(
                    R.string.share_text,
                    binding.productTitle.getText().toString(),
                    binding.priceSale.getText().toString(),
                    binding.discountBadge.getText().toString()
            );
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, text);
            startActivity(Intent.createChooser(intent, getString(R.string.btn_share)));
        });

        binding.btnExport.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.dialog_export_title)
                        .setMessage(R.string.dialog_export_message)
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(android.R.string.ok, (dialog, which) ->
                                exportLauncher.launch("product_card.txt"))
                        .show()
        );

        binding.btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(this, AboutActivity.class);
            startActivity(intent);
        });
    }

    private void selectTab(int index) {
        int activeColor = ContextCompat.getColor(this, R.color.shop_accent);
        int defaultColor = ContextCompat.getColor(this, R.color.shop_on_surface);

        binding.tabDescription.setTextColor(index == 0 ? activeColor : defaultColor);
        binding.tabSpecs.setTextColor(index == 1 ? activeColor : defaultColor);
        binding.tabReviews.setTextColor(index == 2 ? activeColor : defaultColor);

        if (index == 0) {
            binding.productDetailsText.setText(R.string.text_description);
        } else if (index == 1) {
            binding.productDetailsText.setText(R.string.text_specs);
        } else {
            binding.productDetailsText.setText(R.string.text_reviews);
        }
    }

    private void writeProductToFile(Uri uri) {
        boolean isDark = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        String themeName = isDark ? "dark" : getString(R.string.theme_name);

        StringBuilder sb = new StringBuilder();
        sb.append("Тема: ").append(themeName).append("\n");
        sb.append("Товар: ").append(binding.productTitle.getText()).append("\n");
        sb.append("Цена со скидкой: ").append(binding.priceSale.getText()).append("\n");
        sb.append("Старая цена: ").append(binding.priceOld.getText()).append("\n");
        sb.append("Акция: ").append(binding.discountBadge.getText()).append("\n\n");
        sb.append("Описание:\n").append(getString(R.string.text_description)).append("\n\n");
        sb.append("Характеристики:\n").append(getString(R.string.text_specs)).append("\n");

        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out != null) {
                out.write(sb.toString().getBytes(StandardCharsets.UTF_8));
                Toast.makeText(this, R.string.export_success, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, R.string.export_error, Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}