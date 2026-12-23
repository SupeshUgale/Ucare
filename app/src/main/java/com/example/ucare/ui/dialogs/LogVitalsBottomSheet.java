package com.example.ucare.ui.dialogs;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModelProvider;

import com.example.ucare.R;
import com.example.ucare.accessibility.AccessibilityUiHelper;
import com.example.ucare.databinding.DialogLogVitalsBinding;
import com.example.ucare.ui.dashboard.UcareViewModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

/**
 * Validated real input form for Blood Pressure, Blood Sugar, and Date/Time saved to SQLite.
 */
public class LogVitalsBottomSheet extends BottomSheetDialogFragment {

    private DialogLogVitalsBinding binding;
    private UcareViewModel viewModel;
    private final Calendar selectedCalendar = Calendar.getInstance();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = DialogLogVitalsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(UcareViewModel.class);

        updateDateTimeLabel();

        binding.btnPickDateTime.setOnClickListener(v -> showDateThenTimePicker());
        binding.btnSaveVitals.setOnClickListener(v -> submitForm());

        viewModel.getLargeTextEnabled().observe(getViewLifecycleOwner(), enabled ->
                AccessibilityUiHelper.applyLargeText(binding.getRoot(), Boolean.TRUE.equals(enabled)));
    }

    private void showDateThenTimePicker() {
        new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    selectedCalendar.set(Calendar.YEAR, year);
                    selectedCalendar.set(Calendar.MONTH, month);
                    selectedCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    new TimePickerDialog(
                            requireContext(),
                            (timeView, hourOfDay, minute) -> {
                                selectedCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                                selectedCalendar.set(Calendar.MINUTE, minute);
                                updateDateTimeLabel();
                            },
                            selectedCalendar.get(Calendar.HOUR_OF_DAY),
                            selectedCalendar.get(Calendar.MINUTE),
                            false
                    ).show();
                },
                selectedCalendar.get(Calendar.YEAR),
                selectedCalendar.get(Calendar.MONTH),
                selectedCalendar.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void updateDateTimeLabel() {
        String formatted = new SimpleDateFormat("MMM d, yyyy • hh:mm a", Locale.getDefault())
                .format(selectedCalendar.getTime());
        binding.tvSelectedDateTime.setText("Date/Time: " + formatted);
    }

    private void submitForm() {
        String sysStr = binding.etSystolic.getText() != null ? binding.etSystolic.getText().toString().trim() : "";
        String diaStr = binding.etDiastolic.getText() != null ? binding.etDiastolic.getText().toString().trim() : "";
        String sugarStr = binding.etBloodSugar.getText() != null ? binding.etBloodSugar.getText().toString().trim() : "";

        if (TextUtils.isEmpty(sysStr) || TextUtils.isEmpty(diaStr) || TextUtils.isEmpty(sugarStr)) {
            Toast.makeText(requireContext(), "Please enter Systolic BP, Diastolic BP, and Blood Sugar.", Toast.LENGTH_LONG).show();
            return;
        }

        int sys;
        int dia;
        int sugar;
        try {
            sys = Integer.parseInt(sysStr);
            dia = Integer.parseInt(diaStr);
            sugar = Integer.parseInt(sugarStr);
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), "Please enter valid whole numbers.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (sys < 60 || sys > 260 || dia < 30 || dia > 160 || sugar < 30 || sugar > 650) {
            Toast.makeText(requireContext(), "Please enter realistic clinical values (BP 60-260 / 30-160, Sugar 30-650).", Toast.LENGTH_LONG).show();
            return;
        }

        String context = "Fasting";
        int checkedId = binding.chipGroupSugarContext.getCheckedChipId();
        if (checkedId == R.id.chipPostMeal) {
            context = "Post-Meal";
        } else if (checkedId == R.id.chipRandom) {
            context = "Random";
        }

        String dateTimeFormatted = new SimpleDateFormat("MMM d, yyyy • hh:mm a", Locale.getDefault())
                .format(selectedCalendar.getTime());
        String notes = binding.etVitalNotes.getText() != null ? binding.etVitalNotes.getText().toString().trim() : "";

        viewModel.saveVitalRecord(sys, dia, sugar, context, dateTimeFormatted, selectedCalendar.getTimeInMillis(), notes);
        Toast.makeText(requireContext(), "Vitals saved: " + sys + "/" + dia + " mmHg, " + sugar + " mg/dL", Toast.LENGTH_LONG).show();
        dismiss();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
