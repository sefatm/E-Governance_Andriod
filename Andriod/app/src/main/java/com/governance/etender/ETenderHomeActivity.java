package com.governance.etender;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.governance.R;
import com.governance.etender.adapter.TenderNoticeAdapter;
import com.governance.etender.api.ETenderRetrofitClient;
import com.governance.etender.model.ETenderNotice;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ETenderHomeActivity extends AppCompatActivity {

    private RecyclerView rvNotices;
    private SwipeRefreshLayout swipeRefresh;
    private TextView tabOpen, tabAll, tvAdminAction;
    private android.view.View layoutEmpty;

    private boolean showOpenOnly = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_etender_home);

        android.view.View btnMyBids = findViewById(R.id.btnMyBids);
        if (btnMyBids != null) {
            btnMyBids.setOnClickListener(v ->
                    startActivity(new Intent(this, ETenderBidHistoryActivity.class)));
        }

        rvNotices     = findViewById(R.id.rvNotices);
        swipeRefresh  = findViewById(R.id.swipeRefresh);
        tabOpen       = findViewById(R.id.tabOpen);
        tabAll        = findViewById(R.id.tabAll);
        tvAdminAction = findViewById(R.id.tvAdminAction);
        layoutEmpty   = findViewById(R.id.layoutEmpty);

        rvNotices.setLayoutManager(new LinearLayoutManager(this));

        findViewById(R.id.ivBack).setOnClickListener(v -> finish());

        tabOpen.setOnClickListener(v -> selectTab(true));
        tabAll.setOnClickListener(v -> selectTab(false));

        swipeRefresh.setOnRefreshListener(this::loadNotices);

        tvAdminAction.setVisibility(android.view.View.GONE);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotices();
    }

    private void selectTab(boolean openOnly) {
        showOpenOnly = openOnly;
        if (openOnly) {
            tabOpen.setBackgroundResource(R.drawable.bg_tab_selected);
            tabOpen.setTextColor(getResources().getColor(R.color.module_tender));
            tabAll.setBackground(null);
            tabAll.setTextColor(getResources().getColor(R.color.text_secondary));
        } else {
            tabAll.setBackgroundResource(R.drawable.bg_tab_selected);
            tabAll.setTextColor(getResources().getColor(R.color.module_tender));
            tabOpen.setBackground(null);
            tabOpen.setTextColor(getResources().getColor(R.color.text_secondary));
        }
        loadNotices();
    }

    private void loadNotices() {
        swipeRefresh.setRefreshing(true);
        Call<List<ETenderNotice>> call = showOpenOnly
                ? ETenderRetrofitClient.getApiService().getOpenNotices()
                : ETenderRetrofitClient.getApiService().getAllNotices();

        call.enqueue(new Callback<List<ETenderNotice>>() {
            @Override
            public void onResponse(Call<List<ETenderNotice>> call, Response<List<ETenderNotice>> response) {
                swipeRefresh.setRefreshing(false);
                List<ETenderNotice> notices = response.isSuccessful() && response.body() != null
                        ? response.body() : new ArrayList<>();

                if (notices.isEmpty()) {
                    layoutEmpty.setVisibility(android.view.View.VISIBLE);
                    rvNotices.setVisibility(android.view.View.GONE);
                } else {
                    layoutEmpty.setVisibility(android.view.View.GONE);
                    rvNotices.setVisibility(android.view.View.VISIBLE);
                    rvNotices.setAdapter(new TenderNoticeAdapter(notices, notice -> {
                        Intent intent = new Intent(ETenderHomeActivity.this, ETenderDetailActivity.class);
                        intent.putExtra("tender_id", notice.getId());
                        startActivity(intent);
                    }));
                }
            }

            @Override
            public void onFailure(Call<List<ETenderNotice>> call, Throwable t) {
                swipeRefresh.setRefreshing(false);
                Toast.makeText(ETenderHomeActivity.this, "Failed to load data.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
