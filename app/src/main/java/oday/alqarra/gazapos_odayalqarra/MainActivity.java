package oday.alqarra.gazapos_odayalqarra;

import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

import oday.alqarra.gazapos_odayalqarra.data.PosRepository;
import oday.alqarra.gazapos_odayalqarra.ui.CategoriesFragment;
import oday.alqarra.gazapos_odayalqarra.ui.CustomerDetailsFragment;
import oday.alqarra.gazapos_odayalqarra.ui.CustomerFormFragment;
import oday.alqarra.gazapos_odayalqarra.ui.CustomersFragment;
import oday.alqarra.gazapos_odayalqarra.ui.HomeFragment;
import oday.alqarra.gazapos_odayalqarra.ui.PlaceholderFragment;
import oday.alqarra.gazapos_odayalqarra.ui.ProductDetailsFragment;
import oday.alqarra.gazapos_odayalqarra.ui.ProductFormFragment;
import oday.alqarra.gazapos_odayalqarra.ui.ProductsFragment;

public class MainActivity extends AppCompatActivity
        implements NavigationView.OnNavigationItemSelectedListener {
    private PosRepository repository;
    private DrawerLayout drawerLayout;
    private MaterialToolbar toolbar;
    private BottomNavigationView bottomNavigation;
    private boolean authorizedAtCreation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_GazaPOS_OdayAlqarra);
        super.onCreate(savedInstanceState);
        if (!PinManager.isSessionUnlocked()) {
            startActivity(new android.content.Intent(this, PinActivity.class));
            finish();
            return;
        }
        authorizedAtCreation = true;

        setContentView(R.layout.activity_main);
        drawerLayout = findViewById(R.id.drawer_layout);
        toolbar = findViewById(R.id.toolbar);
        bottomNavigation = findViewById(R.id.bottom_navigation);
        NavigationView navigationView = findViewById(R.id.navigation_view);
        drawerLayout.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        setSupportActionBar(toolbar);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(this, drawerLayout, toolbar,
                R.string.nav_menu, R.string.nav_menu);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        repository = new PosRepository(getApplicationContext());
        repository.seedSampleDataIfEmpty();
        repository.getDatabaseErrors().observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, R.string.error_database, Toast.LENGTH_LONG).show();
            }
        });

        navigationView.setNavigationItemSelectedListener(this);
        bottomNavigation.setOnItemSelectedListener(this::onBottomNavigationSelected);
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                    getSupportFragmentManager().popBackStack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
        if (savedInstanceState == null) {
            bottomNavigation.setSelectedItemId(R.id.nav_dashboard);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (authorizedAtCreation && !PinManager.isSessionUnlocked() && !isFinishing()) {
            authorizedAtCreation = false;
            startActivity(new android.content.Intent(this, PinActivity.class));
            finish();
        }
    }

    @Override
    protected void onStop() {
        if (authorizedAtCreation && !isChangingConfigurations()) {
            PinManager.lockSession();
        }
        super.onStop();
    }

    private boolean onBottomNavigationSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.nav_dashboard) {
            showTopLevel(new HomeFragment(), R.string.screen_dashboard);
        } else if (itemId == R.id.nav_products) {
            showTopLevel(new ProductsFragment(), R.string.screen_products);
        } else if (itemId == R.id.nav_sale) {
            showTopLevel(PlaceholderFragment.newInstance(R.string.phase3_placeholder,
                            R.string.screen_sale, R.string.open_checkout,
                            R.string.screen_checkout),
                    R.string.screen_sale);
        } else if (itemId == R.id.nav_customers) {
            showTopLevel(new CustomersFragment(), R.string.screen_customers);
        } else {
            return false;
        }
        return true;
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.drawer_categories) {
            showTopLevel(new CategoriesFragment(), R.string.screen_categories);
        } else if (itemId == R.id.drawer_invoices) {
            showTopLevel(PlaceholderFragment.newInstance(R.string.phase3_placeholder,
                            R.string.screen_invoices, R.string.open_invoice_details,
                            R.string.screen_invoice_details),
                    R.string.screen_invoices);
        } else if (itemId == R.id.drawer_reports) {
            showTopLevel(PlaceholderFragment.newInstance(R.string.phase3_placeholder),
                    R.string.screen_reports);
        } else if (itemId == R.id.drawer_settings) {
            showTopLevel(PlaceholderFragment.newInstance(R.string.phase3_placeholder),
                    R.string.screen_settings);
        } else {
            return false;
        }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    private void showTopLevel(Fragment fragment, int titleResource) {
        getSupportFragmentManager().popBackStack(null,
                androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE);
        showFragment(fragment, titleResource, false);
    }

    public void showChild(Fragment fragment, int titleResource) {
        showFragment(fragment, titleResource, true);
    }

    private void showFragment(Fragment fragment, int titleResource, boolean addToBackStack) {
        androidx.fragment.app.FragmentTransaction transaction =
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, fragment);
        if (addToBackStack) {
            transaction.addToBackStack(null);
        }
        transaction.commit();
        setToolbarTitle(titleResource);
    }

    public void setToolbarTitle(int titleResource) {
        if (toolbar != null) {
            toolbar.setTitle(titleResource);
        }
    }

    public PosRepository getRepository() {
        return repository;
    }

    public void openProductForm(long productId) {
        showChild(ProductFormFragment.newInstance(productId), R.string.screen_edit_product);
    }

    public void openNewProductForm() {
        showChild(ProductFormFragment.newInstance(-1), R.string.screen_add_product);
    }

    public void openProductDetails(long productId) {
        showChild(ProductDetailsFragment.newInstance(productId), R.string.screen_product_details);
    }

    public void openNewCustomerForm() {
        showChild(CustomerFormFragment.newInstance(-1), R.string.screen_add_customer);
    }

    public void openCustomerForm(long customerId) {
        showChild(CustomerFormFragment.newInstance(customerId), R.string.screen_edit_customer);
    }

    public void openCustomerDetails(long customerId) {
        showChild(CustomerDetailsFragment.newInstance(customerId),
                R.string.screen_customer_details);
    }

    public void navigateToProducts() {
        if (bottomNavigation.getSelectedItemId() == R.id.nav_products) {
            showTopLevel(new ProductsFragment(), R.string.screen_products);
        } else {
            bottomNavigation.setSelectedItemId(R.id.nav_products);
        }
    }

    public void navigateToCustomers() {
        if (bottomNavigation.getSelectedItemId() == R.id.nav_customers) {
            showTopLevel(new CustomersFragment(), R.string.screen_customers);
        } else {
            bottomNavigation.setSelectedItemId(R.id.nav_customers);
        }
    }

    @Override
    protected void onDestroy() {
        if (repository != null) {
            repository.close();
        }
        super.onDestroy();
    }
} 
