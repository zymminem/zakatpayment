package com.example.zakatpayment;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import com.example.zakatpayment.databinding.ActivityMainBinding; // Import ViewBinding class

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // 1. Declare the binding variable
    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // 2. Inflate the layout using View Binding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // 3. Set the custom toolbar as the support action bar
        setSupportActionBar(binding.myToolbar);

        // 4. Set OnClickListener for the Calculate button
        binding.btnCalculate.setOnClickListener(v -> calculateZakat());

        // 5. Set OnClickListener for the new Reset button
        binding.btnReset.setOnClickListener(v -> resetForm());
    }

    // 6. Inflate the menu into the toolbar
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    // 7. Handle clicks on menu items
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();

        if (itemId == R.id.menu_about) {
            Intent aboutIntent = new Intent(this, AboutActivity.class);
            startActivity(aboutIntent);
            Toast.makeText(this, "About action clicked!", Toast.LENGTH_SHORT).show();
            return true;
        } else if (itemId == R.id.menu_share) {
            // Example: Share the app link
            try {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Zakat Gold Calculator");
                String shareMessage = "Check out this Zakat Gold Calculator app:\n\n";
                shareMessage += "https://play.google.com/store/apps/details?id=" + getPackageName();
                shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
                startActivity(Intent.createChooser(shareIntent, "Share via"));
            } catch (Exception e) {
                Toast.makeText(this, "Unable to share at this moment.", Toast.LENGTH_SHORT).show();
            }
            return true;
        } else {
            return super.onOptionsItemSelected(item);
        }
    }


    /**
     * Clears all input fields and resets the result text views to their default state.
     */
    private void resetForm() {
        binding.etWeightGrams.setText("");
        binding.etGoldValue.setText("");
        binding.rgGoldType.check(R.id.rb_keep); // Reset to default selection

        // Reset result text
        binding.tvTotalValue.setText(getString(R.string.total_gold_value_rm));
        binding.tvThresholdUsed.setText(getString(R.string.zakat_threshold_used));
        binding.tvPayableValue.setText(getString(R.string.zakat_payable_value_rm));
        binding.tvZakatDue.setText(getString(R.string.total_zakat_due));
        binding.tvStatusMessage.setText(getString(R.string.enter_values_above_to_calculate));

        // Clear any previous errors
        binding.etWeightGrams.setError(null);
        binding.etGoldValue.setError(null);

        // Set focus back to the first input field
        binding.etWeightGrams.requestFocus();
    }

    private void calculateZakat() {

        // INPUT VALIDATION
        String weightStr = binding.etWeightGrams.getText() != null ? binding.etWeightGrams.getText().toString().trim() : "";
        String valueStr = binding.etGoldValue.getText() != null ? binding.etGoldValue.getText().toString().trim() : "";

        if (weightStr.isEmpty()) {
            binding.etWeightGrams.setError(getString(R.string.error_enter_gold_weight));
            binding.etWeightGrams.requestFocus();
            return;
        }
        if (valueStr.isEmpty()) {
            binding.etGoldValue.setError(getString(R.string.error_enter_gold_value));
            binding.etGoldValue.requestFocus();
            return;
        }

        double weight = Double.parseDouble(weightStr);
        double price = Double.parseDouble(valueStr);

        if (weight <= 0) {
            binding.etWeightGrams.setError(getString(R.string.error_weight_must_be_positive));
            binding.etWeightGrams.requestFocus();
            return;
        }
        if (price <= 0) {
            binding.etGoldValue.setError(getString(R.string.error_price_must_be_positive));
            binding.etGoldValue.requestFocus();
            return;
        }

        // Determine nisab based on type
        int selectedId = binding.rgGoldType.getCheckedRadioButtonId();
        int nisab = (selectedId == R.id.rb_keep) ? 85 : 200;

        // Calculations
        double totalValue = weight * price;
        double zakatWeight = (weight > nisab) ? (weight - nisab) : 0;
        double payableValue = zakatWeight * price; // This is the value of the gold that is liable for zakat
        double totalZakat = payableValue * 0.025;

        // Display results using String.format with Locale for consistency
        binding.tvTotalValue.setText(String.format(Locale.getDefault(), "Total Gold Value: RM %.2f", totalValue));
        binding.tvThresholdUsed.setText(String.format(Locale.getDefault(), "Zakat Threshold Used: %dg", nisab));
        binding.tvPayableValue.setText(String.format(Locale.getDefault(), "Zakat Payable Value: RM %.2f", payableValue));
        binding.tvZakatDue.setText(String.format(Locale.getDefault(), "Total Zakat Due: RM %.2f", totalZakat));


        if (totalZakat > 0) {
            binding.tvStatusMessage.setText(getString(R.string.zakat_required));
        } else {
            binding.tvStatusMessage.setText(getString(R.string.no_zakat_required));
        }
    }
}
