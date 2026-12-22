package oday.alqarra.gazapos_odayalqarra.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import oday.alqarra.gazapos_odayalqarra.MainActivity;
import oday.alqarra.gazapos_odayalqarra.R;
import oday.alqarra.gazapos_odayalqarra.data.PosRepository;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Category;
import oday.alqarra.gazapos_odayalqarra.data.model.Entities.Product;

public final class ProductsFragment extends Fragment {
    private final List<Category> categories = new ArrayList<>();
    private final List<Product> products = new ArrayList<>();
    private EditText searchField;
    private ChipGroup categoryFilter;
    private CheckBox lowStockFilter;
    private TextView emptyView;
    private PosTextAdapter adapter;
    private long selectedCategoryId = -1;

    @Nullable
    @Override
    public View onCreateView(@NonNull android.view.LayoutInflater inflater,
                             @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        LinearLayout root = Ui.column(requireContext());
        searchField = Ui.edit(requireContext(), R.string.search, android.text.InputType.TYPE_CLASS_TEXT);
        categoryFilter = new ChipGroup(requireContext());
        categoryFilter.setSingleSelection(true);
        categoryFilter.setSelectionRequired(true);
        categoryFilter.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        lowStockFilter = new CheckBox(requireContext());
        lowStockFilter.setText(R.string.low_stock_only);
        lowStockFilter.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX,
                getResources().getDimension(R.dimen.text_body));
        lowStockFilter.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        root.addView(searchField);
        root.addView(categoryFilter);
        root.addView(lowStockFilter);
        root.addView(Ui.button(requireContext(), R.string.add));

        View addButton = root.getChildAt(root.getChildCount() - 1);
        addButton.setOnClickListener(view ->
                ((MainActivity) requireActivity()).openNewProductForm());

        emptyView = Ui.text(requireContext(), getString(R.string.empty_products), R.dimen.text_body);
        emptyView.setGravity(android.view.Gravity.CENTER);
        root.addView(emptyView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        RecyclerView recyclerView = Ui.recyclerView(requireContext());
        adapter = new PosTextAdapter(requireContext(), new PosTextAdapter.OnRowClickListener() {
            @Override
            public void onRowClick(PosTextAdapter.Row row) {
                ((MainActivity) requireActivity()).openProductDetails(row.id);
            }

            @Override
            public boolean onRowLongClick(PosTextAdapter.Row row) {
                ((MainActivity) requireActivity()).openProductForm(row.id);
                return true;
            }
        });
        recyclerView.setAdapter(adapter);
        root.addView(recyclerView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        searchField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                renderRows();
            }

            @Override
            public void afterTextChanged(Editable editable) {
            }
        });
        lowStockFilter.setOnCheckedChangeListener((button, checked) -> renderRows());
        PosRepository repository = ((MainActivity) requireActivity()).getRepository();
        repository.getCategories().observe(getViewLifecycleOwner(), this::setCategories);
        repository.getProducts().observe(getViewLifecycleOwner(), rows -> {
            products.clear();
            if (rows != null) {
                products.addAll(rows);
            }
            renderRows();
        });
        return root;
    }

    private void setCategories(List<Category> rows) {
        categories.clear();
        if (rows != null) {
            categories.addAll(rows);
        }
        categoryFilter.removeAllViews();
        addCategoryChip(getString(R.string.category_all), -1);
        for (Category category : categories) {
            addCategoryChip(category.name, category.id);
        }
        categoryFilter.check(categoryFilter.getChildAt(0).getId());
        renderRows();
    }

    private void addCategoryChip(String label, long categoryId) {
        Chip chip = new Chip(requireContext());
        chip.setId(View.generateViewId());
        chip.setText(label);
        chip.setCheckable(true);
        chip.setTag(categoryId);
        chip.setChipBackgroundColorResource(R.color.category_chip_background);
        chip.setTextColor(requireContext().getColorStateList(R.color.category_chip_text));
        chip.setOnCheckedChangeListener((button, checked) -> {
            if (checked) {
                selectedCategoryId = ((Number) button.getTag()).longValue();
                renderRows();
            }
        });
        categoryFilter.addView(chip);
    }

    private void renderRows() {
        if (adapter == null) {
            return;
        }
        String query = searchField.getText().toString().trim().toLowerCase(Locale.ROOT);
        boolean lowStockOnly = lowStockFilter.isChecked();
        List<PosTextAdapter.Row> rows = new ArrayList<>();
        for (Product product : products) {
            if (!product.isActive) {
                continue;
            }
            if (selectedCategoryId > 0 && product.categoryId != selectedCategoryId) {
                continue;
            }
            if (lowStockOnly && product.quantity > product.minStock) {
                continue;
            }
            if (!query.isEmpty() && !product.name.toLowerCase(Locale.ROOT).contains(query)
                    && !product.code.toLowerCase(Locale.ROOT).contains(query)) {
                continue;
            }
            String unit = unitName(product.unit);
            String subtitle = getString(R.string.product_row, product.sellPrice,
                    product.quantity, unit);
            String badge = product.quantity <= product.minStock
                    ? getString(R.string.low_stock_badge) : "";
            rows.add(new PosTextAdapter.Row(product.id, product.name,
                    getString(R.string.product_row_with_code, subtitle, product.code), badge));
        }
        adapter.submitRows(rows);
        Ui.setVisible(emptyView, rows.isEmpty());
    }

    private String unitName(String unit) {
        switch (unit) {
            case "KG":
                return getResources().getStringArray(R.array.product_units)[1];
            case "BOX":
                return getResources().getStringArray(R.array.product_units)[2];
            default:
                return getResources().getStringArray(R.array.product_units)[0];
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        ((MainActivity) requireActivity()).setToolbarTitle(R.string.screen_products);
    }
}
