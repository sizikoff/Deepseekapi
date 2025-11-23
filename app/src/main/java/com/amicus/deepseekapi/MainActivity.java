package com.amicus.deepseekapi;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.anjlab.android.iab.v3.BillingProcessor;
import com.anjlab.android.iab.v3.PurchaseInfo;

public class MainActivity extends AppCompatActivity {

    BillingProcessor bp;
    String LICENSE_KEY="";
    String PRODUCT_ID ="remove_ads";
    String SUBSCR_ID ="premium_sub";
    Button pur;
    Button sub;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        pur = findViewById(R.id.purchase);
        sub = findViewById(R.id.subscrip);
        bp = new BillingProcessor(this, LICENSE_KEY, new BillingProcessor.IBillingHandler() {
            @Override
            public void onProductPurchased(@NonNull String productId, @Nullable PurchaseInfo purchaseInfo) {
                if(productId.equals(PRODUCT_ID)){
                    Toast.makeText(MainActivity.this, "Покупка совершена", Toast.LENGTH_SHORT).show();
                    savePremiumStatus(true);
                } else if (productId.equals(SUBSCR_ID)) {
                    Toast.makeText(MainActivity.this, "Подписка активна", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onPurchaseHistoryRestored() {
                for(String id:bp.listOwnedSubscriptions()){
                    if (id.equals(SUBSCR_ID)) {
                        savePremiumStatus(true);
                    }
                }

                for(String id:bp.listOwnedProducts()){
                    if (id.equals(PRODUCT_ID)) {
                        savePremiumStatus(true);
                    }
                }
                Toast.makeText(MainActivity.this, "История покупок восстановлена", Toast.LENGTH_SHORT).show();
            }
            @Override
            public void onBillingError(int errorCode, @Nullable Throwable throwable) {
                Toast.makeText(MainActivity.this, "Ошибка покупки "+ errorCode , Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onBillingInitialized() {
                if (bp.isPurchased(PRODUCT_ID)) {
                    Toast.makeText(MainActivity.this, "Покупка уже сделана", Toast.LENGTH_SHORT).show();
                    savePremiumStatus(true);
                }else {
                    savePremiumStatus(false);
                }

                if(bp.isSubscribed(SUBSCR_ID)){
                    Toast.makeText(MainActivity.this, "подписка уже есть", Toast.LENGTH_SHORT).show();
                    savePremiumStatus(true);
                }else {
                    savePremiumStatus(false);
                }
            }
        });

        pur.setOnClickListener(v->{
            if (bp.isInitialized()) {
                bp.purchase(this,PRODUCT_ID);
            }else {
                Toast.makeText(this, "Инициализация еще не завершена", Toast.LENGTH_SHORT).show();
            }
        });

        sub.setOnClickListener(v->{
            if (bp.isInitialized()) {
                bp.subscribe(this,SUBSCR_ID);
            }
        });

    }

    private boolean isPremiumUser() {
        SharedPreferences prefs = getSharedPreferences("my_prefs",MODE_PRIVATE);
        return prefs.getBoolean("is_premium",false);
    }

    public void onManageSubscript(View view){
        Intent browseIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/account/subscriptions"));
        startActivity(browseIntent);
    }

    private void savePremiumStatus(boolean isPremium) {
        SharedPreferences prefs = getSharedPreferences("my_prefs",MODE_PRIVATE);
        prefs.edit().putBoolean("is_premium",isPremium).apply();
    }


    @Override
    protected void onDestroy() {
        if (bp != null){
            bp.release();
        }
        super.onDestroy();
    }
}