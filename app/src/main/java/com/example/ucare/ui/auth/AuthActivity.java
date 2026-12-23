package com.example.ucare.ui.auth;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.ucare.R;
import com.example.ucare.databinding.ActivityAuthBinding;

/**
 * Host activity for Sign In and Sign Up flows with smooth fade + slide transitions
 * over an animated medical particles and wave backdrop.
 */
public class AuthActivity extends AppCompatActivity {

    private ActivityAuthBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        binding = ActivityAuthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.authRoot, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.authFragmentContainer, new LoginFragment())
                    .commit();
        }
    }

    public void showSignUp() {
        getSupportFragmentManager()
                .beginTransaction()
                .setCustomAnimations(
                        R.anim.slide_in_right_fade,
                        R.anim.slide_out_left_fade,
                        R.anim.slide_in_left_fade,
                        R.anim.slide_out_right_fade
                )
                .replace(R.id.authFragmentContainer, new SignUpFragment())
                .addToBackStack("sign_up")
                .commit();
    }

    public void showLogin() {
        if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
            getSupportFragmentManager().popBackStack();
        } else {
            getSupportFragmentManager()
                    .beginTransaction()
                    .setCustomAnimations(
                            R.anim.slide_in_left_fade,
                            R.anim.slide_out_right_fade
                    )
                    .replace(R.id.authFragmentContainer, new LoginFragment())
                    .commit();
        }
    }
}
