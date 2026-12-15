package ca.umanitoba.cs.code.caluni.ui.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import ca.umanitoba.cs.code.caluni.R;
import ca.umanitoba.cs.code.caluni.application.Services;
import ca.umanitoba.cs.code.caluni.logic.AuthManager;
import ca.umanitoba.cs.code.caluni.ui.fragments.CalendarFragment;
import ca.umanitoba.cs.code.caluni.ui.fragments.CourseManagerFragment;
import ca.umanitoba.cs.code.caluni.ui.fragments.SearchCourseFragment;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        AuthManager authManager = Services.getAuthManager();
        boolean signedIn = authManager.isLoggedIn();
        // Android can restore the activity after the in-memory session is lost.
        super.onCreate(signedIn ? savedInstanceState : null);

        if (!signedIn) {
            openLogin();
            return;
        }

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                authManager.logout();
                openLogin();
            }
        });

        setContentView(R.layout.main_menu);


        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);


        setCurrentFragment(new CalendarFragment());


        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_calendar) {
                setCurrentFragment(new CalendarFragment());
            } else if (id == R.id.nav_search) {
                setCurrentFragment(new SearchCourseFragment());
            } else if (id == R.id.nav_course_manager) {
                setCurrentFragment(new CourseManagerFragment());
            }
            return true;
        });
    }

    private void openLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void setCurrentFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.flFragment, fragment)
                .commit();
    }
}

