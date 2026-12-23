package com.example.ucare.ui.scanner;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.ucare.R;
import com.example.ucare.accessibility.AccessibilityUiHelper;
import com.example.ucare.databinding.FragmentScannerBinding;
import com.example.ucare.domain.PrescriptionOcrParser;
import com.example.ucare.model.OcrScanResult;
import com.example.ucare.ui.dashboard.UcareHostActions;
import com.example.ucare.ui.dashboard.UcareViewModel;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.ExecutionException;

/**
 * CameraX + Google ML Kit OCR Scanner for medical bills and prescriptions.
 * Extracts medicine names, dosages, timings, and total cost, and imports them into Today's Schedule.
 */
public class ScannerFragment extends Fragment {

    private FragmentScannerBinding binding;
    private UcareViewModel viewModel;
    private UcareHostActions hostActions;
    private ImageCapture imageCapture;
    private TextRecognizer textRecognizer;
    private OcrScanResult latestResult;

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    startCameraPreview();
                } else if (binding != null) {
                    binding.tvCameraFallback.setVisibility(View.VISIBLE);
                }
            });

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    runMlKitOcrOnUri("Uploaded Image", uri);
                }
            });

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof UcareHostActions) {
            hostActions = (UcareHostActions) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentScannerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(requireActivity()).get(UcareViewModel.class);
        textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        ensureCameraOrShowFallback();

        com.example.ucare.ui.anim.UcareMotion.attachPressFeedback(binding.btnCaptureOcr);
        com.example.ucare.ui.anim.UcareMotion.attachPressFeedback(binding.btnPickGalleryOcr);
        com.example.ucare.ui.anim.UcareMotion.attachPressFeedback(binding.btnRunSampleBill);
        com.example.ucare.ui.anim.UcareMotion.attachPressFeedback(binding.btnAddScannedMeds);

        binding.btnCaptureOcr.setOnClickListener(v -> captureAndScan());
        binding.btnPickGalleryOcr.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        binding.btnRunSampleBill.setOnClickListener(v -> runSampleBillExtraction());
        binding.btnAddScannedMeds.setOnClickListener(v -> importExtractedMedicines());

        viewModel.getReducedMotionEnabled().observe(getViewLifecycleOwner(), reduced -> {
            if (binding != null) {
                binding.ocrLaserOverlay.refreshAnimationState();
            }
        });

        viewModel.getLargeTextEnabled().observe(getViewLifecycleOwner(), enabled ->
                AccessibilityUiHelper.applyLargeText(binding.getRoot(), Boolean.TRUE.equals(enabled)));
    }

    private void ensureCameraOrShowFallback() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startCameraPreview();
        } else {
            binding.tvCameraFallback.setVisibility(View.VISIBLE);
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void startCameraPreview() {
        if (binding == null) {
            return;
        }
        binding.tvCameraFallback.setVisibility(View.GONE);
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(requireContext());
        cameraProviderFuture.addListener(() -> {
            if (!isAdded() || binding == null) {
                return;
            }
            try {
                ProcessCameraProvider provider = cameraProviderFuture.get();
                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(binding.cameraPreviewView.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build();

                provider.unbindAll();
                provider.bindToLifecycle(getViewLifecycleOwner(), CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture);
            } catch (ExecutionException | InterruptedException | IllegalArgumentException e) {
                binding.tvCameraFallback.setVisibility(View.VISIBLE);
            }
        }, ContextCompat.getMainExecutor(requireContext()));
    }

    private void captureAndScan() {
        if (imageCapture == null) {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
            return;
        }
        File tempFile;
        try {
            tempFile = File.createTempFile("ucare_ocr_", ".jpg", requireContext().getCacheDir());
        } catch (IOException e) {
            Toast.makeText(requireContext(), "Unable to prepare camera capture.", Toast.LENGTH_SHORT).show();
            return;
        }

        ImageCapture.OutputFileOptions outputOptions = new ImageCapture.OutputFileOptions.Builder(tempFile).build();
        imageCapture.takePicture(outputOptions, ContextCompat.getMainExecutor(requireContext()),
                new ImageCapture.OnImageSavedCallback() {
                    @Override
                    public void onImageSaved(@NonNull ImageCapture.OutputFileResults outputFileResults) {
                        if (!isAdded()) {
                            return;
                        }
                        runMlKitOcrOnUri("Camera Capture", Uri.fromFile(tempFile));
                    }

                    @Override
                    public void onError(@NonNull ImageCaptureException exception) {
                        if (isAdded()) {
                            Toast.makeText(requireContext(), "Camera capture failed. Try Upload Photo or Sample Bill.", Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void runMlKitOcrOnUri(String sourceLabel, Uri uri) {
        try {
            InputImage image = InputImage.fromFilePath(requireContext(), uri);
            textRecognizer.process(image)
                    .addOnSuccessListener(visionText -> {
                        if (!isAdded() || binding == null) {
                            return;
                        }
                        String rawText = visionText.getText();
                        if (rawText.trim().isEmpty()) {
                            Toast.makeText(requireContext(), "No readable text found. Hold steady over printed text.", Toast.LENGTH_LONG).show();
                            return;
                        }
                        OcrScanResult result = PrescriptionOcrParser.parse(sourceLabel, rawText);
                        displayOcrResult(result);
                    })
                    .addOnFailureListener(e -> {
                        if (isAdded()) {
                            Toast.makeText(requireContext(), "OCR scan failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        } catch (IOException e) {
            Toast.makeText(requireContext(), "Could not read selected image.", Toast.LENGTH_SHORT).show();
        }
    }

    private void runSampleBillExtraction() {
        String sampleBillText = "CityCare Medical Pharmacy & Clinic\n"
                + "Rx 1. Vitamin D3 1000 IU Morning After Breakfast ₹160.00\n"
                + "Rx 2. Clopidogrel 75 mg Afternoon After Meal ₹210.00\n"
                + "Rx 3. Pantoprazole 40 mg Before Breakfast ₹115.00\n"
                + "Grand Total: ₹485.00";
        OcrScanResult result = PrescriptionOcrParser.parse("Sample Pharmacy Bill", sampleBillText);
        displayOcrResult(result);
    }

    private void displayOcrResult(OcrScanResult result) {
        this.latestResult = result;
        binding.cardOcrResults.setVisibility(View.VISIBLE);
        com.example.ucare.ui.anim.UcareMotion.animateCardEntrance(binding.cardOcrResults, 0);
        binding.tvOcrSourceHeader.setText(result.getPharmacyOrClinic());
        binding.tvOcrTotalCost.setText("Total: " + result.getTotalCost());
        com.example.ucare.ui.anim.UcareMotion.popBadge(binding.tvOcrTotalCost);

        binding.layoutOcrBoundingBoxes.removeAllViews();

        if (result.getMedicines().isEmpty()) {
            binding.layoutOcrBoundingBoxes.setVisibility(View.GONE);
            binding.tvOcrExtractedList.setVisibility(View.VISIBLE);
            binding.tvOcrExtractedList.setText("Raw Text Detected:\n" + result.getRawText()
                    + "\n\n(No structured dosage lines found like '500 mg'.)");
            binding.btnAddScannedMeds.setEnabled(false);
        } else {
            binding.tvOcrExtractedList.setVisibility(View.GONE);
            binding.layoutOcrBoundingBoxes.setVisibility(View.VISIBLE);
            for (int i = 0; i < result.getMedicines().size(); i++) {
                OcrScanResult.ExtractedMedicine med = result.getMedicines().get(i);
                LinearLayout box = new LinearLayout(requireContext());
                box.setOrientation(LinearLayout.VERTICAL);
                box.setBackgroundResource(R.drawable.bg_pill_teal);
                int pad = (int) (12f * getResources().getDisplayMetrics().density);
                box.setPadding(pad, pad, pad, pad);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = (int) (8f * getResources().getDisplayMetrics().density);
                box.setLayoutParams(lp);

                TextView title = new TextView(requireContext());
                String costSuffix = med.getLineCost().isEmpty() ? "" : "  •  " + med.getLineCost();
                title.setText((i + 1) + ". " + med.getName() + " (" + med.getDosage() + ")" + costSuffix);
                title.setTextColor(ContextCompat.getColor(requireContext(), R.color.ucare_text_primary));
                title.setTextSize(15.5f);
                title.setTypeface(null, android.graphics.Typeface.BOLD);

                TextView meta = new TextView(requireContext());
                meta.setText(med.getTiming() + " • " + med.getInstruction());
                meta.setTextColor(ContextCompat.getColor(requireContext(), R.color.ucare_teal_dark));
                meta.setTextSize(14f);

                box.addView(title);
                box.addView(meta);
                binding.layoutOcrBoundingBoxes.addView(box);
                com.example.ucare.ui.anim.UcareMotion.animateCardEntrance(box, i + 1);
            }
            binding.btnAddScannedMeds.setEnabled(true);
        }
    }

    private void importExtractedMedicines() {
        if (latestResult == null || latestResult.getMedicines().isEmpty()) {
            return;
        }
        viewModel.addScannedOcrResult(latestResult);
        Toast.makeText(
                requireContext(),
                "Added " + latestResult.getMedicines().size() + " medicine(s) to Today's Schedule!",
                Toast.LENGTH_LONG
        ).show();
        if (hostActions != null) {
            hostActions.navigateToTab(R.id.nav_home);
        }
    }

    @Override
    public void onDestroyView() {
        if (textRecognizer != null) {
            textRecognizer.close();
            textRecognizer = null;
        }
        super.onDestroyView();
        binding = null;
    }
}
