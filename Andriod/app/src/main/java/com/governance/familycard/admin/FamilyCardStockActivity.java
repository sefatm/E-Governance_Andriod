package com.governance.familycard.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.governance.R;
import com.governance.etender.api.AdminSession;
import com.governance.familycard.admin.adapter.TcbStockAdapter;
import com.governance.familycard.api.TcbRetrofitClient;
import com.governance.familycard.model.TcbStock;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FamilyCardStockActivity extends AppCompatActivity {

    private RecyclerView rvStock;
    private SwipeRefreshLayout swipeRefresh;
    private View layoutEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_familycard_stock);

        rvStock      = findViewById(R.id.rvStock);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        layoutEmpty  = findViewById(R.id.layoutEmpty);

        rvStock.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());
        findViewById(R.id.fabAdd).setOnClickListener(v -> showAddStockDialog());

        swipeRefresh.setOnRefreshListener(this::loadStock);

        loadStock();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!AdminSession.isLoggedIn(this)) {
            finish();
        }
    }

    private void loadStock() {
        swipeRefresh.setRefreshing(true);
        TcbRetrofitClient.getApiService().getAllStock(AdminSession.getToken(this)).enqueue(new Callback<List<TcbStock>>() {
            @Override
            public void onResponse(Call<List<TcbStock>> call, Response<List<TcbStock>> response) {
                swipeRefresh.setRefreshing(false);
                List<TcbStock> stocks = response.isSuccessful() && response.body() != null
                        ? response.body() : new ArrayList<>();

                if (stocks.isEmpty()) {
                    layoutEmpty.setVisibility(View.VISIBLE);
                    rvStock.setVisibility(View.GONE);
                } else {
                    layoutEmpty.setVisibility(View.GONE);
                    rvStock.setVisibility(View.VISIBLE);
                    rvStock.setAdapter(new TcbStockAdapter(stocks));
                }
            }

            @Override
            public void onFailure(Call<List<TcbStock>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(FamilyCardStockActivity.this, "Data load করতে সমস্যা হয়েছে।", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddStockDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_stock, null);

        TextInputEditText etBatchLabel = view.findViewById(R.id.etBatchLabel);
        TextInputEditText etWard = view.findViewById(R.id.etWard);
        TextInputEditText etCycleMonth = view.findViewById(R.id.etCycleMonth);
        TextInputEditText etDealerName = view.findViewById(R.id.etDealerName);
        TextInputEditText etOilLitre = view.findViewById(R.id.etOilLitre);
        TextInputEditText etRiceKg = view.findViewById(R.id.etRiceKg);
        TextInputEditText etLentilKg = view.findViewById(R.id.etLentilKg);
        TextInputEditText etSugarKg = view.findViewById(R.id.etSugarKg);
        TextInputEditText etCashAmount = view.findViewById(R.id.etCashAmount);
        TextInputEditText etTotalCards = view.findViewById(R.id.etTotalCards);

        // Default cycle month = current YYYY-MM
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM", Locale.US);
        etCycleMonth.setText(sdf.format(new java.util.Date()));

        new AlertDialog.Builder(this)
                .setTitle("Add New Stock")
                .setView(view)
                .setPositiveButton("Save", (dialog, which) -> {
                    String batchLabel = textOf(etBatchLabel);
                    String ward = textOf(etWard);
                    String cycleMonth = textOf(etCycleMonth);
                    String dealerName = textOf(etDealerName);

                    if (batchLabel.isEmpty() || ward.isEmpty() || cycleMonth.isEmpty()) {
                        Toast.makeText(this, "Batch, Ward and Cycle are required.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Map<String, Object> body = new HashMap<>();
                    body.put("batchLabel", batchLabel);
                    body.put("ward", ward);
                    body.put("cycleMonth", cycleMonth);
                    body.put("dealerName", dealerName);
                    body.put("oilLitre", parseDouble(etOilLitre));
                    body.put("riceKg", parseDouble(etRiceKg));
                    body.put("lentilKg", parseDouble(etLentilKg));
                    body.put("sugarKg", parseDouble(etSugarKg));
                    body.put("cashAmount", parseDouble(etCashAmount));
                    body.put("totalCards", parseInt(etTotalCards));

                    createStock(body);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void createStock(Map<String, Object> body) {
        TcbRetrofitClient.getApiService().createStock(AdminSession.getToken(this), body).enqueue(new Callback<TcbStock>() {
            @Override
            public void onResponse(Call<TcbStock> call, Response<TcbStock> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(FamilyCardStockActivity.this, "Stock added.", Toast.LENGTH_SHORT).show();
                    loadStock();
                } else {
                    Toast.makeText(FamilyCardStockActivity.this, "Failed to add stock.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<TcbStock> call, Throwable t) {
                Toast.makeText(FamilyCardStockActivity.this, "Server connection failed.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private double parseDouble(TextInputEditText et) {
        String s = textOf(et);
        try {
            return s.isEmpty() ? 0 : Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private int parseInt(TextInputEditText et) {
        String s = textOf(et);
        try {
            return s.isEmpty() ? 0 : Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String textOf(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}
