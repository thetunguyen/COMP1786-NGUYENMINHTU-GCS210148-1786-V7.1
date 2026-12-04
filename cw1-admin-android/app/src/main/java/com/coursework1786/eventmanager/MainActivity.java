package com.coursework1786.eventmanager;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.coursework1786.eventmanager.sync.SyncScheduler;
import com.coursework1786.eventmanager.ui.EventListFragment;
import com.coursework1786.eventmanager.R;

public class MainActivity extends AppCompatActivity {

    private ConnectivityManager.NetworkCallback networkCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(com.coursework1786.eventmanager.databinding.ActivityMainBinding.inflate(getLayoutInflater()).getRoot());

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, new EventListFragment())
                    .commit();
        }
        registerNetworkCallback();
        SyncScheduler.syncNow(this);
    }

    private void registerNetworkCallback() {
        ConnectivityManager manager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (manager == null) {
            return;
        }
        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(@NonNull Network network) {
                SyncScheduler.syncNow(MainActivity.this);
            }
        };
        manager.registerDefaultNetworkCallback(networkCallback);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (networkCallback != null) {
            ConnectivityManager manager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (manager != null) {
                manager.unregisterNetworkCallback(networkCallback);
            }
        }
    }
}