package com.governance.familycard.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.governance.R;
import com.governance.etender.api.AdminSession;
import com.governance.familycard.admin.adapter.DistributionLogAdapter;
import com.governance.familycard.api.TcbRetrofitClient;
import com.governance.familycard.model.DistributionLog;
import com.governance.familycard.model.SessionStatusResponse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class FamilyCardDistributionActivity extends AppCompatActivity {

    private TextInputEditText etWard, etCycleMonth, etDealerName, etCardNo;
    private MaterialButton btnOpenSession, btnCloseSession, btnDistribute;
    private View layoutSessionSetup, cardSessionInfo, layoutScan, cardLastResult;
    private TextView tvSessionCode, tvSessionMeta, tvStockSummary, tvLastResult, tvNoLogs;
    private RecyclerView rvLogs;

    private int currentSessionId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_familycard_distribution);

        etWard          = findViewById(R.id.etWard);
        etCycleMonth    = findViewById(R.id.etCycleMonth);
        etDealerName    = findViewById(R.id.etDealerName);
        etCardNo        = findViewById(R.id.etCardNo);
        btnOpenSession  = findViewById(R.id.btnOpenSession);
        btnCloseSession = findViewById(R.id.btnCloseSession);
        btnDistribute   = findViewById(R.id.btnDistribute);
        layoutSessionSetup = findViewById(R.id.layoutSessionSetup);
        cardSessionInfo = findViewById(R.id.cardSessionInfo);
        layoutScan      = findViewById(R.id.layoutScan);
        cardLastResult  = findViewById(R.id.cardLastResult);
        tvSessionCode   = findViewById(R.id.tvSessionCode);
        tvSessionMeta   = findViewById(R.id.tvSessionMeta);
        tvStockSummary  = findViewById(R.id.tvStockSummary);
        tvLastResult    = findViewById(R.id.tvLastResult);
        tvNoLogs        = findViewById(R.id.tvNoLogs);
        rvLogs          = findViewById(R.id.rvLogs);

        rvLogs.setLayoutManager(new LinearLayoutManager(this));

        // Default cycle month = current YYYY-MM
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM", Locale.US);
        etCycleMonth.setText(sdf.format(new java.util.Date()));

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        btnOpenSession.setOnClickListener(v -> openSession());
        btnCloseSession.setOnClickListener(v -> confirmCloseSession());
        findViewById(R.id.btnScanQr).setOnClickListener(v -> launchQrScanner());
        btnDistribute.setOnClickListener(v -> distribute());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!AdminSession.isLoggedIn(this)) {
            finish();
        }
    }

    private void openSession() {
        String ward = textOf(etWard);
        String cycleMonth = textOf(etCycleMonth);
        String dealerName = textOf(etDealerName);

        if (ward.isEmpty()) { etWard.setError("Required"); return; }
        if (cycleMonth.isEmpty()) { etCycleMonth.setError("Required"); return; }

        Map<String, String> body = new HashMap<>();
        body.put("ward", ward);
        body.put("cycleMonth", cycleMonth);
        body.put("dealerName", dealerName.isEmpty() ? AdminSession.getName(this) : dealerName);

        btnOpenSession.setEnabled(false);
        btnOpenSession.setText("Opening...");

        TcbRetrofitClient.getApiService().openSession(AdminSession.getToken(this), body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                btnOpenSession.setEnabled(true);
                btnOpenSession.setText("Start Session");

                if (response.isSuccessful() && response.body() != null) {
                    Map<String, Object> data = response.body();

                    if (data.containsKey("error")) {
                        Toast.makeText(FamilyCardDistributionActivity.this, String.valueOf(data.get("error")), Toast.LENGTH_LONG).show();
                        return;
                    }

                    Object sessionIdObj = data.get("sessionId");
                    currentSessionId = sessionIdObj != null ? ((Number) sessionIdObj).intValue() : -1;
                    String sessionCode = data.containsKey("sessionCode") ? String.valueOf(data.get("sessionCode")) : "-";

                    tvSessionCode.setText(sessionCode);

                    layoutSessionSetup.setVisibility(View.GONE);
                    cardSessionInfo.setVisibility(View.VISIBLE);
                    layoutScan.setVisibility(View.VISIBLE);

                    loadSessionStatus();
                } else {
                    String msg = "Failed to start session.";
                    if (response.errorBody() != null) {
                        try {
                            String err = response.errorBody().string();
                            if (err.contains("error")) {
                                msg = err.replaceAll(".*\"error\"\\s*:\\s*\"([^\"]*)\".*", "$1");
                            } else if (err.contains("message")) {
                                msg = err.replaceAll(".*\"message\"\\s*:\\s*\"([^\"]*)\".*", "$1");
                            }
                        } catch (Exception ignored) { }
                    }
                    Toast.makeText(FamilyCardDistributionActivity.this, msg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                btnOpenSession.setEnabled(true);
                btnOpenSession.setText("Start Session");
                Toast.makeText(FamilyCardDistributionActivity.this, "Server connection failed.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadSessionStatus() {
        if (currentSessionId == -1) return;

        TcbRetrofitClient.getApiService().getSessionStatus(AdminSession.getToken(this), currentSessionId)
                .enqueue(new Callback<SessionStatusResponse>() {
                    @Override
                    public void onResponse(Call<SessionStatusResponse> call, Response<SessionStatusResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            SessionStatusResponse data = response.body();

                            if (data.getSession() != null) {
                                int scanned = data.getSession().getTotalScanned();
                                tvSessionMeta.setText("Ward " + data.getSession().getWard()
                                        + "  •  " + data.getSession().getCycleMonth()
                                        + "  •  Scanned: " + scanned);
                            }

                            if (data.getStock() != null) {
                                Map<String, Object> stock = data.getStock();
                                tvStockSummary.setText("Remaining: Oil " + numStr(stock.get("oilLitre")) + " L, "
                                        + "Rice " + numStr(stock.get("riceKg")) + " KG, "
                                        + "Pulse " + numStr(stock.get("lentilKg")) + " KG, "
                                        + "Sugar " + numStr(stock.get("sugarKg")) + " KG, "
                                        + "Cash ৳" + numStr(stock.get("cashAmount"))
                                        + "\nCard: " + numStr(stock.get("distributed")) + " / " + numStr(stock.get("totalCards")));
                            }

                            List<DistributionLog> logs = data.getLogs() != null ? data.getLogs() : new ArrayList<>();
                            if (logs.isEmpty()) {
                                tvNoLogs.setVisibility(View.VISIBLE);
                                rvLogs.setVisibility(View.GONE);
                            } else {
                                tvNoLogs.setVisibility(View.GONE);
                                rvLogs.setVisibility(View.VISIBLE);
                                // most recent first
                                List<DistributionLog> reversed = new ArrayList<>(logs);
                                java.util.Collections.reverse(reversed);
                                rvLogs.setAdapter(new DistributionLogAdapter(reversed));
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<SessionStatusResponse> call, Throwable t) { }
                });
    }

    private void distribute() {
        String cardNo = textOf(etCardNo);
        if (cardNo.isEmpty()) { etCardNo.setError("Required"); return; }
        if (currentSessionId == -1) {
            Toast.makeText(this, "Please start a session first.", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> body = new HashMap<>();
        body.put("sessionId", currentSessionId);
        body.put("cardNo", cardNo);

        btnDistribute.setEnabled(false);
        btnDistribute.setText("Distributing...");

        TcbRetrofitClient.getApiService().scan(AdminSession.getToken(this), body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                btnDistribute.setEnabled(true);
                btnDistribute.setText("Distribute");

                Map<String, Object> data = response.body();

                if (response.isSuccessful() && data != null && Boolean.TRUE.equals(data.get("success"))) {
                    StringBuilder items = new StringBuilder();
                    appendItem(items, "Oil", data.get("oil"), "L");
                    appendItem(items, "Rice", data.get("rice"), "KG");
                    appendItem(items, "Pulse", data.get("lentil"), "KG");
                    appendItem(items, "Sugar", data.get("sugar"), "KG");
                    Object cash = data.get("cash");
                    if (cash != null && ((Number) cash).doubleValue() > 0) {
                        if (items.length() > 0) items.append(", ");
                        items.append("Cash: ৳").append(numStr(cash));
                    }

                    String holderName = data.get("holderName") != null ? String.valueOf(data.get("holderName")) : "-";
                    tvLastResult.setText("Given to " + holderName + ": " + items);
                    cardLastResult.setVisibility(View.VISIBLE);

                    etCardNo.setText("");
                    loadSessionStatus();
                } else {
                    String msg = "Failed to distribute.";
                    if (data != null && data.get("message") != null) {
                        msg = String.valueOf(data.get("message"));
                    } else if (response.errorBody() != null) {
                        try {
                            String err = response.errorBody().string();
                            if (err.contains("message")) {
                                msg = err.replaceAll(".*\"message\"\\s*:\\s*\"([^\"]*)\".*", "$1");
                            }
                        } catch (Exception ignored) { }
                    }
                    Toast.makeText(FamilyCardDistributionActivity.this, msg, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                btnDistribute.setEnabled(true);
                btnDistribute.setText("Distribute");
                Toast.makeText(FamilyCardDistributionActivity.this, "Server connection failed.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void appendItem(StringBuilder sb, String label, Object value, String unit) {
        if (value == null) return;
        double v = ((Number) value).doubleValue();
        if (v <= 0) return;
        if (sb.length() > 0) sb.append(", ");
        sb.append(label).append(": ").append(numStr(value)).append(" ").append(unit);
    }

    private void confirmCloseSession() {
        new AlertDialog.Builder(this)
                .setTitle("Close Session")
                .setMessage("Are you sure you want to close this distribution session?")
                .setPositiveButton("Close", (dialog, which) -> closeSession())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void closeSession() {
        if (currentSessionId == -1) return;

        TcbRetrofitClient.getApiService().closeSession(AdminSession.getToken(this), currentSessionId)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                        Toast.makeText(FamilyCardDistributionActivity.this, "Session closed.", Toast.LENGTH_SHORT).show();
                        resetToSetup();
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                        Toast.makeText(FamilyCardDistributionActivity.this, "Server connection failed.", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void resetToSetup() {
        currentSessionId = -1;
        layoutSessionSetup.setVisibility(View.VISIBLE);
        cardSessionInfo.setVisibility(View.GONE);
        layoutScan.setVisibility(View.GONE);
        cardLastResult.setVisibility(View.GONE);
        etCardNo.setText("");
    }

    private String numStr(Object value) {
        if (value == null) return "0";
        double v = ((Number) value).doubleValue();
        if (v == Math.floor(v)) {
            return String.format(Locale.US, "%.0f", v);
        }
        return String.format(Locale.US, "%.2f", v);
    }

    private String textOf(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void launchQrScanner() {
        IntentIntegrator integrator = new IntentIntegrator(this);
        integrator.setDesiredBarcodeFormats(IntentIntegrator.QR_CODE);
        integrator.setPrompt("Scan Family Card QR Code");
        integrator.setBeepEnabled(true);
        integrator.setOrientationLocked(true);
        integrator.initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result == null) return;

        if (result.getContents() == null) {
            Toast.makeText(this, "Scan cancelled.", Toast.LENGTH_SHORT).show();
            return;
        }

        String cardNo = extractCardNo(result.getContents());
        etCardNo.setText(cardNo);

        if (currentSessionId != -1) {
            distribute();
        } else {
            Toast.makeText(this, "Start a session first, then distribute.", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Family card QR encodes "CARD:<cardNo>|NID:<nid>" (see FamilyCardPdfService).
     * Falls back to the raw scanned text if it doesn't match this format.
     */
    private String extractCardNo(String qrContent) {
        if (qrContent.startsWith("CARD:")) {
            String afterCard = qrContent.substring(5);
            int pipeIndex = afterCard.indexOf('|');
            return pipeIndex >= 0 ? afterCard.substring(0, pipeIndex) : afterCard;
        }
        return qrContent.trim();
    }
}
