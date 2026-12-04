package com.coursework1786.eventmanager.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.coursework1786.eventmanager.R;
import com.coursework1786.eventmanager.databinding.DialogSettingsBinding;
import com.coursework1786.eventmanager.sync.ServerSettings;

public class SettingsDialog extends DialogFragment {

    public interface OnUrlSaved {
        void onUrlSaved(String url);
    }

    private DialogSettingsBinding binding;
    private OnUrlSaved listener;

    public void setOnUrlSavedListener(OnUrlSaved listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public android.app.Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        binding = DialogSettingsBinding.inflate(LayoutInflater.from(requireContext()));

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(R.string.settings_title)
                .setView(binding.getRoot())
                .create();

        String current = ServerSettings.getBaseUrl(requireContext());
        binding.etUrl.setText(current.endsWith("/") ? current.substring(0, current.length() - 1) : current);

        binding.btnCancel.setOnClickListener(v -> dismiss());
        binding.btnSave.setOnClickListener(v -> {
            String url = binding.etUrl.getText() == null ? "" : binding.etUrl.getText().toString().trim();
            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                binding.tilUrl.setError(getString(R.string.settings_invalid_url));
                return;
            }
            binding.tilUrl.setError(null);
            ServerSettings.setBaseUrl(requireContext(), url);
            if (listener != null) {
                listener.onUrlSaved(url);
            }
            Toast.makeText(requireContext(), R.string.settings_saved, Toast.LENGTH_SHORT).show();
            dismiss();
        });

        Dialogs.fit(dialog);
        return dialog;
    }
}