package com.example.societyhub.ui.main;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.navigation.NavigationView;

import com.example.societyhub.R;
import com.example.societyhub.data.local.SessionManager;
import com.example.societyhub.data.repo.SocietyRepository;
import com.example.societyhub.ui.auth.LoginActivity;
import com.example.societyhub.ui.broadcast.BroadcastFragment;
import com.example.societyhub.ui.broadcast.PostBroadcastFragment;
import com.example.societyhub.ui.notifications.NotificationsFragment;
import com.example.societyhub.ui.society.JoinSocietyFragment;
import com.example.societyhub.ui.society.MySocietiesFragment;
import com.example.societyhub.ui.society.SocietyMembersFragment;

/** Hosts toolbar (options menu), navigation drawer (menu depends on role) and swaps page fragments. */
public class MainActivity extends AppCompatActivity {
    private static final String STATE_CURRENT = "current_nav_id";

    private DrawerLayout drawer;
    private NavigationView nav;
    private SessionManager session;
    private int currentId = R.id.nav_dashboard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new SessionManager(this);
        if (!session.isLoggedIn()) { goToLogin(); return; }
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        drawer = findViewById(R.id.drawer_layout);
        nav = findViewById(R.id.nav_view);

        // Different drawer menu for Students and Society Admins
        nav.inflateMenu(session.isAdmin() ? R.menu.menu_drawer_admin : R.menu.menu_drawer_student);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawer, toolbar,
                R.string.nav_open, R.string.nav_close);
        drawer.addDrawerListener(toggle);
        toggle.syncState();

        TextView name = nav.getHeaderView(0).findViewById(R.id.tv_header_name);
        TextView email = nav.getHeaderView(0).findViewById(R.id.tv_header_email);
        TextView role = nav.getHeaderView(0).findViewById(R.id.tv_header_role);
        name.setText(session.getName());
        email.setText(session.getEmail());
        role.setText(session.isAdmin()
                ? "SOCIETY ADMIN  |  " + new SocietyRepository(this).getSocietyName(session.getSocietyId())
                : "STUDENT");

        nav.setNavigationItemSelectedListener(item -> {
            drawer.closeDrawer(GravityCompat.START);
            navigateTo(item.getItemId());
            return true;
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                if (drawer.isDrawerOpen(GravityCompat.START)) drawer.closeDrawer(GravityCompat.START);
                else if (currentId != R.id.nav_dashboard) navigateTo(R.id.nav_dashboard);
                else { setEnabled(false); getOnBackPressedDispatcher().onBackPressed(); }
            }
        });

        if (savedInstanceState == null) {
            navigateTo(R.id.nav_dashboard);
        } else {
            currentId = savedInstanceState.getInt(STATE_CURRENT, R.id.nav_dashboard);
            applyChrome(currentId);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(STATE_CURRENT, currentId);
    }

    /** Public so the dashboard tiles and pages can open other pages. */
    public void navigateTo(int id) {
        if (id == R.id.nav_logout) { confirmLogout(); return; }
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, createFragment(id))
                .commit();
        currentId = id;
        applyChrome(id);
    }

    private void applyChrome(int id) {
        nav.setCheckedItem(id);
        MenuItem item = nav.getMenu().findItem(id);
        if (getSupportActionBar() != null && item != null) getSupportActionBar().setTitle(item.getTitle());
    }

    private Fragment createFragment(int id) {
        if (id == R.id.nav_broadcast) return new BroadcastFragment();
        if (id == R.id.nav_my_societies) return new MySocietiesFragment();
        if (id == R.id.nav_join) return new JoinSocietyFragment();
        if (id == R.id.nav_post) return new PostBroadcastFragment();
        if (id == R.id.nav_society_members) return new SocietyMembersFragment();
        if (id == R.id.nav_notifications) return new NotificationsFragment();
        if (id == R.id.nav_profile) return new ProfileFragment();
        return new DashboardFragment();
    }

    // ----- Options menu (toolbar) -----
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_toolbar, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_refresh) {
            navigateTo(currentId);
        } else if (id == R.id.action_mark_read) {
            new SocietyRepository(this).markAllRead(session.getUserId());
            Toast.makeText(this, "All notifications marked as read", Toast.LENGTH_SHORT).show();
            navigateTo(currentId);
        } else if (id == R.id.action_about) {
            new AlertDialog.Builder(this).setTitle("SocietyHub")
                    .setMessage("Multi-society platform for students and society admins.\nVersion 2.0 (offline, SQLite)")
                    .setPositiveButton("OK", null).show();
        } else if (id == R.id.action_logout) {
            confirmLogout();
        } else {
            return super.onOptionsItemSelected(item);
        }
        return true;
    }

    public void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Log out")
                .setMessage("Are you sure you want to log out?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Log out", (d, w) -> { session.clear(); goToLogin(); })
                .show();
    }

    private void goToLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
